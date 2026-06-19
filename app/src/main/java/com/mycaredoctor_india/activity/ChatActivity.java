package com.mycaredoctor_india.activity;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.util.Base64;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.Toast;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.mycaredoctor_india.R;
import com.mycaredoctor_india.adaptor.ChatAdapter;
import com.mycaredoctor_india.chat.ChatUtils;
import com.mycaredoctor_india.chat.Client;
import com.mycaredoctor_india.chat.Data;
import com.mycaredoctor_india.chat.FireBaseConstant;
import com.mycaredoctor_india.chat.MyResponse;
import com.mycaredoctor_india.chat.Notification;
import com.mycaredoctor_india.chat.Sender;
import com.mycaredoctor_india.chat.interfaces.APIService;
import com.mycaredoctor_india.dialog.TockenDialog;
import com.mycaredoctor_india.model.ChatModel;
import com.mycaredoctor_india.model.UserDetail;
import com.mycaredoctor_india.util.AppUtils;
import com.mycaredoctor_india.util.MySharedPreferences;

import java.io.UnsupportedEncodingException;
import java.net.SocketTimeoutException;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;
import hani.momanii.supernova_emoji_library.Actions.EmojIconActions;
import hani.momanii.supernova_emoji_library.Helper.EmojiconEditText;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ChatActivity extends BaseActivity {

    private static final String TAG = "ChatActivity";
    @BindView(R.id.txt_header_title)
    AppCompatTextView txtHeaderTitle;
    @BindView(R.id.ivRight)
    AppCompatImageView ivRight;
    @BindView(R.id.lstChat)
    RecyclerView lstChat;
    @BindView(R.id.edt_message)
    EmojiconEditText edtMessage;
    @BindView(R.id.txt_status)
    AppCompatTextView txt_status;
    @BindView(R.id.txtMsg)
    AppCompatTextView txtMsg;
    String patient_name, patient_id, patient_image;
    ArrayList<ChatModel> list = new ArrayList<>();
    ChatAdapter adapter;
    private DatabaseReference mFirebaseDatabaseReference;
    ValueEventListener seenListener;
    private long timestamp = 0;
    String filetype = "";
    LinearLayoutManager mlayoutmanager;
    @BindView(R.id.img_emoji)
    ImageView img_emoji;
    TockenDialog dialog;
    String backstack;
    boolean notify = false;
    APIService apiService;
    UserDetail user;
    String key="D06kGWtIPI{|y&N";

    // cipher to be used for encryption and decryption
    private Cipher _cx;

    // encryption key and initialization vector
    private byte[] _key, _iv;

    /**
     * Encryption mode enumeration
     */
    private enum EncryptMode {
        ENCRYPT, DECRYPT
    }
    public ChatActivity() throws NoSuchAlgorithmException, NoSuchPaddingException {
        // initialize the cipher with transformation AES/CBC/PKCS5Padding
        _cx = Cipher.getInstance("AES/CBC/PKCS5Padding");
        _key = new byte[32]; //256 bit key space
        _iv = new byte[16]; //128 bit IV
    }
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);
        ButterKnife.bind(this);
        initView();
        //chatnotification
        apiService = Client.getClient("https://fcm.googleapis.com/").create(APIService.class);

    }

    //initview the view
    private void initView() {
        dialog = new TockenDialog(this);
        txt_status.setVisibility(View.VISIBLE);
        mlayoutmanager = new LinearLayoutManager(ChatActivity.this);
        mlayoutmanager.setStackFromEnd(true);
        View contentRoot = findViewById(R.id.contentRoot);
        EmojIconActions emojIcon = new EmojIconActions(ChatActivity.this, contentRoot, edtMessage, img_emoji);
        emojIcon.setIconsIds(R.drawable.ic_action_keyboard, R.drawable.ic_chat_emoji);
        emojIcon.ShowEmojIcon();

        Intent intent = getIntent();
        patient_id = intent.getStringExtra("PATIENT_ID");
        backstack = intent.getStringExtra("BACKSTACK");

        //fetching data from firebase database
        if (AppUtils.isConnectedToInternet(getActivity())) {
            DatabaseReference databaseReference = FirebaseDatabase.getInstance().getReference(FireBaseConstant.USERTABLE).child("PT" + patient_id);
            databaseReference.addValueEventListener(new ValueEventListener() {
                @Override
                public void onDataChange(DataSnapshot dataSnapshot) {
                    if (dataSnapshot.exists()) {
                        user = dataSnapshot.getValue(UserDetail.class);
                        txtHeaderTitle.setText(user.getUsername());
                        txt_status.setText(user.getStatus());
                        patient_name = user.getUsername();
                        patient_image = user.getImage();
                        readMessage();  //read mesdage
                        Handler handler = new Handler();
                        handler.postDelayed(new Runnable() {
                            @Override
                            public void run() {
                                seenMessage();
                            }
                        }, 800);
                    } else {
                        Toast.makeText(getActivity(), "not found", Toast.LENGTH_LONG).show();
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError databaseError) {

                }

            });
            //if count is more than 0 then it set to 0
            count();
        } else {
            showSnackBar(getActivity(), getString(R.string.please_check_your_network));
        }
    }
    /**
     * @param inputText     Text to be encrypted or decrypted
     * @param encryptionKey Encryption key to used for encryption / decryption
     * @param mode          specify the mode encryption / decryption
     * @param initVector    Initialization vector
     * @return encrypted or decrypted bytes based on the mode
     * @throws UnsupportedEncodingException
     * @throws InvalidKeyException
     * @throws InvalidAlgorithmParameterException
     * @throws IllegalBlockSizeException
     * @throws BadPaddingException
     */

    private byte[] encryptDecrypt(String inputText, String encryptionKey,
                                  EncryptMode mode, String initVector) throws UnsupportedEncodingException,
            InvalidKeyException, InvalidAlgorithmParameterException,
            IllegalBlockSizeException, BadPaddingException {

        int len = encryptionKey.getBytes("UTF-8").length; // length of the key	provided

        if (encryptionKey.getBytes("UTF-8").length > _key.length)
            len = _key.length;

        int ivlength = initVector.getBytes("UTF-8").length;

        if (initVector.getBytes("UTF-8").length > _iv.length)
            ivlength = _iv.length;

        System.arraycopy(encryptionKey.getBytes("UTF-8"), 0, _key, 0, len);
        System.arraycopy(initVector.getBytes("UTF-8"), 0, _iv, 0, ivlength);


        SecretKeySpec keySpec = new SecretKeySpec(_key, "AES"); // Create a new SecretKeySpec for the specified key data and algorithm name.

        IvParameterSpec ivSpec = new IvParameterSpec(_iv); // Create a new IvParameterSpec instance with the bytes from the specified buffer iv used as initialization vector.

        // encryption
        if (mode.equals(EncryptMode.ENCRYPT)) {
            // Potentially insecure random numbers on Android 4.3 and older. Read for more info.
            // https://android-developers.blogspot.com/2013/08/some-securerandom-thoughts.html
            _cx.init(Cipher.ENCRYPT_MODE, keySpec, ivSpec);// Initialize this cipher instance
            return _cx.doFinal(inputText.getBytes("UTF-8")); // Finish multi-part transformation (encryption)
        } else {
            _cx.init(Cipher.DECRYPT_MODE, keySpec, ivSpec);// Initialize this cipher instance

            byte[] decodedValue = Base64.decode(inputText.getBytes(), Base64.DEFAULT);
            return _cx.doFinal(decodedValue); // Finish multi-part transformation (decryption)
        }
    }
    /**
     * Generate IV with 16 bytes
     *
     * @return
     */
    public String generateRandomIV16() {
        SecureRandom ranGen = new SecureRandom();
        byte[] aesKey = new byte[16];
        ranGen.nextBytes(aesKey);
        StringBuilder result = new StringBuilder();
        for (byte b : aesKey) {
            result.append(String.format("%02x", b)); //convert to hex
        }
        if (16 > result.toString().length()) {
            return result.toString();
        } else {
            return result.toString().substring(0, 16);
        }
    }
    public String encryptPlainTextWithRandomIV(String plainText, String key) throws Exception {
        byte[] bytes = encryptDecrypt(generateRandomIV16() + plainText, SHA256(key, 32), EncryptMode.ENCRYPT, generateRandomIV16());
        return Base64.encodeToString(bytes, Base64.DEFAULT);
    }

    public String decryptCipherTextWithRandomIV(String cipherText, String key) throws Exception {
        byte[] bytes = encryptDecrypt(cipherText, SHA256(key, 32), EncryptMode.DECRYPT, generateRandomIV16());
        String out = new String(bytes);
        return out.substring(16, out.length());
    }

    /***
     * This function computes the SHA256 hash of input string
     * @param text input text whose SHA256 hash has to be computed
     * @param length length of the text to be returned
     * @return returns SHA256 hash of input text
     * @throws NoSuchAlgorithmException
     * @throws UnsupportedEncodingException
     */
    private static String SHA256(String text, int length) throws NoSuchAlgorithmException, UnsupportedEncodingException {

        String resultString;
        MessageDigest md = MessageDigest.getInstance("SHA-256");

        md.update(text.getBytes("UTF-8"));
        byte[] digest = md.digest();

        StringBuilder result = new StringBuilder();
        for (byte b : digest) {
            result.append(String.format("%02x", b)); //convert to hex
        }

        if (length > result.toString().length()) {
            resultString = result.toString();
        } else {
            resultString = result.toString().substring(0, length);
        }

        return resultString;

    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        onBackpress();
    }

    public void onBackpress() {
        final DatabaseReference mFirebaseDatabaseReference = FirebaseDatabase.getInstance().getReference(FireBaseConstant.RECENT_CHAT).child("DR" + String.valueOf(MySharedPreferences.getMySharedPreferences().getDoctorID())).child("PT" + patient_id);
        mFirebaseDatabaseReference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    Map map1 = (Map) dataSnapshot.getValue();
                    if (map1 != null) {
                        mFirebaseDatabaseReference.getRef().child("count").setValue("0");
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
            }
        });
        finish();
    }

    //count
    private void count() {
        final DatabaseReference mFirebaseDatabaseReference = FirebaseDatabase.getInstance().getReference(FireBaseConstant.RECENT_CHAT).child("DR" + String.valueOf(MySharedPreferences.getMySharedPreferences().getDoctorID())).child("PT" + patient_id);
        mFirebaseDatabaseReference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    Map map1 = (Map) dataSnapshot.getValue();
                    if (map1 != null) {
                        mFirebaseDatabaseReference.getRef().child("count").setValue("0");
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
            }
        });
    }

    //read from firebase
    private void readMessage() {
        list = new ArrayList<>();
        mFirebaseDatabaseReference = FirebaseDatabase.getInstance().getReference(FireBaseConstant.CHAT_REFERENCE).child(ChatUtils.generateMessageNodeRef(MySharedPreferences.getMySharedPreferences().getDoctorID(), Integer.parseInt(patient_id)));
        mFirebaseDatabaseReference.addValueEventListener(new ValueEventListener() {
            @SuppressLint("SetTextI18n")
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    list.clear();
                    for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                        ChatModel chat = snapshot.getValue(ChatModel.class);
                        if (Objects.requireNonNull(chat).getReceiver_id().equals(patient_id) && chat.getSender_id().equals("" + MySharedPreferences.getMySharedPreferences().getDoctorID()) ||
                                chat.getReceiver_id().equals("" + MySharedPreferences.getMySharedPreferences().getDoctorID()) && chat.getSender_id().equals(patient_id)) {
                            try {
                                chat.setMessage(decryptCipherTextWithRandomIV(chat.getMessage(),key));
                            } catch (Exception e) {
                                e.printStackTrace();
                            }

                            list.add(chat);
                        }
                    }

                    if (list.size() > 0) {
                        txtMsg.setVisibility(View.GONE);
                        adapter = new ChatAdapter(getActivity(), list, patient_image);
                        lstChat.setLayoutManager(mlayoutmanager);
                        lstChat.setAdapter(adapter);
                        adapter.setOnItemClickLister(new ChatAdapter.OnItemClickLister() {
                            @Override
                            public void itemClicked(View view, int position) {
                                if (list.get(position).getFile() != null) {
                                    if (list.get(position).getFile().getType().equals("document")) {
                                        Intent intent = new Intent();
                                        intent.setDataAndType(Uri.parse(list.get(position).getFile().getUrl_file()), "application/pdf");
                                        Intent chooserIntent = Intent.createChooser(intent, "Open Report");
                                        startActivity(chooserIntent);
                                        AppUtils.startFromRightToLeft(getActivity());

                                    }
                                }
                            }
                        });
                    } else {
                        txtMsg.setVisibility(View.VISIBLE);
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {

            }
        });

    }

    //seen message
    private void seenMessage() {
        mFirebaseDatabaseReference = FirebaseDatabase.getInstance().getReference(FireBaseConstant.CHAT_REFERENCE)
                .child(ChatUtils.generateMessageNodeRef(MySharedPreferences.getMySharedPreferences().getDoctorID(), Integer.parseInt(patient_id)));
        seenListener = mFirebaseDatabaseReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                        ChatModel chat = snapshot.getValue(ChatModel.class);
                        assert chat != null;
                        if (chat.getReceiver_id().equals("" + MySharedPreferences.getMySharedPreferences().getDoctorID()) && chat.getSender_id().equals(patient_id)) {
                            HashMap<String, Object> hashMap = new HashMap<>();
                            hashMap.put("isseen", true);
                            snapshot.getRef().updateChildren(hashMap);
                        }
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {

            }
        });

    }


    //click
    @OnClick({R.id.ivBackArrow, R.id.llPluse, R.id.llEmoji, R.id.llSend, R.id.ivRight})
    public void onViewClicked(View view) {
        switch (view.getId()) {
            case R.id.ivBackArrow:
                onBackpress();
                AppUtils.finishFromLeftToRight(this);
                break;
            case R.id.llPluse:
                break;
            case R.id.llEmoji:
                break;
            case R.id.llSend:
                String msg = AppUtils.getText(edtMessage);
                notify = true;
                if (!msg.equals("")) {
                    if (AppUtils.isConnectedToInternet(getActivity())) {
                        sendMessage();
                    } else {
                        showSnackBar(getActivity(), getString(R.string.please_check_your_network));
                    }
                } else {
                    Toast.makeText(getActivity(), "You can't send empty message", Toast.LENGTH_SHORT).show();
                }

                break;
            case R.id.ivRight:
                dialog.show();
                break;
        }
    }

    //send message
    private void sendMessage() {
        String plaintext = "";
        final DatabaseReference reference = FirebaseDatabase.getInstance().getReference();
        final HashMap<String, Object> hashMap = new HashMap<>();
        timestamp = Calendar.getInstance().getTime().getTime();
        Calendar c = Calendar.getInstance();
        try {
            plaintext=encryptPlainTextWithRandomIV(AppUtils.getText(edtMessage),key);
        } catch (Exception e) {
            e.printStackTrace();
        }

        @SuppressLint("SimpleDateFormat")
        SimpleDateFormat timeformat = new SimpleDateFormat("hh:mm aa");
        String time = timeformat.format(c.getTime());
        hashMap.put("timeStamp", Calendar.getInstance().getTime().getTime() + "");
        hashMap.put("time", time);
        hashMap.put("receiver_id", patient_id);
        hashMap.put("receiver_name", patient_name);
        hashMap.put("sender_id", "" + MySharedPreferences.getMySharedPreferences().getDoctorID());
        hashMap.put("sender_name", MySharedPreferences.getMySharedPreferences().getDoctorName());
        hashMap.put("message", plaintext);
        hashMap.put("isseen", false);
        hashMap.put("os", "android");
        reference.child(FireBaseConstant.CHAT_REFERENCE)
                .child(ChatUtils.generateMessageNodeRef(MySharedPreferences.getMySharedPreferences().getDoctorID(), Integer.parseInt(patient_id)))
                .push()
                .setValue(hashMap);


        //recent chat
        reference.child(FireBaseConstant.RECENT_CHAT).child("DR" + String.valueOf(MySharedPreferences.getMySharedPreferences().getDoctorID())).child("PT" + patient_id).setValue(hashMap);
        mFirebaseDatabaseReference = FirebaseDatabase.getInstance().getReference(FireBaseConstant.RECENT_CHAT).child("PT" + patient_id).child("DR" + String.valueOf(MySharedPreferences.getMySharedPreferences().getDoctorID()));

        //ading count on receiver side when we send message to rciever
        mFirebaseDatabaseReference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    Map map1 = (Map) dataSnapshot.getValue();
                    if (map1 != null) {
                        if (map1.containsKey("count")) {
                            String count = (String) map1.get("count");
                            int val = Integer.parseInt(Objects.requireNonNull(count));
                            hashMap.put("count", String.valueOf(++val));
                            reference.child(FireBaseConstant.RECENT_CHAT).child("PT" + patient_id).child("DR" + String.valueOf(MySharedPreferences.getMySharedPreferences().getDoctorID())).setValue(hashMap);
                        } else {
                            hashMap.put("count", String.valueOf(1));
                            reference.child(FireBaseConstant.RECENT_CHAT).child("PT" + patient_id).child("DR" + String.valueOf(MySharedPreferences.getMySharedPreferences().getDoctorID())).setValue(hashMap);
                        }
                    } else {
                        hashMap.put("count", String.valueOf(1));
                        reference.child(FireBaseConstant.RECENT_CHAT).child("PT" + patient_id).child("DR" + String.valueOf(MySharedPreferences.getMySharedPreferences().getDoctorID())).setValue(hashMap);
                    }
                } else {
                    hashMap.put("count", String.valueOf(1));
                    reference.child(FireBaseConstant.RECENT_CHAT).child("PT" + patient_id).child("DR" + String.valueOf(MySharedPreferences.getMySharedPreferences().getDoctorID())).setValue(hashMap);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {

            }
        });
        //chatnotification
        final String msg = edtMessage.getText().toString();

        DatabaseReference databaseReference = FirebaseDatabase.getInstance().getReference(FireBaseConstant.USERTABLE).child("DR" +  String.valueOf(MySharedPreferences.getMySharedPreferences().getDoctorID()));
        databaseReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                UserDetail user = dataSnapshot.getValue(UserDetail.class);
                if (notify) {
                    sendNotification(patient_id, Objects.requireNonNull(user).getUsername(), msg);
                }
                notify = false;
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {

            }
        });

        edtMessage.setText("");

    }

    //chatnotification
    private void sendNotification(String receiver, final String username, final String msg) {

        Data data = null;
        Notification notification = null;

        String userid = String.valueOf(MySharedPreferences.getMySharedPreferences().getDoctorID());
        switch (filetype) {
            case "image":
                data = new Data(userid, R.mipmap.ic_launcher, username + " : " + "send image", "New Message",
                        patient_id, "com.mycarepatient_india.activity.DashBoardActivity", "chat_notification", "packagedchat");
                notification = new Notification(username + " : " + "send image", "New Message", "chat_notification", "normalchat", "com.mycarepatient_india.activity.DashBoardActivity", "ringtone.mp3", "com.mycarepatient_india_custom_sound_chat");
                break;
            case "document":
                data = new Data(userid, R.mipmap.ic_launcher, username + " : " + "send document", "New Message",
                        patient_id, "com.mycarepatient_india.activity.DashBoardActivity", "chat_notification", "packagedchat");
                notification = new Notification(username + " : " + "send document", "New Message", "chat_notification", "normalchat", "com.mycarepatient_india.activity.DashBoardActivity", "ringtone.mp3", "com.mycarepatient_india_custom_sound_chat");
                break;
            default:
                data = new Data(userid, R.mipmap.ic_launcher, username + " : " + msg, "New Message",
                        patient_id, "com.mycarepatient_india.activity.DashBoardActivity", "chat_notification", "packagedchat");
                notification = new Notification(username + " : " + msg, "New Message", "chat_notification", "normalchat", "com.mycarepatient_india.activity.DashBoardActivity", "ringtone.mp3", "com.mycarepatient_india_custom_sound_chat");
                break;
        }
        filetype = "";
        Sender sender = new Sender(data, notification, user.getFcm());

        apiService.sendNotification(sender)
                .enqueue(new Callback<MyResponse>() {
                    @Override
                    public void onResponse(@NonNull Call<MyResponse> call, @NonNull Response<MyResponse> response) {
                        if (response.code() == 200) {
                        } else {
                            Toast.makeText(ChatActivity.this, "Failed!", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<MyResponse> call, @NonNull Throwable t) {
                        if (t instanceof SocketTimeoutException) {
                            showSnackBar(getActivity(), getString(R.string.connection_timeout));
                        } else {
                            t.printStackTrace();
                            showSnackBar(getActivity(), getString(R.string.something_went_wrong));
                        }
                    }
                });
    }
    //}


}
