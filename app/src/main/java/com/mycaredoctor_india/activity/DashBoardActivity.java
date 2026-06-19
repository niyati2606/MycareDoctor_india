package com.mycaredoctor_india.activity;

import android.accounts.AuthenticatorException;
import android.accounts.NetworkErrorException;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.FragmentManager;
import androidx.core.content.ContextCompat;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.appcompat.widget.Toolbar;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import android.os.Handler;
import android.util.Log;
import android.util.TypedValue;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mikhaellopez.circularimageview.CircularImageView;
import com.mycaredoctor_india.R;
import com.mycaredoctor_india.dialog.Cardwallet;
import com.mycaredoctor_india.dialog.TockenDialog;
import com.mycaredoctor_india.model.GeneralResponse;
import com.mycaredoctor_india.model.HospitalRefreshtoken;
import com.mycaredoctor_india.model.LogOutResponse;
import com.mycaredoctor_india.model.NotificationCountResponse;
import com.mycaredoctor_india.model.WalletResponse.WalletResponse;
import com.mycaredoctor_india.retrofit.RetrofitRestClient;
import com.mycaredoctor_india.retrofit.RetrofitRestClient_Encryption;
import com.mycaredoctor_india.util.AppUtils;
import com.mycaredoctor_india.util.MySharedPreferences;

import org.json.JSONException;
import org.json.JSONObject;

import java.net.SocketTimeoutException;
import java.util.HashMap;
import java.util.Objects;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import uk.co.deanwild.materialshowcaseview.MaterialShowcaseSequence;
import uk.co.deanwild.materialshowcaseview.MaterialShowcaseView;
import uk.co.deanwild.materialshowcaseview.ShowcaseConfig;

import static android.Manifest.permission.CAMERA;
import static android.Manifest.permission.READ_EXTERNAL_STORAGE;
import static android.Manifest.permission.RECORD_AUDIO;
import static android.Manifest.permission.WRITE_EXTERNAL_STORAGE;
import static android.Manifest.permission_group.MICROPHONE;

public class DashBoardActivity extends BaseActivity {

    private static final String TAG = "DashBoardActivity";
    public static int sflag;
    @BindView(R.id.ivOpenDrawer)
    AppCompatImageView ivOpenDrawer;
    @BindView(R.id.ivRight)
    AppCompatImageView ivRight;
    @BindView(R.id.ivwallet)
    AppCompatImageView ivwallet;
    @BindView(R.id.toolbar)
    Toolbar toolbar;
    @BindView(R.id.llTop)
    LinearLayout llTop;
    @BindView(R.id.ll_my_hospital)
    LinearLayout llMyHospital;
    @BindView(R.id.lrMyWallet)
    LinearLayout lrMyWallet;
    @BindView(R.id.li_select_hospital)
    LinearLayout li_select_hospital;
    @BindView(R.id.li_videocalls)
    LinearLayout li_videocalls;
    @BindView(R.id.lrQrCodeScanner)
    LinearLayout lrQrCodeScanner;
    @BindView(R.id.drawerLayout)
    DrawerLayout drawerLayout;
    TockenDialog dialog;
    static AppCompatTextView txtUserName;
    static AppCompatTextView txtUserEmailID;
    static AppCompatTextView txtSpecialist;
    @BindView(R.id.ivNotification)
    AppCompatImageView ivNotification;
    public static CircularImageView profileImage;
    @BindView(R.id.txt_noti_count)
    AppCompatTextView txtNotiCount;
    @BindView(R.id.iv_dictionary)
    AppCompatImageView iv_dictionary;
    @BindView(R.id.swipeRefreshLayout)
    SwipeRefreshLayout swipeRefreshLayout;
    ScrollView scrollView;
    @BindView(R.id.txt_appversion)
    AppCompatTextView txt_appversion;
    @BindView(R.id.ivselect_hospital)
    AppCompatImageView ivselect_hospital;
    @BindView(R.id.ll_my_patient)
    LinearLayout ll_my_patient;
    @BindView(R.id.ll_all_prescription)
    LinearLayout ll_all_prescription;
    @BindView(R.id.ll_my_schedule)
    LinearLayout ll_my_schedule;
    @BindView(R.id.ll_patient_document)
    LinearLayout ll_patient_document;
    @BindView(R.id.ll_my_note)
    LinearLayout ll_my_note;
    @BindView(R.id.li_datadictionary)
    LinearLayout li_datadictionary;
    private long lastBack = 0;
    String roomname, name, coference_user_id, amount, conferenceflag;
    String id, type, versionName;
    int mid, counter;
    public static final int PERMISSION_REQUEST_CODE = 100;
    Cardwallet cardwallet;
    private static final String SHOWCASE_ID = "" + System.currentTimeMillis();
    Handler handler = new Handler();
    Runnable runnable;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);
        ButterKnife.bind(this);
        dialog = new TockenDialog(this);
        scrollView = findViewById(R.id.scrollview);
        txtUserName = findViewById(R.id.txt_user_name);
        txtUserEmailID = findViewById(R.id.txt_user_emailID);
        txtSpecialist = findViewById(R.id.txt_specialist);
        profileImage = findViewById(R.id.profile_image);
        cardwallet = new Cardwallet(this);
        handleNotification();
        MySharedPreferences mySharedPreferences = MySharedPreferences.getMySharedPreferences();
        if (mySharedPreferences.getAccositedType().equalsIgnoreCase("Hospital")) {
            llMyHospital.setVisibility(View.VISIBLE);
            li_select_hospital.setVisibility(View.GONE);
            lrMyWallet.setVisibility(View.GONE);
            ivwallet.setVisibility(View.GONE);
        } else if (mySharedPreferences.getAccositedType().equalsIgnoreCase("Individual")) {
            llMyHospital.setVisibility(View.VISIBLE);
            lrMyWallet.setVisibility(View.VISIBLE);
            ivwallet.setVisibility(View.VISIBLE);
        }
        initView(profileImage);

        //check permission
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (!checkPermission()) {
                requestPermission();
            }
        }
        swipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                swipeRefreshLayout.setRefreshing(false);
                refreshapi();
            }
        });
        //showcase
        if (MySharedPreferences.getMySharedPreferences().getcount() < 3) {
            if (sflag != 1)
                showcase();
        }

