package com.mycaredoctor_india.activity;

import android.content.Intent;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.util.Base64;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.mycaredoctor_india.dialog.DoctorProfileDialog;
import com.mycaredoctor_india.model.UserDetail;
import com.mycaredoctor_india.chat.FireBaseConstant;
import com.mycaredoctor_india.chat.RecentChatModel;
import com.mycaredoctor_india.chat.RecentList;
import com.mycaredoctor_india.dialog.TockenDialog;
import com.mycaredoctor_india.R;
import com.mycaredoctor_india.adaptor.ChatListAdapter;
import com.mycaredoctor_india.util.AppUtils;
import com.mycaredoctor_india.util.MySharedPreferences;

import java.io.DataInput;
import java.io.UnsupportedEncodingException;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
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

public class ChatListActivity extends BaseActivity {

    @BindView(R.id.txt_header_title)
    AppCompatTextView txtHeaderTitle;
    @BindView(R.id.ivRight)
    AppCompatImageView ivRight;
    @BindView(R.id.lstChatList)
    RecyclerView lstChatList;
    @BindView(R.id.main_progress)
    ProgressBar mainProgress;
    @BindView(R.id.txt_no_data)
    AppCompatTextView txt_no_data;
    @BindView(R.id.txtTryAgain)
    AppCompatTextView txtTryAgain;
    ArrayList<RecentList> list = new ArrayList<>();
    ChatListAdapter adapter;
    TockenDialog dialog;
    DoctorProfileDialog doctorProfileDialog;
    // cipher to be used for encryption and decryption
    private Cipher _cx;

