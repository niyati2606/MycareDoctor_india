
package com.mycaredoctor_india.activity;

import android.accounts.AuthenticatorException;
import android.accounts.NetworkErrorException;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;

import androidx.annotation.NonNull;

import android.text.TextUtils;
import android.util.Base64;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.chaos.view.PinView;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.iid.FirebaseInstanceId;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mycaredoctor_india.dialog.ActivationDialog;
import com.mycaredoctor_india.model.EmailVerifyResponse;
import com.mycaredoctor_india.model.GeneralResponse;
import com.mycaredoctor_india.model.LogInResponse;
import com.mycaredoctor_india.model.RegisterResponse;
import com.mycaredoctor_india.model.UpdateProfileResponse;
import com.mycaredoctor_india.model.UserDetail;
import com.mycaredoctor_india.R;
import com.mycaredoctor_india.model.WeeklyModel;
import com.mycaredoctor_india.retrofit.RetrofitRestClient;
import com.mycaredoctor_india.retrofit.RetrofitRestClient_Encryption;
import com.mycaredoctor_india.util.AppUtils;
import com.mycaredoctor_india.chat.FireBaseConstant;
import com.mycaredoctor_india.util.MySharedPreferences;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.net.SocketTimeoutException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Objects;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class VerifyActivity extends BaseActivity {

    private static final String TAG = "VerifyActivity";
    @BindView(R.id.firstPinView)
    PinView firstPinView;
    String getInt, name, email, phone_no, expertise, country, state, city, reportfee, password, confirmPass, role, clinicName, address,
            mor_startTime, mor_endTime, eve_startTime, eve_endTime, profile_pic, myCareId, consultant_fee, experince = "";
    String bank_name = "", branch_name = "", ac_number = "", ifs_code = "", note = "";
    @BindView(R.id.btn_continue)
    Button btnContinue;
    @BindView(R.id.txt_resend_otp)
    TextView txtResendOtp;
    DatabaseReference reference;
    int resend_counter = 1;
    String degree;
    public ArrayList<Integer> hospitalSelectedList;
    String country_name, counrty_code,encodedImage;

    ActivationDialog cardwallet;
public static int logincounter=0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_verify);
        ButterKnife.bind(this);
        initView();
    }

    private void initView() {
        //firebase reference to get path of real time database
        reference = FirebaseDatabase.getInstance().getReference();
        cardwallet = new ActivationDialog(getActivity());
        Intent intent = getIntent();
        if (intent != null) {
            getInt = intent.getStringExtra("INTENT");
            name = intent.getStringExtra("NAME");
            email = intent.getStringExtra("EMAIL");
            phone_no = intent.getStringExtra("PHONENUM");
            experince = intent.getStringExtra("experiance");
            myCareId = intent.getStringExtra("MYCAREID");
            expertise = intent.getStringExtra("EXPERTISE");
            degree = intent.getStringExtra("DEGREE");
            country = intent.getStringExtra("COUNTRY");
            state = intent.getStringExtra("STATE");
            city = intent.getStringExtra("CITY");
            reportfee = intent.getStringExtra("REPORT_FEE");
            password = intent.getStringExtra("PASSWORD");
            confirmPass = intent.getStringExtra("CONFIRMPASSWORD");
            clinicName = intent.getStringExtra("CLINICNAME");
            address = intent.getStringExtra("ADDRESS");
            mor_startTime = intent.getStringExtra("MOR_STARTTIME");
            mor_endTime = intent.getStringExtra("MOR_ENDTIME");
            eve_startTime = intent.getStringExtra("EVE_STARTTIME");
            eve_endTime = intent.getStringExtra("EVE_ENDTIME");
            profile_pic = intent.getStringExtra("PROFILE_PIC");
            consultant_fee = intent.getStringExtra("CONSULTANT_FEE");
            bank_name = intent.getStringExtra("bank_name");
            branch_name = intent.getStringExtra("branch_name");
            ac_number = intent.getStringExtra("ac_number");
            ifs_code = intent.getStringExtra("ifs_code");
            note = intent.getStringExtra("note");
            role = intent.getStringExtra("ROLE");
            Bundle b = getIntent().getExtras();
            hospitalSelectedList = (ArrayList<Integer>) b.getSerializable("HOSPITAL_LIST");
            country_name = intent.getStringExtra("COUNTRY_NAME");
            counrty_code = intent.getStringExtra("COUNTRY_CODE");
          /*  if (getInt.equalsIgnoreCase("NUMBER_LOGIN")||getInt.equalsIgnoreCase("LOGIN_EMAIL"))
            {
                logincounter++;
            }*/
        }
      /*  if (logincounter>=3)
        {
            finish();
        Toast.makeText(getActivity(),R.string.send_otp_validation,Toast.LENGTH_LONG).show();
        }*/
    }

    private void sendOTP() {
        if (AppUtils.isConnectedToInternet(getActivity())) {
            showProgressDialog(VerifyActivity.this);
            JSONObject params=new JSONObject();
            try {
                params.put("mobile_no", counrty_code + phone_no);
                params.put("role", "Doctor");
                params.put("email", email);
            } catch (JSONException e) {
                e.printStackTrace();
            }
            JsonParser jsonParser = new JsonParser();
            JsonObject object = (JsonObject) jsonParser.parse(params.toString());

            Call<GeneralResponse> call;
            call = RetrofitRestClient_Encryption.getInstance().getOtpSendApi(object);

            if (call == null) return;

            call.enqueue(new Callback<GeneralResponse>() {
                @Override
                public void onResponse(@NonNull Call<GeneralResponse> call, @NonNull Response<GeneralResponse> response) {
                    hideProgressDialog();
                    GeneralResponse generalResponse;
                    if (response.isSuccessful()) {
                        generalResponse = response.body();
                        if (Objects.requireNonNull(generalResponse).getCode() == 200) {
                            Toast.makeText(VerifyActivity.this, generalResponse.getMessage(), Toast.LENGTH_SHORT).show();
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
                public void onFailure(@NonNull Call<GeneralResponse> call, @NonNull Throwable t) {
                    hideProgressDialog();
                    getMethodFailure(t);
                }
            });

        } else {
            showSnackBar(getActivity(), getString(R.string.please_check_your_network));
        }
    }

    @OnClick({R.id.btn_continue, R.id.txt_resend_otp, R.id.ivBackArrow})
    public void onViewClicked(View view) {
        switch (view.getId()) {
            case R.id.btn_continue:
                if (TextUtils.isEmpty(AppUtils.getText(firstPinView))) {
                    showSnackBar(getActivity(), getString(R.string.please_enter_otp));
                } else {
                    if (getInt.equalsIgnoreCase("SIGNUP") || getInt.equalsIgnoreCase("FORGOTPASS") ||
                            getInt.equalsIgnoreCase("NUMBER_LOGIN")) {
                        VerifyOtpApi(counrty_code + phone_no);
                        // signUpApiCall();


                    } else if (getInt.equalsIgnoreCase("LOGIN_EMAIL") || getInt.equalsIgnoreCase("LOGIN_MYCAREID")) {
                        VerifyOtpApi(phone_no);
                    } else if (getInt.equalsIgnoreCase("EDITPROFILR")) {
                        VerifyOtpApi(counrty_code + phone_no);
                    }
                }
                break;
            case R.id.txt_resend_otp:
                firstPinView.getText().clear();
                if (resend_counter == 1) {
                    resend_ApiCall();
                    resend_counter++;
                } else if (resend_counter == 2) {
                    resend_ApiCall();
                    resend_counter++;
                } else if (resend_counter == 3) {
                    resend_ApiCall();
                    resend_counter++;
                } else {
              //      showSnackBar(this, getResources().getString(R.string.send_otp_validation));
                    Toast.makeText(getActivity(), getString(R.string.send_otp_validation), Toast.LENGTH_LONG).show();
                    SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
                    String currentDateandTime = sdf.format(new Date());
                    MySharedPreferences.getMySharedPreferences().setcurrentDatetime(currentDateandTime);
                    finish();
                }

                break;
            case R.id.ivBackArrow:
                finish();
                AppUtils.finishFromLeftToRight(this);

                break;
        }
    }


    private void resend_ApiCall() {
        if (getInt.equalsIgnoreCase("SIGNUP")) {
            sendOTP();
        } else if (getInt.equalsIgnoreCase("FORGOTPASS")) {
            forgotSendOTP();
        } else if (getInt.equalsIgnoreCase("NUMBER_LOGIN")) {
            sendOTPLoginPhone();
        } else if (getInt.equalsIgnoreCase("LOGIN_EMAIL")) {
            sendOTPForEmail();
        } else if (getInt.equalsIgnoreCase("EDITPROFILR")) {
            sendOTPforChangeNumberInEditProfile();
        } else if (getInt.equalsIgnoreCase("LOGIN_MYCAREID")) {
            sendOTPForMyCareId();
        }
    }

    private void sendOTPforChangeNumberInEditProfile() {
        if (AppUtils.isConnectedToInternet(getActivity())) {
            showProgressDialog(VerifyActivity.this);
            JSONObject params=new JSONObject();
            try {
                params.put("mobile_no", "+91" + phone_no);
                params.put("role", "Doctor");
                params.put("email", "");
            } catch (JSONException e) {
                e.printStackTrace();
            }
            JsonParser jsonParser = new JsonParser();
            JsonObject object = (JsonObject) jsonParser.parse(params.toString());

            Call<GeneralResponse> call;
            call = RetrofitRestClient_Encryption.getInstance().getOtpSendApi(object);

            if (call == null) return;

            call.enqueue(new Callback<GeneralResponse>() {
                @Override
                public void onResponse(@NonNull Call<GeneralResponse> call, @NonNull Response<GeneralResponse> response) {
                    hideProgressDialog();
                    GeneralResponse generalResponse;
                    if (response.isSuccessful()) {
                        generalResponse = response.body();
                        if (Objects.requireNonNull(generalResponse).getCode() == 200) {
                            Toast.makeText(VerifyActivity.this, generalResponse.getMessage(), Toast.LENGTH_SHORT).show();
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
                public void onFailure(@NonNull Call<GeneralResponse> call, @NonNull Throwable t) {
                    hideProgressDialog();
                    getMethodFailure(t);
                }
            });
        } else {
            showSnackBar(getActivity(), getString(R.string.please_check_your_network));
        }
    }

    private void sendOTPForMyCareId() {
        if (AppUtils.isConnectedToInternet(getActivity())) {
            showProgressDialog(VerifyActivity.this);
            HashMap<String, String> params = new HashMap<>();
            params.put("mycareid", myCareId);
            params.put("password", password);
            params.put("accosited_type", role);

            Call<EmailVerifyResponse> call;
            call = RetrofitRestClient.getInstance().getMycareIdVerifyOtp(params);

            if (call == null) return;

            call.enqueue(new Callback<EmailVerifyResponse>() {
                @Override
                public void onResponse(@NonNull Call<EmailVerifyResponse> call, @NonNull Response<EmailVerifyResponse> response) {
                    hideProgressDialog();
                    EmailVerifyResponse verifyResponse;
                    if (response.isSuccessful()) {
                        verifyResponse = response.body();
                        if (Objects.requireNonNull(verifyResponse).getCode() == 200) {
                            Toast.makeText(VerifyActivity.this, verifyResponse.getMessage(), Toast.LENGTH_SHORT).show();

                        } else if (Objects.requireNonNull(verifyResponse).getCode() == 999) {
                            Toast.makeText(getActivity(), getResources().getString(R.string.unauthorize_attempt), Toast.LENGTH_LONG).show();
                            logout();
                        } else {
                            showSnackBar(getActivity(), verifyResponse.getMessage());
                        }

                    } else {
                        showSnackBar(getActivity(), response.message());
                    }
                }

                @Override
                public void onFailure(@NonNull Call<EmailVerifyResponse> call, @NonNull Throwable t) {
                    hideProgressDialog();
                    getMethodFailure(t);
                }
            });

        } else {
            showSnackBar(getActivity(), getString(R.string.please_check_your_network));
        }
    }

    private void sendOTPForEmail() {
        if (AppUtils.isConnectedToInternet(getActivity())) {
            showProgressDialog(VerifyActivity.this);
            JSONObject params=new JSONObject();
            try {
                params.put("email", email);
                params.put("role", "Doctor");
                params.put("password", password);
                params.put("accosited_type", role);
            } catch (JSONException e) {
                e.printStackTrace();
            }
            Log.e("Loginwith Email---->",params.toString());
            JsonParser jsonParser = new JsonParser();
            JsonObject object = (JsonObject) jsonParser.parse(params.toString());

            Call<EmailVerifyResponse> call;
            call = RetrofitRestClient_Encryption.getInstance().getEmailVerifyOtp(object);

            if (call == null) return;

            call.enqueue(new Callback<EmailVerifyResponse>() {
                @Override
                public void onResponse(@NonNull Call<EmailVerifyResponse> call, @NonNull Response<EmailVerifyResponse> response) {
                    hideProgressDialog();
                    EmailVerifyResponse verifyResponse;
                    if (response.isSuccessful()) {
                        verifyResponse = response.body();
                        if (Objects.requireNonNull(verifyResponse).getCode() == 200) {
                            Toast.makeText(VerifyActivity.this, verifyResponse.getMessage(), Toast.LENGTH_SHORT).show();

                            //  loginApi(email);

                        } else if (Objects.requireNonNull(verifyResponse).getCode() == 999) {
                            Toast.makeText(getActivity(), getResources().getString(R.string.unauthorize_attempt), Toast.LENGTH_LONG).show();
                            logout();
                        } else {
                            showSnackBar(getActivity(), verifyResponse.getMessage());
                        }

                    } else {
                        showSnackBar(getActivity(), response.message());
                    }
                }

                @Override
                public void onFailure(@NonNull Call<EmailVerifyResponse> call, @NonNull Throwable t) {
                    hideProgressDialog();
                    getMethodFailure(t);
                }
            });

        } else {
            showSnackBar(getActivity(), getString(R.string.please_check_your_network));
        }
    }

    /*
     *Login api
     * */
    private void loginApi(final String loginId) {
        if (AppUtils.isConnectedToInternet(this)) {
            showProgressDialog(VerifyActivity.this);
            JSONObject params = new JSONObject();
            try {
                params.put("email", loginId);
                params.put("password", password);
                params.put("fcmtoken", MySharedPreferences.getMySharedPreferences().getFcmToken());
                params.put("user_device_id", MySharedPreferences.getMySharedPreferences().getDeviceId());
                params.put("role", "Doctor");
                params.put("accosited_type", role);
                //      params.put("country_code", counrty_code);
                //       params.put("country_code_name", country_name);

            } catch (JSONException e) {
                e.printStackTrace();
            }
            Log.e("Login --->", params.toString());

            JsonParser jsonParser = new JsonParser();
            JsonObject object = (JsonObject) jsonParser.parse(params.toString());

            Call<LogInResponse> call;
            call = RetrofitRestClient_Encryption.getInstance().getLogInApi(object);
            if (call == null) return;

            call.enqueue(new Callback<LogInResponse>() {
                @Override
                public void onResponse(@NonNull Call<LogInResponse> call, @NonNull Response<LogInResponse> response) {
                    hideProgressDialog();
                    LogInResponse logInResponse;
                    if (response.isSuccessful()) {
                        logInResponse = response.body();
                        if (Objects.requireNonNull(logInResponse).getCode() == 200) {
                            Toast.makeText(VerifyActivity.this, logInResponse.getMessage(), Toast.LENGTH_SHORT).show();
                            UserDetail userDetail = new UserDetail(String.valueOf(logInResponse.getData().getId()), logInResponse.getData().getName(), logInResponse.getData().getEmail(), logInResponse.getData().getMobileNo(), logInResponse.getData().getImage(), FirebaseInstanceId.getInstance().getToken(), "online", "android");
                            reference.child(FireBaseConstant.USERTABLE).child("DR" + String.valueOf(logInResponse.getData().getId())).setValue(userDetail);
                            setLoginUserData(logInResponse.getData(), loginId);
                            if (role.equalsIgnoreCase("Hospital")) {
                                startActivity(new Intent(VerifyActivity.this, SelectHospitalActivity.class).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK));
                                finish();
                            } else {
                                timerCheckApi();
                            }
                            AppUtils.startFromRightToLeft(VerifyActivity.this);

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
                public void onFailure(@NonNull Call<LogInResponse> call, @NonNull Throwable t) {
                    hideProgressDialog();
                    getMethodFailure(t);
                }
            });

        } else {
            showSnackBar(getActivity(), getString(R.string.please_check_your_network));
        }
    }

    private void setLoginUserData(LogInResponse.Data data, String loginId) {
        MySharedPreferences mySharedPreferences = MySharedPreferences.getMySharedPreferences();
        mySharedPreferences.setLogin(true);
        mySharedPreferences.setCityId(data.getCityId());
        mySharedPreferences.setStateId(data.getStateId());
        mySharedPreferences.setAddress(data.getDr_clinic_address());
        mySharedPreferences.setClinicName(data.getClinicName());
        mySharedPreferences.setExpertiseType(data.getExpertise_type());
        mySharedPreferences.setDoctorID(data.getId());
        mySharedPreferences.setDoctorName(data.getName());
        mySharedPreferences.setHospitalId(data.getHospital_id());
        mySharedPreferences.setEmail(data.getEmail());
        mySharedPreferences.setMobile_No(data.getMobileNo());
        mySharedPreferences.setMyCareID(data.getMycareid());
        mySharedPreferences.setExpertise(data.getExpertise());
        mySharedPreferences.setAccessToken(data.getAccessToken());
        mySharedPreferences.setUserProfilePic(data.getImage());
        mySharedPreferences.setQrCodeImage(data.getQrcodeimage());
        mySharedPreferences.setAccositedType(data.getAccositedType());
        mySharedPreferences.setSpecialist(data.getExpertise_name());
        if (data.getFlag().equalsIgnoreCase("Y")) {
            MySharedPreferences.getMySharedPreferences().setAccositedType("Hospital");
        } else {
            mySharedPreferences.setAccositedType(data.getAccositedType());
        }


        if (!mySharedPreferences.getUserLoginId().equals(loginId) || !mySharedPreferences.getPassword().equals(password)) {

            mySharedPreferences.setUserLoginId(loginId);
            mySharedPreferences.setPassword(password);
        }
    }

    /*
     *Update Profile api
     * */
    private void updateProfileApi() {
        if (AppUtils.isConnectedToInternet(getActivity())) {
            showProgressDialog(VerifyActivity.this);
            Gson gson = new GsonBuilder().create();
            JsonArray myCustomArray = gson.toJsonTree(hospitalSelectedList).getAsJsonArray();

            JSONObject params = new JSONObject();
            try {
                params.put("user_id", String.valueOf(MySharedPreferences.getMySharedPreferences().getDoctorID()));
                params.put("name", name);
                params.put("phone", phone_no);
                params.put("email", email);
                params.put("my_care_id", MySharedPreferences.getMySharedPreferences().getMyCareID());
                params.put("city", city);
                params.put("country", country);
                params.put("state", state);
                params.put("consultant_fee", consultant_fee);
                params.put("experiance", experince);
                params.put("language", "English");
                params.put("address", address);
                params.put("video_fee", "");
                params.put("report_fee", "");
                params.put("role", "Doctor");
                params.put("clinic_name", clinicName);
                params.put("expertise", MySharedPreferences.getMySharedPreferences().getExpertise());
                params.put("user_device_id", MySharedPreferences.getMySharedPreferences().getDeviceId());
                params.put("access_token", MySharedPreferences.getMySharedPreferences().getAccessToken());
                params.put("morning_start_time", mor_startTime);
                params.put("morning_end_time", mor_endTime);
                params.put("evening_start_time", eve_startTime);
                params.put("evening_end_time", eve_endTime);
                params.put("accosited_type", MySharedPreferences.getMySharedPreferences().getAccositedType());
                params.put("hospital_id", String.valueOf(myCustomArray));
                params.put("expertise_type", degree);
                params.put("country_code", counrty_code);
                params.put("country_code_name", country_name);
                params.put("bank_name", bank_name);
                params.put("branch_name", branch_name);
                params.put("ac_number", ac_number);
                params.put("ifs_code", ifs_code);
                params.put("note", note);
                if (profile_pic.length()>0) {
                    Bitmap bm = BitmapFactory.decodeFile(profile_pic);
                    ByteArrayOutputStream baos = new ByteArrayOutputStream();
                    bm.compress(Bitmap.CompressFormat.JPEG, 100, baos); // bm is the bitmap object
                    byte[] b = baos.toByteArray();
                    encodedImage = Base64.encodeToString(b, Base64.DEFAULT);
                    params.put("profile_photo",""+ encodedImage);
                }

            } catch (JSONException e) {
                e.printStackTrace();
            }
            Log.e("Update Profile --->", params.toString());

            /*MultipartBody.Part partbody1 = null;
            if (profile_pic.length() > 0) {
                File file = new File(profile_pic);
                RequestBody reqFile1 = RequestBody.create(MediaType.parse("image/*"), file);
                partbody1 = MultipartBody.Part.createFormData("profile_photo", file.getName(), reqFile1);
            }*/

            JsonParser jsonParser = new JsonParser();
            JsonObject object = (JsonObject) jsonParser.parse(params.toString());

            Call<UpdateProfileResponse> call;
            call = RetrofitRestClient_Encryption.getInstance().getUpDateProfile(object);
            if (call == null) return;

            call.enqueue(new Callback<UpdateProfileResponse>() {
                @Override
                public void onResponse(@NonNull Call<UpdateProfileResponse> call, @NonNull Response<UpdateProfileResponse> response) {
                    hideProgressDialog();
                    UpdateProfileResponse updateProfileResponse;
                    if (response.isSuccessful()) {
                        updateProfileResponse = response.body();
                        if (Objects.requireNonNull(updateProfileResponse).getCode() == 200) {
                            Toast.makeText(VerifyActivity.this, updateProfileResponse.getMessage(), Toast.LENGTH_SHORT).show();
                            setUpdateUserData(updateProfileResponse.getData());
                            DashBoardActivity.initView(DashBoardActivity.profileImage);
                            startActivity(new Intent(VerifyActivity.this, ProfileActivity.class));
                            AppUtils.finishFromLeftToRight(VerifyActivity.this);
                            finish();

                        } else if (Objects.requireNonNull(updateProfileResponse).getCode() == 999) {
                            Toast.makeText(getActivity(), getResources().getString(R.string.unauthorize_attempt), Toast.LENGTH_LONG).show();
                            logout();
                        } else {
                            showSnackBar(getActivity(), updateProfileResponse.getMessage());
                        }

                    } else {
                        showSnackBar(getActivity(), response.message());
                    }
                }

                @Override
                public void onFailure(@NonNull Call<UpdateProfileResponse> call, @NonNull Throwable t) {
                    hideProgressDialog();
                    getMethodFailure(t);
                }
            });

        } else {
            showSnackBar(getActivity(), getString(R.string.please_check_your_network));
        }

    }

    private void setUpdateUserData(UpdateProfileResponse.Data data) {
        MySharedPreferences mySharedPreferences = MySharedPreferences.getMySharedPreferences();
        mySharedPreferences.setDoctorID(data.getId());
        mySharedPreferences.setDoctorName(data.getName());
        mySharedPreferences.setEmail(data.getEmail());
        mySharedPreferences.setMobile_No(data.getPhone());
        mySharedPreferences.setCity(data.getCity());
        mySharedPreferences.setState(data.getState());
        mySharedPreferences.setCountry(data.getCountry());
        mySharedPreferences.setAddress(data.getAddress());
        mySharedPreferences.setUserProfilePic(data.getImage());
        mySharedPreferences.setMyCareID(data.getMyCareId());

    }

    //send otp with phone
    private void sendOTPLoginPhone() {
        if (AppUtils.isConnectedToInternet(getActivity())) {
            showProgressDialog(VerifyActivity.this);
            JSONObject params=new JSONObject();
            try {
                params.put("role", "Doctor");
                params.put("mobile_no", counrty_code + phone_no);
                params.put("password", password);
                params.put("accosited_type", role);
            } catch (JSONException e) {
                e.printStackTrace();
            }
            JsonParser jsonParser = new JsonParser();
            JsonObject object = (JsonObject) jsonParser.parse(params.toString());

            Call<GeneralResponse> call;
            call = RetrofitRestClient_Encryption.getInstance().getForgotOtpSendApi(object);

            if (call == null) return;

            call.enqueue(new Callback<GeneralResponse>() {
                @Override
                public void onResponse(@NonNull Call<GeneralResponse> call, @NonNull Response<GeneralResponse> response) {
                    hideProgressDialog();
                    GeneralResponse generalResponse;
                    if (response.isSuccessful()) {
                        generalResponse = response.body();
                        if (Objects.requireNonNull(generalResponse).getCode() == 200) {
                            Toast.makeText(VerifyActivity.this, generalResponse.getMessage(), Toast.LENGTH_SHORT).show();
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
                public void onFailure(@NonNull Call<GeneralResponse> call, @NonNull Throwable t) {
                    hideProgressDialog();
                    getMethodFailure(t);
                }
            });

        } else {
            showSnackBar(getActivity(), getString(R.string.please_check_your_network));
        }
    }

    //forgot with otp
    private void forgotSendOTP() {
        if (AppUtils.isConnectedToInternet(getActivity())) {
            showProgressDialog(VerifyActivity.this);
            JSONObject params=new JSONObject();
            try {
                params.put("role", "Doctor");
                params.put("mobile_no", counrty_code + phone_no);

            } catch (JSONException e) {
                e.printStackTrace();
            }
            JsonParser jsonParser = new JsonParser();
            JsonObject object = (JsonObject) jsonParser.parse(params.toString());

            Call<GeneralResponse> call;
            call = RetrofitRestClient_Encryption.getInstance().getForgotOtpSendApi(object);
            if (call == null) return;
            call.enqueue(new Callback<GeneralResponse>() {
                @Override
                public void onResponse(@NonNull Call<GeneralResponse> call, @NonNull Response<GeneralResponse> response) {
                    hideProgressDialog();
                    GeneralResponse generalResponse;
                    if (response.isSuccessful()) {
                        generalResponse = response.body();
                        if (Objects.requireNonNull(generalResponse).getCode() == 200) {
                            Toast.makeText(VerifyActivity.this, generalResponse.getMessage(), Toast.LENGTH_SHORT).show();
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
                public void onFailure(@NonNull Call<GeneralResponse> call, @NonNull Throwable t) {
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

    //verify otp
    private void VerifyOtpApi(String phoneNum) {

        if (AppUtils.isConnectedToInternet(getActivity())) {
            showProgressDialog(this);
            JSONObject params = new JSONObject();
            try {
                params.put("mobile_no", phoneNum);
                params.put("otp",AppUtils.getText(firstPinView));
                params.put("role", "Doctor");
            } catch (JSONException e) {
                e.printStackTrace();
            }
            Log.e("Verify OTP --->", params.toString());

            JsonParser jsonParser = new JsonParser();
            JsonObject object = (JsonObject) jsonParser.parse(params.toString());

            Call<GeneralResponse> call;
            call = RetrofitRestClient_Encryption.getInstance().getVerifyOtpApi(object);
            if (call == null) return;
            call.enqueue(new Callback<GeneralResponse>() {
                @Override
                public void onResponse(@NonNull Call<GeneralResponse> call, @NonNull Response<GeneralResponse> response) {
                    hideProgressDialog();
                    GeneralResponse generalResponse;
                    if (response.isSuccessful()) {
                        generalResponse = response.body();
                        if (Objects.requireNonNull(generalResponse).getCode() == 200) {
                            Toast.makeText(VerifyActivity.this, generalResponse.getMessage(), Toast.LENGTH_SHORT).show();

                            if (getInt.equalsIgnoreCase("SIGNUP")) {
                                signUpApiCall();
                            } else if (getInt.equalsIgnoreCase("FORGOTPASS")) {
                                Intent i = new Intent(getActivity(), NewPasswordActivity.class);
                                i.putExtra("PHONE_NUM", phoneNum);
                                startActivity(i);
                                finish();
                                AppUtils.startFromRightToLeft(getActivity());
                            } else if (getInt.equalsIgnoreCase("NUMBER_LOGIN")) {
                                loginApiMobile(phoneNum);
                            } else if (getInt.equalsIgnoreCase("LOGIN_EMAIL")) {
                                loginApi(email);
                            } else if (getInt.equalsIgnoreCase("LOGIN_MYCAREID")) {
                                loginApi(myCareId);
                            } else if (getInt.equalsIgnoreCase("EDITPROFILR")) {
                                updateProfileApi();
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
                public void onFailure(@NonNull Call<GeneralResponse> call, @NonNull Throwable t) {
                    hideProgressDialog();
                    getMethodFailure(t);
                }
            });

        } else {
            showSnackBar(getActivity(), getString(R.string.please_check_your_network));
        }
    }

    private void loginApiMobile(String phone_no) {
        if (AppUtils.isConnectedToInternet(this)) {
            showProgressDialog(VerifyActivity.this);
            JSONObject params = new JSONObject();
            try {
                params.put("email", phone_no);
                params.put("password", password);
                params.put("fcmtoken", MySharedPreferences.getMySharedPreferences().getFcmToken());
                params.put("user_device_id", MySharedPreferences.getMySharedPreferences().getDeviceId());
                params.put("role", "Doctor");
                params.put("accosited_type", role);
                params.put("country_code", counrty_code);
                params.put("country_code_name", country_name);
            } catch (JSONException e) {
                e.printStackTrace();
            }
            Log.e("Login --->", params.toString());

            JsonParser jsonParser = new JsonParser();
            JsonObject object = (JsonObject) jsonParser.parse(params.toString());

            Call<LogInResponse> call;
            call = RetrofitRestClient_Encryption.getInstance().getLogInApi(object);
            if (call == null) return;

            call.enqueue(new Callback<LogInResponse>() {
                @Override
                public void onResponse(@NonNull Call<LogInResponse> call, @NonNull Response<LogInResponse> response) {
                    hideProgressDialog();
                    LogInResponse logInResponse;
                    if (response.isSuccessful()) {
                        logInResponse = response.body();
                        if (Objects.requireNonNull(logInResponse).getCode() == 200) {
                            Toast.makeText(VerifyActivity.this, logInResponse.getMessage(), Toast.LENGTH_SHORT).show();
                            UserDetail userDetail = new UserDetail(String.valueOf(logInResponse.getData().getId()), logInResponse.getData().getName(), logInResponse.getData().getEmail(), logInResponse.getData().getMobileNo(), logInResponse.getData().getImage(), FirebaseInstanceId.getInstance().getToken(), "online", "android");
                            reference.child(FireBaseConstant.USERTABLE).child("DR" + String.valueOf(logInResponse.getData().getId())).setValue(userDetail);
                            setLoginUserData(logInResponse.getData(), phone_no);
                            if (role.equalsIgnoreCase("Hospital")) {
                                startActivity(new Intent(VerifyActivity.this, SelectHospitalActivity.class).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK));
                                finish();
                            } else {
                                timerCheckApi();

                            }
                            AppUtils.startFromRightToLeft(VerifyActivity.this);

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
                public void onFailure(@NonNull Call<LogInResponse> call, @NonNull Throwable t) {
                    hideProgressDialog();
                    getMethodFailure(t);
                }
            });

        } else {
            showSnackBar(getActivity(), getString(R.string.please_check_your_network));
        }
    }

    //signupAPI call
    private void signUpApiCall() {
        if (AppUtils.isConnectedToInternet(getActivity())) {
            showProgressDialog(VerifyActivity.this);
            Gson gson = new GsonBuilder().create();
            JsonArray myCustomArray = gson.toJsonTree(hospitalSelectedList).getAsJsonArray();
            JSONObject params=new JSONObject();
            try {
                params.put("role", "Doctor");
                params.put("email", email);
                params.put("name", name);
                params.put("report_fee", reportfee);
                params.put("city", city);
                params.put("phone", phone_no);
                params.put("dr_clinic_address", address);
                params.put("password", password);
                params.put("confirm_password", confirmPass);
                params.put("user_device_id", MySharedPreferences.getMySharedPreferences().getDeviceId());
                params.put("access_token", MySharedPreferences.getMySharedPreferences().getAccessToken());
                params.put("state", state);
                params.put("country", country);
                params.put("language", "English");
                params.put("dr_clinic_name", clinicName);
                params.put("dr_expertise", expertise);
                params.put("expertise_type", degree);
                params.put("consultant_fee", consultant_fee);
                params.put("accosited_type", role);
                params.put("hospital_id", String.valueOf(myCustomArray));
                params.put("country_code", counrty_code);
                params.put("country_code_name", country_name);
                params.put("fcm_token", MySharedPreferences.getMySharedPreferences().getFcmToken());
            } catch (JSONException e) {
                e.printStackTrace();
            }
            Log.e("Signup Data",params.toString());
            JsonParser jsonParser = new JsonParser();
            JsonObject object = (JsonObject) jsonParser.parse(params.toString());

            Call<RegisterResponse> call;
            call = RetrofitRestClient_Encryption.getInstance().getSignUpApi(object);
            if (call == null) return;
            call.enqueue(new Callback<RegisterResponse>() {
                @Override
                public void onResponse(@NonNull Call<RegisterResponse> call, @NonNull Response<RegisterResponse> response) {
                    hideProgressDialog();
                    RegisterResponse registerResponse;
                    if (response.isSuccessful()) {
                        registerResponse = response.body();
                        if (Objects.requireNonNull(registerResponse).getCode() == 200) {
                            Toast.makeText(VerifyActivity.this, registerResponse.getMessage(), Toast.LENGTH_SHORT).show();
                            UserDetail userDetail = new UserDetail(String.valueOf(registerResponse.getData().getDoctorId()), registerResponse.getData().getName(), registerResponse.getData().getEmailId(), registerResponse.getData().getMobileNo(), registerResponse.getData().getImage(), FirebaseInstanceId.getInstance().getToken(), "online", "android");
                            reference.child(FireBaseConstant.USERTABLE).child("DR" + String.valueOf(registerResponse.getData().getDoctorId())).setValue(userDetail);
                            cardwallet.txtTitle.setText("Welcome");
                            cardwallet.txtTerms.setText(getString(R.string.account_active));
                            cardwallet.btnOk.setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View v) {
                                    startActivity(new Intent(VerifyActivity.this, LoginActivity.class).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK));
                                    finish();
                                    cardwallet.dismiss();
                                }
                            });
                            cardwallet.show();
                            setUserData(registerResponse.getData());
                        } else if (Objects.requireNonNull(registerResponse).getCode() == 999) {
                            Toast.makeText(getActivity(), getResources().getString(R.string.unauthorize_attempt), Toast.LENGTH_LONG).show();
                            logout();
                        } else {
                            showSnackBar(getActivity(), registerResponse.getMessage());
                        }
                    } else {
                        showSnackBar(getActivity(), response.message());
                    }
                }

                @Override
                public void onFailure(@NonNull Call<RegisterResponse> call, @NonNull Throwable t) {
                    hideProgressDialog();
                    getMethodFailure(t);
                }
            });
        } else {
            showSnackBar(getActivity(), getString(R.string.please_check_your_network));
        }

    }

    //set user data
    private void setUserData(RegisterResponse.Data data) {
        MySharedPreferences mySharedPreferences = MySharedPreferences.getMySharedPreferences();
        //  mySharedPreferences.setLogin(true);
        mySharedPreferences.setDoctorID(data.getDoctorId());
        mySharedPreferences.setCityId(data.getCityId());
        mySharedPreferences.setStateId(data.getStateId());
        mySharedPreferences.setDoctorName(data.getName());
        mySharedPreferences.setEmail(data.getEmailId());
        mySharedPreferences.setMobile_No(data.getMobileNo());
        mySharedPreferences.setClinicName(data.getClinicName());
        mySharedPreferences.setAddress(data.getDr_clinic_address());
        mySharedPreferences.setExpertiseType(data.getExpertise_type());
        mySharedPreferences.setMyCareID(String.valueOf(data.getMyCareId()));
        mySharedPreferences.setExpertise(data.getExpertise());
        mySharedPreferences.setAccessToken(data.getAccessToken());
        mySharedPreferences.setUserProfilePic(data.getImage());
        mySharedPreferences.setAccositedType(data.getAccositedType());
        mySharedPreferences.setSpecialist(data.getExpertise_name());
    }


    private void timerCheckApi() {
        if (AppUtils.isConnectedToInternet(getActivity())) {
            JSONObject params=new JSONObject();
            try {
                params.put("user_id", String.valueOf(MySharedPreferences.getMySharedPreferences().getDoctorID()));
                params.put("user_device_id", MySharedPreferences.getMySharedPreferences().getDeviceId());
                params.put("access_token", MySharedPreferences.getMySharedPreferences().getAccessToken());
            } catch (JSONException e) {
                e.printStackTrace();
            }
            Log.e("TimeCheck--->",params.toString());
            JsonParser jsonParser = new JsonParser();
            JsonObject object = (JsonObject) jsonParser.parse(params.toString());

            Call<WeeklyModel> call;
            call = RetrofitRestClient_Encryption.getInstance().timerCheck(object);
            if (call == null) return;
            call.enqueue(new Callback<WeeklyModel>() {
                @Override
                public void onResponse(@NonNull Call<WeeklyModel> call, @NonNull Response<WeeklyModel> response) {
                    WeeklyModel weeklyModel;
                    if (response.isSuccessful()) {
                        weeklyModel = response.body();
                        if (weeklyModel.getCode() == 200) {
                            if (weeklyModel.getFlag().equals("N")) {
                                Intent i = new Intent(VerifyActivity.this, WeekScheduleFirstActivity.class);
                                i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                                startActivity(i);
                            } else {
                                startActivity(new Intent(VerifyActivity.this, DashBoardActivity.class).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK));
                                finish();
                            }
                        } else if (weeklyModel.getCode() == 999) {
                            Toast.makeText(getActivity(), getResources().getString(R.string.unauthorize_attempt), Toast.LENGTH_LONG).show();
                            logout();
                        }
                    } else {
                        showSnackBar(getActivity(), response.message());
                    }
                }

                @Override
                public void onFailure(@NonNull Call<WeeklyModel> call, @NonNull Throwable t) {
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