//check appversion
        try {
            versionName = getActivity().getPackageManager()
                    .getPackageInfo(getActivity().getPackageName(), 0).versionName;
            Log.e(TAG, "appversion=" + versionName);
            txt_appversion.setText("Version : " + versionName);
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }
    }

    private void showcase() {

        ShowcaseConfig config = new ShowcaseConfig();
        config.setDelay(500); // half second between each showcase view
        MaterialShowcaseSequence sequence = new MaterialShowcaseSequence(this, SHOWCASE_ID);
        sequence.setConfig(config);
        sequence.addSequenceItem(new MaterialShowcaseView.Builder(this)
                .setDismissText(R.string.next)
                .setSkipText(R.string.skip)
                .setTarget(ivselect_hospital)
                .setDismissOnTouch(true)
                .renderOverNavigationBar()
                .setContentText(getString(R.string.switch_doctor_details))
                .setTitleText(getString(R.string.switch_doctor))
                .build()
        );
        sequence.addSequenceItem(new MaterialShowcaseView.Builder(this)
                .setDismissText(R.string.next)
                .setSkipText(R.string.skip)
                .setTarget(ivNotification)
                .setDismissOnTouch(true)
                .setContentText(getString(R.string.shownotification))
                .setTitleText(getString(R.string.notifications))
                .build()
        );
        if (MySharedPreferences.getMySharedPreferences().getAccositedType().equalsIgnoreCase("Individual")) {
            sequence.addSequenceItem(new MaterialShowcaseView.Builder(this)
                    .setDismissText(R.string.next)
                    .setSkipText(R.string.skip)
                    .setTarget(ivwallet)
                    .setDismissOnTouch(true)
                    .setContentText(getString(R.string.wallet_showcase))
                    .setTitleText(getString(R.string.wallet))
                    .build()
            );
        }
        sequence.addSequenceItem(new MaterialShowcaseView.Builder(this)
                .setDismissText(R.string.next)
                .setSkipText(R.string.skip)
                .setTarget(ll_my_patient)
                .setDismissOnTouch(true)
                .setContentText(getString(R.string.myoatient_details))
                .setTitleText(getString(R.string.mypatient))
                .build()
        );

        sequence.addSequenceItem(new MaterialShowcaseView.Builder(this)
                .setDismissText(R.string.next)
                .setSkipText(R.string.skip)
                .setTarget(ll_all_prescription)
                .setDismissOnTouch(true)
                .setContentText(getString(R.string.my_prescription_details))
                .setTitleText(getString(R.string.allprescription))
                .build()
        );
        sequence.addSequenceItem(new MaterialShowcaseView.Builder(this)
                .setDismissText(R.string.next)
                .setSkipText(R.string.skip)
                .setTarget(ll_my_schedule)
                .setDismissOnTouch(true)
                .setContentText(getString(R.string.my_schedule_details))
                .setTitleText(getString(R.string.my_schedule))
                .build()
        );

        sequence.addSequenceItem(new MaterialShowcaseView.Builder(this)
                .setDismissText(R.string.next)
                .setSkipText(R.string.skip)
                .setTarget(ll_patient_document)
                .setDismissOnTouch(true)
                .setContentText(getString(R.string.my_patients_documents_details))
                .setTitleText(getString(R.string.my_patients_documents))
                .build()
        ).setOnItemDismissedListener(new MaterialShowcaseSequence.OnSequenceItemDismissedListener() {
            @Override
            public void onDismiss(MaterialShowcaseView itemView, int position) {
                if (position == 6)
                    scrollView.scrollTo(0, scrollView.getBottom());
            }
        });
        ;

        sequence.addSequenceItem(new MaterialShowcaseView.Builder(this)
                .setDismissText(R.string.next)
                .setSkipText(R.string.skip)
                .setTarget(ll_my_note)
                .setDismissOnTouch(true)
                .setContentText(getString(R.string.my_note_details))
                .setTitleText(getString(R.string.my_note))
                .build()
        );

        sequence.addSequenceItem(new MaterialShowcaseView.Builder(this)
                .setDismissText(R.string.next)
                .setSkipText(R.string.skip)
                .setTarget(llMyHospital)
                .setDismissOnTouch(true)
                .setContentText(getString(R.string.my_Hospital_details))
                .setTitleText(getString(R.string.my_Hospital))
                .build()
        );

        sequence.addSequenceItem(new MaterialShowcaseView.Builder(this)
                .setDismissText(R.string.next)
                .setSkipText(R.string.skip)
                .setTarget(li_datadictionary)
                .setDismissOnTouch(true)
                .setContentText(getString(R.string.mycare_dictionary_details))
                .setTitleText(getString(R.string.mycare_dictionary))
                .build()
        );


        sequence.start();
        sflag = 1;
        counter = MySharedPreferences.getMySharedPreferences().getcount() + 1;
        MySharedPreferences.getMySharedPreferences().setcount(counter);

    }

    private void refreshapi() {
        if (AppUtils.isConnectedToInternet(getActivity())) {
            showProgressDialog(this);
            JSONObject params = new JSONObject();
            try {
                params.put("user_device_id", MySharedPreferences.getMySharedPreferences().getDeviceId());
                params.put("user_id", MySharedPreferences.getMySharedPreferences().getDoctorID()).toString();
                params.put("access_token", MySharedPreferences.getMySharedPreferences().getAccessToken());
            } catch (JSONException e) {
                e.printStackTrace();
            }
            Log.e("Hospital List --->", params.toString());

            JsonParser jsonParser = new JsonParser();
            JsonObject object = (JsonObject) jsonParser.parse(params.toString());

            Call<HospitalRefreshtoken> call;
            call = RetrofitRestClient_Encryption.getInstance().getHospitalrefreshtoken(object);
            if (call == null) return;

            call.enqueue(new Callback<HospitalRefreshtoken>() {
                @Override
                public void onResponse(@NonNull Call<HospitalRefreshtoken> call, @NonNull Response<HospitalRefreshtoken> response) {
                    hideProgressDialog();
                    HospitalRefreshtoken generalResponse;
                    if (response.isSuccessful()) {
                        generalResponse = response.body();
                        if (Objects.requireNonNull(generalResponse).getCode() == 200) {
                            //   Toast.makeText(getActivity(), generalResponse.getMessage(), Toast.LENGTH_SHORT).show();
                            if (generalResponse.getHospital_id() > 0) {
                                MySharedPreferences.getMySharedPreferences().setHospitalId("" + generalResponse.getHospital_id());
                                MySharedPreferences.getMySharedPreferences().setAccositedType("Hospital");

                            }

                        } else if (Objects.requireNonNull(generalResponse).getCode() == 999) {
                            Toast.makeText(getActivity(), getResources().getString(R.string.unauthorize_attempt), Toast.LENGTH_LONG).show();
                            logout();

                        } else {
                            showSnackBar(getActivity(), generalResponse.getMessage());
                        }

                    } else {
                        showSnackBar(getActivity(), response.message());
                    }
                }

                @Override
                public void onFailure(@NonNull Call<HospitalRefreshtoken> call, @NonNull Throwable t) {
                    hideProgressDialog();
                    getMethodFailure(t);
                }
            });

        } else {
            showSnackBar(getActivity(), getString(R.string.please_check_your_network));
        }
    }

    //initialize
    public static void initView(CircularImageView view) {
        txtUserName.setText("Dr." + " " + MySharedPreferences.getMySharedPreferences().getDoctorName());
        //txtUserName.setText(MySharedPreferences.getMySharedPreferences().getDoctorName());
        txtUserEmailID.setText(MySharedPreferences.getMySharedPreferences().getEmail());
        txtSpecialist.setText(MySharedPreferences.getMySharedPreferences().getSpecialist());
        Glide.with(view.getContext())
                .load(MySharedPreferences.getMySharedPreferences().getUserProfilePic())
                .into(profileImage);

    }

    //permission
    private void requestPermission() {
        ActivityCompat.requestPermissions(getActivity(), new String[]{READ_EXTERNAL_STORAGE, WRITE_EXTERNAL_STORAGE, CAMERA, MICROPHONE, RECORD_AUDIO}, PERMISSION_REQUEST_CODE);
    }

    //check permission
    private boolean checkPermission() {
        int result1 = ContextCompat.checkSelfPermission(getActivity(), READ_EXTERNAL_STORAGE);
        int result2 = ContextCompat.checkSelfPermission(getActivity(), WRITE_EXTERNAL_STORAGE);
        int result3 = ContextCompat.checkSelfPermission(getActivity(), CAMERA);
        int result4 = ContextCompat.checkSelfPermission(getActivity(), MICROPHONE);
        int result5 = ContextCompat.checkSelfPermission(getActivity(), RECORD_AUDIO);
        if (result1 != PackageManager.PERMISSION_GRANTED) {
            return false;
        }
        if (result2 != PackageManager.PERMISSION_GRANTED) {
            return false;

        }
        if (result3 != PackageManager.PERMISSION_GRANTED) {
            return false;

        }
        if (result4 != PackageManager.PERMISSION_GRANTED) {
            return false;

        }
        if (result5 != PackageManager.PERMISSION_GRANTED) {
            return false;

        } else {
            return true;
        }
    }

    //grant permission
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String permissions[], @NonNull int[] grantResults) {
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            } else {
                //    Toast.makeText(getActivity(), "No Permission", Toast.LENGTH_SHORT).show();
            }
            if (grantResults.length > 0 && grantResults[1] == PackageManager.PERMISSION_GRANTED) {
            } else {
                //  Toast.makeText(getActivity(), "No Permission", Toast.LENGTH_SHORT).show();
            }
            if (grantResults.length > 0 && grantResults[2] == PackageManager.PERMISSION_GRANTED) {
            } else {
                // Toast.makeText(getActivity(), "No Permission", Toast.LENGTH_SHORT).show();
            }

            if (grantResults.length > 0 && grantResults[3] == PackageManager.PERMISSION_GRANTED) {
            } else {
                //Toast.makeText(getActivity(), "No Permission", Toast.LENGTH_SHORT).show();
            }
            if (grantResults.length > 0 && grantResults[4] == PackageManager.PERMISSION_GRANTED) {
            } else {
                // Toast.makeText(getActivity(), "No Permission", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void myWalletAPI() {
        if (AppUtils.isConnectedToInternet(getActivity())) {
            showProgressDialog(this);

            JSONObject params = new JSONObject();
            try {
                params.put("user_id", MySharedPreferences.getMySharedPreferences().getDoctorID()).toString();
                params.put("access_token", MySharedPreferences.getMySharedPreferences().getAccessToken());
                params.put("user_device_id", MySharedPreferences.getMySharedPreferences().getDeviceId());
                params.put("role", "Doctor");
            } catch (JSONException e) {
                e.printStackTrace();
            }
            Log.e("Wallet --->", params.toString());

            JsonParser jsonParser = new JsonParser();
            JsonObject object = (JsonObject) jsonParser.parse(params.toString());

            Call<WalletResponse> call;
            call = RetrofitRestClient_Encryption.getInstance().myWallet_Api(object);

            if (call == null) return;
            call.enqueue(new Callback<WalletResponse>() {
                @Override
                public void onResponse(@NonNull Call<WalletResponse> call, @NonNull Response<WalletResponse> response) {
                    try {
                        hideProgressDialog();
                        WalletResponse listResponse;
                        if (response.isSuccessful()) {
                            listResponse = response.body();
                            if (Objects.requireNonNull(listResponse).getCode() == 200) {
                                cardwallet.txtTitle.setText(getString(R.string.wallet_balance));
                                //      cardwallet.txtTerms.setText(getString(R.string.no_enough_balance));
                                cardwallet.txtTerms.setText("\u20B9" + listResponse.getBalance());
                                cardwallet.txtTerms.setTextSize(TypedValue.COMPLEX_UNIT_PX,getResources().getDimension(R.dimen._20sdp));

                                cardwallet.btnOk.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View v) {
                                        //            startActivity(new Intent(getActivity(), PayuMoneyActivity.class));

                                        cardwallet.dismiss();
                                    }
                                });
                                cardwallet.show();

                            } else if (Objects.requireNonNull(listResponse).getCode() == 999) {
                                Toast.makeText(getActivity(), getResources().getString(R.string.unauthorize_attempt), Toast.LENGTH_LONG).show();
                                logout();
                            } else {
                            }

                        } else {
                            showSnackBar(getActivity(), response.message());
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }

                @Override
                public void onFailure(@NonNull Call<WalletResponse> call, @NonNull Throwable t) {
                    hideProgressDialog();
                    getMethodFailure(t);
                }
            });

        } else {
            showSnackBar(getActivity(), getString(R.string.please_check_your_network));
        }
    }

    public void getMethodFailure(Throwable t) {
        try {
            if (t instanceof SocketTimeoutException) {
                showSnackBar(getActivity(), getString(R.string.connection_timeout));
            } else if (t instanceof NetworkErrorException) {
                showSnackBar(getActivity(), getString(R.string.network_error));
            } else if (t instanceof AuthenticatorException) {
                showSnackBar(getActivity(), getString(R.string.authentiation_error));
            } else {
                showSnackBar(getActivity(), getResources().getString(R.string.something_went_wrong));
            }
        } catch (Exception e) {

        }
    }

    //handle notification
    private void handleNotification() {
        //firebase notification call when application is in killed
        if (getIntent() != null) {
            Bundle bundle = getIntent().getExtras();
            if (bundle != null) {
                try {
                    if (bundle.getString("data") != null) {
                        JSONObject object = new JSONObject(bundle.getString("data"));
                        //   JSONOb
                        if (object.getString("type").equalsIgnoreCase("videocall")) {
                            roomname = String.valueOf(object.get("roomname"));
                            name = String.valueOf(object.get("name"));
                            coference_user_id = String.valueOf(object.get("conferen_user_id"));
                            amount = String.valueOf(object.get("amount"));
                            conferenceflag = String.valueOf(object.get("conferenceflag"));
                            id = String.valueOf(object.get("id"));
                            mid = Integer.parseInt(id);
                            startActivity(new Intent(DashBoardActivity.this, ScheduleListActivity.class).putExtra("NAME", name).putExtra("ROOMNAME", roomname).putExtra("DOCTOR_ID", mid));
                            AppUtils.startFromRightToLeft(getActivity());
                        } else if (object.getString("type").equalsIgnoreCase("Appointment")) {
                            id = String.valueOf(object.get("id"));
                            startActivity(new Intent(DashBoardActivity.this, ScheduleListActivity.class));
                            AppUtils.startFromRightToLeft(getActivity());
                        } else if (object.getString("type").equalsIgnoreCase("Connected")) {
                            id = String.valueOf(object.get("id"));
                            startActivity(new Intent(DashBoardActivity.this, MyPatientsActivity.class));
                            AppUtils.startFromRightToLeft(getActivity());
                        } else if (object.getString("type").equalsIgnoreCase("Cancelled")) {
                            id = String.valueOf(object.get("id"));
                            startActivity(new Intent(DashBoardActivity.this, ScheduleListActivity.class));
                            AppUtils.startFromRightToLeft(getActivity());
                        } else if (object.getString("type").equalsIgnoreCase("Appointment")) {
                            id = String.valueOf(object.get("id"));
                            startActivity(new Intent(DashBoardActivity.this, ScheduleListActivity.class));
                            AppUtils.startFromRightToLeft(getActivity());
                        }
                    } else {
                        if (bundle.getString("f_type") != null) {
                            if (Objects.requireNonNull(bundle.getString("f_type")).equalsIgnoreCase("chat_notification")) {
                                Intent intent = new Intent(this, ChatActivity.class);
                                intent.putExtra("PATIENT_ID", bundle.getString("PATIENT_ID"));
                                intent.putExtra("BACKSTACK", "ChatListActivity");
                                startActivity(intent);
                            }
                        }
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }
        }

        /**firebase notification call when app is in background or forground**/
        Intent notify_clickintent = getIntent();
        Bundle bundle = notify_clickintent.getExtras();
        JSONObject object = null;
        if (bundle != null) {
            String Notify_type = bundle.getString("type");
            if (Notify_type != null) {
                if (bundle.getString("type").equalsIgnoreCase("videocall")) {
                    try {
                        if (bundle.getString("jasondata") != null) {
                            object = new JSONObject(bundle.getString("jasondata"));
                            roomname = String.valueOf(object.get("roomname"));
                            name = String.valueOf(object.get("name"));
                            coference_user_id = String.valueOf(object.get("conferen_user_id"));
                            amount = String.valueOf(object.get("amount"));
                            conferenceflag = String.valueOf(object.get("conferenceflag"));
                            id = String.valueOf(object.get("id"));
                            type = String.valueOf(object.get("type"));
                            mid = Integer.parseInt(id);
                        } else {
                            roomname = String.valueOf(bundle.get("roomname"));
                            name = String.valueOf(bundle.get("name"));
                            id = String.valueOf(bundle.get("id"));
                            type = String.valueOf(bundle.get("type"));
                            mid = Integer.parseInt(id);
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                    startActivity(new Intent(DashBoardActivity.this, ScheduleListActivity.class).putExtra("NAME", name).putExtra("ROOMNAME", roomname).putExtra("DOCTOR_ID", mid).putExtra("CONFERENCE_CALL", conferenceflag).putExtra("AMOUNT", amount).putExtra("CONFERENCE_USER_ID", coference_user_id));
                    AppUtils.startFromRightToLeft(getActivity());
                }
                if (bundle.getString("type").equalsIgnoreCase("disconnect")) {
                    try {
                        if (bundle.getString("jasondata") != null) {
                            object = new JSONObject(bundle.getString("jasondata"));
                            id = String.valueOf(object.get("id"));
                            type = String.valueOf(object.get("type"));
                            mid = Integer.parseInt(id);
                        } else {
                            id = String.valueOf(bundle.get("id"));
                            mid = Integer.parseInt(id);
                            type = String.valueOf(bundle.get("type"));
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }

                    startActivity(new Intent(DashBoardActivity.this, VideCallActivity.class).putExtra("TYPE", type));
                }

                if (bundle.getString("type").equalsIgnoreCase("Appointment")) {
                    try {
                        if (bundle.getString("jasondata") != null) {
                            object = new JSONObject(bundle.getString("jasondata"));
                            id = String.valueOf(object.get("id"));
                            type = String.valueOf(object.get("type"));

                        } else {
                            id = String.valueOf(bundle.get("id"));
                            type = String.valueOf(bundle.get("type"));
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }

                    startActivity(new Intent(DashBoardActivity.this, ScheduleListActivity.class));
                }
                if (bundle.getString("type").equalsIgnoreCase("Cancelled")) {
                    try {
                        if (bundle.getString("jasondata") != null) {
                            object = new JSONObject(bundle.getString("jasondata"));
                            id = String.valueOf(object.get("id"));
                            type = String.valueOf(object.get("type"));

                        } else {
                            id = String.valueOf(bundle.get("id"));
                            type = String.valueOf(bundle.get("type"));
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }

                    startActivity(new Intent(DashBoardActivity.this, ScheduleListActivity.class));
                }
                if (bundle.getString("type").equalsIgnoreCase("Connected")) {
                    try {
                        if (bundle.getString("jasondata") != null) {
                            object = new JSONObject(bundle.getString("jasondata"));
                            id = String.valueOf(object.get("id"));
                            type = String.valueOf(object.get("type"));

                        } else {
                            id = String.valueOf(bundle.get("id"));
                            type = String.valueOf(bundle.get("type"));
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }

                    startActivity(new Intent(DashBoardActivity.this, MyPatientsActivity.class));
                }
                if ((Objects.requireNonNull(bundle.getString("type")).equalsIgnoreCase("chat_notification"))) {
                    Intent intent = new Intent(this, ChatActivity.class);
                    intent.putExtra("PATIENT_ID", bundle.getString("user"));
                    intent.putExtra("BACKSTACK", "ChatListActivity");
                    startActivity(intent);
                }

            }
        }
    }

    //onclick
    @OnClick({R.id.ivOpenDrawer, R.id.lrQrCodeScanner, R.id.ivRight, R.id.ll_my_patient, R.id.ll_all_prescription, R.id.ll_patient_document,
            R.id.ll_prescribed_draft, R.id.ll_my_note, R.id.ll_my_hospital, R.id.ll_my_schedule, R.id.ivNotification, R.id.lrHome,
            R.id.lrMyProfile, R.id.ivselect_hospital, R.id.lrMySchedule, R.id.lrMyWallet, R.id.lrChat, R.id.lrContactUs, R.id.lrAboutUs, R.id.lrTermsConditions,
            R.id.lrChangePass, R.id.li_how_to_connect, R.id.li_datadictionary, R.id.lrLogout, R.id.li_select_hospital, R.id.li_videocalls, R.id.ivwallet})
    public void onViewClicked(View view) {
        switch (view.getId()) {
            case R.id.ivOpenDrawer:
                drawerLayout.openDrawer(GravityCompat.START);
                break;
            case R.id.ivRight:
                dialog.show();
                break;
            case R.id.li_how_to_connect:
                startActivity(new Intent(DashBoardActivity.this, How_it_works.class));
                AppUtils.startFromRightToLeft(DashBoardActivity.this);
                break;

            case R.id.li_datadictionary:
                startActivity(new Intent(DashBoardActivity.this, DoctorDictionaryActivity.class));
                AppUtils.startFromRightToLeft(DashBoardActivity.this);
                break;

            case R.id.ivselect_hospital:
                startActivity(new Intent(DashBoardActivity.this, SelectIndividual_Hospital_Activity.class));
                AppUtils.startFromRightToLeft(DashBoardActivity.this);
                break;

            case R.id.li_videocalls:
                startActivity(new Intent(DashBoardActivity.this, VideoListActivity.class));
                AppUtils.startFromRightToLeft(DashBoardActivity.this);
                break;
            case R.id.ivNotification:
                startActivity(new Intent(DashBoardActivity.this, NotificationActivity.class));
                AppUtils.startFromRightToLeft(DashBoardActivity.this);
                break;
            case R.id.ll_my_patient:
                startActivity(new Intent(DashBoardActivity.this, MyPatientsActivity.class));
                AppUtils.startFromRightToLeft(DashBoardActivity.this);
                break;
            case R.id.ll_all_prescription:
                startActivity(new Intent(DashBoardActivity.this, PrescriptionsActivity.class));
                AppUtils.startFromRightToLeft(DashBoardActivity.this);
                break;
            case R.id.ll_patient_document:
                startActivity(new Intent(DashBoardActivity.this, PatientsDocsActivity.class).putExtra("SELECTPATIENT", "DOCUMENT"));
                AppUtils.startFromRightToLeft(DashBoardActivity.this);
                break;
            case R.id.ll_prescribed_draft:
                // startActivity(new Intent(DashBoardActivity.this, PrescriptedDraftActivity.class));
                AppUtils.startFromRightToLeft(DashBoardActivity.this);
                break;
            case R.id.ll_my_note:
                startActivity(new Intent(DashBoardActivity.this, PatientsDocsActivity.class).putExtra("SELECTPATIENT", "MYNOTE"));
                AppUtils.startFromRightToLeft(DashBoardActivity.this);
                break;
            case R.id.ll_my_hospital:
                startActivity(new Intent(DashBoardActivity.this, HospitalActivity.class));
                AppUtils.startFromRightToLeft(DashBoardActivity.this);
                break;
            case R.id.ll_my_schedule:
                startActivity(new Intent(DashBoardActivity.this, ScheduleListActivity.class));
                AppUtils.startFromRightToLeft(DashBoardActivity.this);
                break;
            case R.id.lrHome:
                drawerLayout.closeDrawer(GravityCompat.START);
                break;
            case R.id.lrMyProfile:
                startActivity(new Intent(DashBoardActivity.this, ProfileActivity.class));
                drawerLayout.closeDrawer(GravityCompat.START);
                break;
            case R.id.li_select_hospital:
                startActivity(new Intent(DashBoardActivity.this, SelectHospitalActivity.class).putExtra("BackArrow", true));
                drawerLayout.closeDrawer(GravityCompat.START);
                break;
            case R.id.lrMySchedule:
                startActivity(new Intent(DashBoardActivity.this, ScheduleListActivity.class));
                drawerLayout.closeDrawer(GravityCompat.START);
                break;
            case R.id.lrMyWallet:
                startActivity(new Intent(DashBoardActivity.this, WalletActivity.class));
                drawerLayout.closeDrawer(GravityCompat.START);
                break;
            case R.id.lrQrCodeScanner:
                startActivity(new Intent(DashBoardActivity.this, ScannerActivity.class));
                drawerLayout.closeDrawer(GravityCompat.START);
                break;
            case R.id.lrChat:
                startActivity(new Intent(DashBoardActivity.this, ChatListActivity.class));
                drawerLayout.closeDrawer(GravityCompat.START);
                break;
            case R.id.lrContactUs:
                startActivity(new Intent(DashBoardActivity.this, ContactUsActivity.class));
                drawerLayout.closeDrawer(GravityCompat.START);
                break;
            case R.id.lrAboutUs:
                startActivity(new Intent(DashBoardActivity.this, AboutUsActivity.class));
                drawerLayout.closeDrawer(GravityCompat.START);
                break;
            case R.id.lrTermsConditions:
                startActivity(new Intent(DashBoardActivity.this, TermsConditionsActivity.class));
                drawerLayout.closeDrawer(GravityCompat.START);
                break;
            case R.id.lrChangePass:
                startActivity(new Intent(DashBoardActivity.this, ResetActivity.class));
                drawerLayout.closeDrawer(GravityCompat.START);
                break;

            case R.id.ivwallet:
                myWalletAPI();
                break;

            case R.id.lrLogout:
                new AlertDialog.Builder(this)
                        .setMessage(getString(R.string.are_you_sure_want_logout))
                        .setPositiveButton(getString(R.string.yes), new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialogInterface, int i) {
                                dialogInterface.dismiss();
                                logOutApi();
                            }
                        })
                        .setNegativeButton(getString(R.string.no), new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialogInterface, int i) {
                                dialogInterface.dismiss();
                            }
                        }).show();

                drawerLayout.closeDrawer(GravityCompat.START);

                break;

        }
    }

    //onbackpress
    @Override
    public void onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            if (getSupportFragmentManager().getBackStackEntryCount() > 0) {
                getSupportFragmentManager().popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE);
            } else {
                long now = System.currentTimeMillis();
                if (now - lastBack >= 2000) {
                    lastBack = now;
                    Toast.makeText(this, getString(R.string.please_back), Toast.LENGTH_SHORT).show();
                } else {
                    super.onBackPressed();
                }
            }
        }
    }

    @Override
    public void onResume() {
        super.onResume();

        //handler for count
        runnable = new Runnable() {
            public void run() {
                counthandler();
            }
        };
        runnable.run();
    }

    //handler
    public void counthandler() {
        //count notification api
        notificationCountApi();
        handler.postDelayed(runnable, 15000);
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (handler != null)
            handler.removeCallbacksAndMessages(null);
    }

    //notification count
    private void notificationCountApi() {
        if (AppUtils.isConnectedToInternet(getActivity())) {

            JSONObject params = new JSONObject();
            try {
                params.put("user_id", MySharedPreferences.getMySharedPreferences().getDoctorID()).toString();
                params.put("access_token", MySharedPreferences.getMySharedPreferences().getAccessToken());
                params.put("user_device_id", MySharedPreferences.getMySharedPreferences().getDeviceId());
                params.put("role", "Doctor");
            } catch (JSONException e) {
                e.printStackTrace();
            }
            Log.e("Notification --->", params.toString());

            JsonParser jsonParser = new JsonParser();
            JsonObject object = (JsonObject) jsonParser.parse(params.toString());

            Call<NotificationCountResponse> call;
            call = RetrofitRestClient_Encryption.getInstance().notification_count_Api(object);
            if (call == null) return;

            call.enqueue(new Callback<NotificationCountResponse>() {
                @Override
                public void onResponse(@NonNull Call<NotificationCountResponse> call, @NonNull Response<NotificationCountResponse> response) {
                    NotificationCountResponse countResponse;
                    if (response.isSuccessful()) {
                        countResponse = response.body();
                        if (Objects.requireNonNull(countResponse).getCode() == 200) {
                            txtNotiCount.setVisibility(View.VISIBLE);
                            String count = String.valueOf(countResponse.getNotificationcount());
                            if (countResponse.getNotificationcount() == 0) {
                                txtNotiCount.setVisibility(View.GONE);
                            } else {
                                txtNotiCount.setText(count);
                                txtNotiCount.setVisibility(View.VISIBLE);
                            }

                        } else if (Objects.requireNonNull(countResponse).getCode() == 999) {
                            Toast.makeText(getActivity(), getResources().getString(R.string.unauthorize_attempt), Toast.LENGTH_LONG).show();
                            logout();
                        }
                    } else {
                        showSnackBar(getActivity(), response.message());
                    }
                }

                @Override
                public void onFailure(@NonNull Call<NotificationCountResponse> call, @NonNull Throwable t) {
                    if (t instanceof SocketTimeoutException) {
                        showSnackBar(getActivity(), getString(R.string.connection_timeout));
                    } else {
                        t.printStackTrace();
                        showSnackBar(getActivity(), getString(R.string.something_went_wrong));
                    }
                }
            });
        } else {
            showSnackBar(getActivity(), getString(R.string.no_internet));
        }
    }


    //logout api
    private void logOutApi() {
        if (AppUtils.isConnectedToInternet(getActivity())) {
            showProgressDialog(this);
            JSONObject params = new JSONObject();
            try {
                params.put("user_id", MySharedPreferences.getMySharedPreferences().getDoctorID()).toString();
                params.put("user_device_id", MySharedPreferences.getMySharedPreferences().getDeviceId());
                params.put("access_token", MySharedPreferences.getMySharedPreferences().getAccessToken());
                params.put("role", "Doctor");
            } catch (JSONException e) {
                e.printStackTrace();
            }
            Log.e("Logout--->", params.toString());
            JsonParser jsonParser = new JsonParser();
            JsonObject object = (JsonObject) jsonParser.parse(params.toString());

            Call<LogOutResponse> call;
            call = RetrofitRestClient_Encryption.getInstance().getLogOutApi(object);
            if (call == null) return;
            call.enqueue(new Callback<LogOutResponse>() {
                @Override
                public void onResponse(@NonNull Call<LogOutResponse> call, @NonNull Response<LogOutResponse> response) {
                    hideProgressDialog();
                    LogOutResponse logInResponse;
                    if (response.isSuccessful()) {
                        logInResponse = response.body();
                        if (Objects.requireNonNull(logInResponse).getCode() == 200) {
                            Toast.makeText(DashBoardActivity.this, logInResponse.getMessage(), Toast.LENGTH_SHORT).show();
                            MySharedPreferences mySharedPreferences = MySharedPreferences.getMySharedPreferences();
                            mySharedPreferences.setLogin(false);
                            String userid;
                            String device_id = mySharedPreferences.getDeviceId();
                            String login_id = mySharedPreferences.getUserLoginId();
                            String password = mySharedPreferences.getPassword();
                            String type = mySharedPreferences.gettype();
                            if (type.equalsIgnoreCase("mobile"))
                                userid = login_id.substring(3);
                            else
                                userid = login_id;
                            boolean isRemember = mySharedPreferences.isRemember();
                            Intent intent = new Intent(getActivity(), LoginActivity.class);
                            mySharedPreferences.clearPreferences();
                            mySharedPreferences.setDeviceId(device_id);
                            mySharedPreferences.setPassword(password);
                            mySharedPreferences.setRemember(isRemember);
                            mySharedPreferences.setUserLoginId(userid);
                            mySharedPreferences.settype(type);

                            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                            startActivity(intent);
                        } else if (Objects.requireNonNull(logInResponse).getCode() == 999) {
                            Toast.makeText(getActivity(), getResources().getString(R.string.unauthorize_attempt), Toast.LENGTH_LONG).show();
                            logout();
                        } else {
                            showSnackBar(getActivity(), logInResponse.getMessage());
                        }
                    } else {
                        showSnackBar(getActivity(), response.message());
                    }
                }

                @Override
                public void onFailure(@NonNull Call<LogOutResponse> call, @NonNull Throwable t) {
                    hideProgressDialog();
                    if (t instanceof SocketTimeoutException) {
                        showSnackBar(getActivity(), getString(R.string.connection_timeout));
                    } else {
                        t.printStackTrace();
                        showSnackBar(getActivity(), getString(R.string.something_went_wrong));
                    }
                }
            });

        } else {
            showSnackBar(getActivity(), getString(R.string.no_internet));
        }
    }

}