    // encryption key and initialization vector
    private byte[] _key, _iv;
    String key="D06kGWtIPI{|y&N";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat_list);
        ButterKnife.bind(this);
        doctorProfileDialog=new DoctorProfileDialog(getActivity());
                initView();
    }
    /**
     * Encryption mode enumeration
     */
    private enum EncryptMode {
        ENCRYPT, DECRYPT
    }
    public ChatListActivity() throws NoSuchAlgorithmException, NoSuchPaddingException {
        // initialize the cipher with transformation AES/CBC/PKCS5Padding
        _cx = Cipher.getInstance("AES/CBC/PKCS5Padding");
        _key = new byte[32]; //256 bit key space
        _iv = new byte[16]; //128 bit IV
    }

    //initialize
    private void initView() {
        txtHeaderTitle.setText(getResources().getString(R.string.chats));
        dialog = new TockenDialog(this);
        recentChat();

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

    public void opendilaog(String image) {
        doctorProfileDialog.show();
        Glide.with(this)
                .load(image)
                .into(doctorProfileDialog.imagecamera);
        doctorProfileDialog.imagecamera.setOnClickListener(v -> {
            Intent i = new Intent(getActivity(), FullImageActivity.class);
            i.putExtra("URL", image);
            doctorProfileDialog.dismiss();
            startActivity(i);
        });
    }


    //recent chat made with user
    private void recentChat() {
        if (AppUtils.isConnectedToInternet(Objects.requireNonNull(this))) {
            mainProgress.setVisibility(View.VISIBLE);
            reference = FirebaseDatabase.getInstance().getReference(FireBaseConstant.RECENT_CHAT).child("DR" + String.valueOf(MySharedPreferences.getMySharedPreferences().getDoctorID()));
            reference.addValueEventListener(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                    mainProgress.setVisibility(View.GONE);
                    if (dataSnapshot.exists()) {
                        txt_no_data.setVisibility(View.GONE);
                        txtTryAgain.setVisibility(View.GONE);
                        for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                            list.clear();
                            final RecentChatModel recentChatModel = snapshot.getValue(RecentChatModel.class);
                            reference = FirebaseDatabase.getInstance().getReference(FireBaseConstant.USERTABLE).child(Objects.requireNonNull(snapshot.getKey()));
                            reference.addListenerForSingleValueEvent(new ValueEventListener() {
                                @Override
                                public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                                    if (dataSnapshot.exists()) {
                                        try {
                                            UserDetail user = dataSnapshot.getValue(UserDetail.class);
                                            RecentList recentList = new RecentList();
                                            recentList.setId(Objects.requireNonNull(user).getUserid());
                                            recentList.setTimeStamp(Objects.requireNonNull(recentChatModel).getTimeStamp());
                                            recentList.setTime(recentChatModel.getTime());
                                            recentList.setLogo(Objects.requireNonNull(user).getImage());
                                            recentList.setName(user.getUsername());
                                            recentList.setMessage(decryptCipherTextWithRandomIV(recentChatModel.getMessage(),key));
                                            recentList.setCount(recentChatModel.getCount());
                                            list.add(recentList);
                                            Collections.sort(list, new Comparator<RecentList>() {
                                                @Override
                                                public int compare(RecentList o1, RecentList o2) {
                                                    if (o1.getTimeStamp() == null || o2.getTimeStamp() == null)
                                                        return 0;
                                                    return o2.getTimeStamp().compareTo(o1.getTimeStamp());
                                                }
                                            });
                                            lstChatList.setLayoutManager(new LinearLayoutManager(ChatListActivity.this));
                                            adapter = new ChatListAdapter(ChatListActivity.this, list,ChatListActivity.this);
                                            lstChatList.setAdapter(adapter);

                                            adapter.setOnItemClickLister(new ChatListAdapter.OnItemClickLister() {
                                                @Override
                                                public void itemClicked(View view, int position) {
                                                    try {
                                                        getValue(list.get(position).getId());
                                                    } catch (Exception e) {
                                                        e.printStackTrace();
                                                    }

                                                }
                                            });

                                        } catch (Exception e) {
                                            e.printStackTrace();
                                        }
                                    }
                                }

                                @Override
                                public void onCancelled(@NonNull DatabaseError databaseError) {
                                    mainProgress.setVisibility(View.GONE);
                                }
                            });
                        }
                    } else {
                        txt_no_data.setVisibility(View.VISIBLE);
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError databaseError) {

                }
            });
        } else {
            txt_no_data.setVisibility(View.VISIBLE);
            txtTryAgain.setVisibility(View.VISIBLE);
            txt_no_data.setText(getResources().getString(R.string.please_check_your_network));

        }
    }

    //get value on base of id in firebase database
    private void getValue(String questripId) {
        if (AppUtils.isConnectedToInternet(Objects.requireNonNull(getActivity()))) {
            mainProgress.setVisibility(View.VISIBLE);
            DatabaseReference mFirebaseDatabaseReference = FirebaseDatabase.getInstance().getReference(FireBaseConstant.USERTABLE).child("PT" + questripId);
            mFirebaseDatabaseReference.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                    mainProgress.setVisibility(View.GONE);
                    if (dataSnapshot.exists()) {
                        UserDetail user = dataSnapshot.getValue(UserDetail.class);
                        assert user != null;
                        String username = user.getUsername();
                        String image = user.getImage();
                        int receiverId = Integer.parseInt(user.getUserid());

                        Intent intent = new Intent(getActivity(), ChatActivity.class);
                        intent.putExtra("PATIENT_NAME", username);
                        intent.putExtra("Image", image);
                        intent.putExtra("PATIENT_ID", user.getUserid());
                        intent.putExtra("BACKSTACK", "ChatListActivity");
                        startActivity(intent);
                    } else {
                        Toast.makeText(getActivity(), "Data Not Found", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError databaseError) {
                    mainProgress.setVisibility(View.GONE);
                }
            });
        } else {
            Toast.makeText(getActivity(), getString(R.string.please_check_your_network), Toast.LENGTH_SHORT).show();
        }
    }

    //click
    @OnClick({R.id.ivBackArrow, R.id.ivRight, R.id.txtTryAgain})
    public void onViewClicked(View view) {
        switch (view.getId()) {
            case R.id.ivBackArrow:
                finish();
                AppUtils.finishFromLeftToRight(this);
                break;
            case R.id.ivRight:
                dialog.show();
                break;
            case R.id.txtTryAgain:
                recentChat();
                break;
        }
    }
}
