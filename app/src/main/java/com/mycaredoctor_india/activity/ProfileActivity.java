package com.mycaredoctor_india.activity;

import android.accounts.AuthenticatorException;
import android.accounts.NetworkErrorException;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.AppCompatTextView;
import android.view.View;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mikhaellopez.circularimageview.CircularImageView;
import com.mycaredoctor_india.R;
import com.mycaredoctor_india.dialog.DoctorProfileDialog;
import com.mycaredoctor_india.dialog.TockenDialog;
import com.mycaredoctor_india.model.LogOutResponse;
import com.mycaredoctor_india.retrofit.RetrofitRestClient;
import com.mycaredoctor_india.retrofit.RetrofitRestClient_Encryption;
import com.mycaredoctor_india.util.AppUtils;
import com.mycaredoctor_india.util.CameraPhoto;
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

public class ProfileActivity extends BaseActivity {

    @BindView(R.id.profile_image)
    CircularImageView profileImage;
    @BindView(R.id.txt_user_name)
    AppCompatTextView txtUserName;
    @BindView(R.id.txt_header_title)
    AppCompatTextView txtHeaderTitle;
    @BindView(R.id.txt_user_emailID)
    AppCompatTextView txtUserEmailID;
    TockenDialog dialog;
    @BindView(R.id.txt_specialist)
    AppCompatTextView txtSpecialist;
    private String userChoosenTask, picturePath = "";
    private CameraPhoto cameraPhoto;
    public static final int MY_PERMISSIONS_REQUEST_WRITE_STORAGE = 101;
    public static final int MY_PERMISSIONS_REQUEST_STORAGE = 100;
    public static final int MY_PERMISSIONS_REQUEST_CAMERA = 150;
    private int PICK_CAMERA_REQUEST = 2;
    private int PICK_IMAGE_REQUEST = 1;
    private DoctorProfileDialog doctorProfileDialog;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);
        ButterKnife.bind(this);
        doctorProfileDialog=new DoctorProfileDialog(getActivity());
                txtHeaderTitle.setText(R.string.profile);
        dialog = new TockenDialog(this);
        txtUserName.setText("Dr." +" "+MySharedPreferences.getMySharedPreferences().getDoctorName());
        txtUserEmailID.setText(MySharedPreferences.getMySharedPreferences().getEmail());
        txtSpecialist.setText(MySharedPreferences.getMySharedPreferences().getSpecialist());
        Glide.with(this)
                .load(MySharedPreferences.getMySharedPreferences().getUserProfilePic())
                .into(profileImage);
    }

    @Override
    public void onResume() {
        super.onResume();
        txtUserName.setText("Dr." +" "+MySharedPreferences.getMySharedPreferences().getDoctorName());
        txtUserEmailID.setText(MySharedPreferences.getMySharedPreferences().getEmail());
        txtSpecialist.setText(MySharedPreferences.getMySharedPreferences().getSpecialist());
        Glide.with(this)
                .load(MySharedPreferences.getMySharedPreferences().getUserProfilePic())
                .into(profileImage);
    }

    //click
    @OnClick({R.id.ivBackArrow,R.id.ivRight,R.id.profile_image,R.id.lrEditProfile,R.id.lrMyschedule,R.id.lrAboutUs,R.id.li_weekschdule,
            R.id.lrChangePassword,R.id.lrContactUs,R.id.lrChange_language,R.id.lrTermsConditions,R.id.lrLogout})
    public void onViewClicked(View view) {
        switch (view.getId()) {
            case R.id.ivBackArrow:
                finish();
                AppUtils.finishFromLeftToRight(ProfileActivity.this);
                break;
            case R.id.profile_image:
                doctorProfileDialog.show();
                Glide.with(this)
                        .load(MySharedPreferences.getMySharedPreferences().getUserProfilePic())
                        .into(doctorProfileDialog.imagecamera);

                doctorProfileDialog.imagecamera.setOnClickListener(v -> {
                    Intent i = new Intent(getActivity(), FullImageActivity.class);
                    i.putExtra("URL", MySharedPreferences.getMySharedPreferences().getUserProfilePic());
                    doctorProfileDialog.dismiss();
                    startActivity(i);
                });
                break;
            case R.id.ivRight:
                dialog.show();
                break;
            case R.id.lrEditProfile:
                startActivity(new Intent(ProfileActivity.this,EditProfileActivity.class));
                AppUtils.startFromRightToLeft(ProfileActivity.this);
                break;
            case R.id.lrMyschedule:
                startActivity(new Intent(ProfileActivity.this,ScheduleListActivity.class));
                AppUtils.startFromRightToLeft(ProfileActivity.this);
                break;
            case R.id.lrAboutUs:
                startActivity(new Intent(ProfileActivity.this,AboutUsActivity.class));
                AppUtils.startFromRightToLeft(ProfileActivity.this);
                break;
            case R.id.lrChangePassword:
                startActivity(new Intent(ProfileActivity.this,ResetActivity.class));
                AppUtils.startFromRightToLeft(ProfileActivity.this);
                break;
            case R.id.lrContactUs:
                startActivity(new Intent(ProfileActivity.this,ContactUsActivity.class));
                AppUtils.startFromRightToLeft(ProfileActivity.this);
                break;
            case R.id.lrChange_language:
                startActivity(new Intent(ProfileActivity.this,ChangeLanguageActivity.class)
                        .putExtra("LANGUAGE","PROFILE"));
                AppUtils.startFromRightToLeft(ProfileActivity.this);
                break;
            case R.id.lrTermsConditions:
                startActivity(new Intent(ProfileActivity.this,TermsConditionsActivity.class));
                AppUtils.startFromRightToLeft(ProfileActivity.this);
                break;
            case R.id.li_weekschdule:
                startActivity(new Intent(ProfileActivity.this,WeekScheduleActivity.class));
                AppUtils.startFromRightToLeft(ProfileActivity.this);
                break;
            case R.id.lrLogout:
                new AlertDialog.Builder(this)
                        .setMessage(getString(R.string.are_you_sure_want_logout))
                        .setPositiveButton(getString(R.string.yes),new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialogInterface,int i) {
                                dialogInterface.dismiss();
                                logOutApi();
                            }
                        })
                        .setNegativeButton(getString(R.string.no),new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialogInterface,int i) {
                                dialogInterface.dismiss();
                            }
                        }).show();

                break;
        }
    }

    //logout api
    private void logOutApi() {
        if (AppUtils.isConnectedToInternet(getActivity())) {
            showProgressDialog(ProfileActivity.this);
            JSONObject params = new JSONObject();
            try {
                params.put("user_id", MySharedPreferences.getMySharedPreferences().getDoctorID()).toString();
                params.put("user_device_id",MySharedPreferences.getMySharedPreferences().getDeviceId());
                params.put("access_token",MySharedPreferences.getMySharedPreferences().getAccessToken());
                params.put("role", "Doctor");
            } catch (JSONException e) {
                e.printStackTrace();
            }

            JsonParser jsonParser = new JsonParser();
            JsonObject object = (JsonObject) jsonParser.parse(params.toString());

            Call<LogOutResponse> call;
            call = RetrofitRestClient_Encryption.getInstance().getLogOutApi(object);
            if (call == null) return;

            call.enqueue(new Callback<LogOutResponse>() {
                @Override
                public void onResponse(@NonNull Call<LogOutResponse> call,@NonNull Response<LogOutResponse> response) {
                    hideProgressDialog();
                    LogOutResponse logInResponse;
                    if (response.isSuccessful()) {
                        logInResponse = response.body();
                        if (Objects.requireNonNull(logInResponse).getCode() == 200) {
                            Toast.makeText(ProfileActivity.this,logInResponse.getMessage(),Toast.LENGTH_SHORT).show();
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

                            Intent intent = new Intent(getActivity(),LoginActivity.class);
                            mySharedPreferences.clearPreferences();
                            mySharedPreferences.setDeviceId(device_id);
                            mySharedPreferences.setPassword(password);
                            mySharedPreferences.setRemember(isRemember);
                            mySharedPreferences.setUserLoginId(userid);
                            mySharedPreferences.settype(type);
                            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                            startActivity(intent);

                        } else if (Objects.requireNonNull(logInResponse).getCode() == 999) {
                            Toast.makeText(getActivity(),getResources().getString(R.string.unauthorize_attempt),Toast.LENGTH_LONG).show();
                            logout();
                        } else {
                            showSnackBar(getActivity(),logInResponse.getMessage());
                        }

                    } else {
                        showSnackBar(getActivity(),response.message());
                    }
                }

                @Override
                public void onFailure(@NonNull Call<LogOutResponse> call,@NonNull Throwable t) {
                    hideProgressDialog();
                    getMethodFailure(t);
                }
            });

        } else {
            showSnackBar(getActivity(),getString(R.string.please_check_your_network));
        }
    }

    public void getMethodFailure(Throwable t) {
        try {
            if (t instanceof SocketTimeoutException) {
                showSnackBar(getActivity(),getString(R.string.connection_timeout));
            } else if (t instanceof NetworkErrorException) {
                showSnackBar(getActivity(),getString(R.string.network_error));
            } else if (t instanceof AuthenticatorException) {
                showSnackBar(getActivity(),getString(R.string.authentiation_error));
            } else {
                showSnackBar(getActivity(),getResources().getString(R.string.something_went_wrong));
            }
        } catch (Exception e) {

        }
    }

}
