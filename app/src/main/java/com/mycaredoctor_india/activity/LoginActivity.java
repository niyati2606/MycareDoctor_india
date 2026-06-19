package com.mycaredoctor_india.activity;

import android.accounts.AuthenticatorException;
import android.accounts.NetworkErrorException;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.core.content.ContextCompat;
import androidx.appcompat.widget.AppCompatRadioButton;
import androidx.appcompat.widget.AppCompatTextView;

import android.text.InputFilter;
import android.text.InputType;
import android.text.TextUtils;
import android.text.method.DigitsKeyListener;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.common.ConnectionResult;
import com.google.android.gms.common.api.GoogleApiClient;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.iid.FirebaseInstanceId;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.hbb20.CountryCodePicker;
import com.mycaredoctor_india.R;
import com.mycaredoctor_india.dialog.Cardwallet;
import com.mycaredoctor_india.model.EmailVerifyResponse;
import com.mycaredoctor_india.model.GeneralResponse;
import com.mycaredoctor_india.retrofit.RetrofitRestClient;
import com.mycaredoctor_india.retrofit.RetrofitRestClient_Encryption;
import com.mycaredoctor_india.util.AppUtils;
import com.mycaredoctor_india.util.MySharedPreferences;

import org.json.JSONException;
import org.json.JSONObject;

import java.net.SocketTimeoutException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Objects;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import static com.mycaredoctor_india.util.AppUtils.isNumeric;

//import com.facebook.login.widget.LoginButton;

public class LoginActivity extends BaseActivity implements GoogleApiClient.OnConnectionFailedListener {
    private static final String TAG = "LoginActivity";
    @BindView(R.id.txt_register)
    TextView txt_register;
    @BindView(R.id.txt_forgot)
    TextView txt_forgot;
    @BindView(R.id.ivCheck)
    ImageView ivCheck;
    boolean clicked = false;
    @BindView(R.id.btn_login)
    Button btn_login;
    @BindView(R.id.et_email_phone)
    EditText et_email_phone;
    @BindView(R.id.til_email)
    TextInputLayout til_email;
    @BindView(R.id.et_password)
    EditText et_password;
    @BindView(R.id.btn_hospital)
    AppCompatTextView btnHospital;
    @BindView(R.id.btn_individual)
    AppCompatTextView btnIndividual;
    @BindView(R.id.txt_language)
    TextView txtLanguage;
    public static String isSelect = "Individual";
    @BindView(R.id.rb_mycareID)
    AppCompatRadioButton rbMycareID;
    @BindView(R.id.rb_email)
    AppCompatRadioButton rbEmail;
    @BindView(R.id.rb_mobile)
    AppCompatRadioButton rbMobile;
    @BindView(R.id.countrypicker)
    CountryCodePicker countrypicker;
    @BindView(R.id.img_email)
    ImageView imgEmail;
    LinearLayout ll_mobile;
    String selected_country_code = "+91", selected_country_name = "IN";
    Date date2, date1, date3;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        ButterKnife.bind(this);
        initview();

        //country picket
        countrypicker.setOnCountryChangeListener(new CountryCodePicker.OnCountryChangeListener() {
            @Override
            public void onCountrySelected() {
                selected_country_code = countrypicker.getSelectedCountryCodeWithPlus();
                selected_country_name = countrypicker.getSelectedCountryName();
            }
        });
    }

    private void initview() {
        MySharedPreferences.getMySharedPreferences().setFcmToken(FirebaseInstanceId.getInstance().getToken());
        if (MySharedPreferences.getMySharedPreferences().isRemember()) {
            if (MySharedPreferences.getMySharedPreferences().getUserLoginId() != null && MySharedPreferences.getMySharedPreferences().getPassword() != null) {
                et_email_phone.setText(MySharedPreferences.getMySharedPreferences().getUserLoginId());
                et_password.setText(MySharedPreferences.getMySharedPreferences().getPassword());
                ivCheck.setImageResource(R.drawable.right);
                if (MySharedPreferences.getMySharedPreferences().gettype().equalsIgnoreCase("mobile")) {
                    countrypicker.setVisibility(View.VISIBLE);
                    til_email.setHint(getString(R.string.mobilenumber));
                    et_email_phone.setFilters(new InputFilter[] { new InputFilter.LengthFilter(10) });
                    et_email_phone.setInputType(InputType.TYPE_CLASS_PHONE);
                    rbMobile.setChecked(true);
                    et_email_phone.setKeyListener(DigitsKeyListener.getInstance("0123456789"));
                    imgEmail.setImageResource(R.drawable.ic_phone);
                } else {
                    imgEmail.setVisibility(View.VISIBLE);
                    countrypicker.setVisibility(View.GONE);
                    til_email.setHint(getString(R.string.emailId));
                    et_email_phone.setFilters(new InputFilter[] { new InputFilter.LengthFilter(80) });
                    rbEmail.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
                    rbEmail.setChecked(true);
                    imgEmail.setImageResource(R.drawable.email);

                }
            }
        } else {
            ivCheck.setImageResource(R.drawable.reminder);
            imgEmail.setImageResource(R.drawable.ic_phone);
            countrypicker.setVisibility(View.VISIBLE);
            til_email.setHint(getString(R.string.mobilenumber));
            et_email_phone.setInputType(InputType.TYPE_CLASS_NUMBER);
            rbMobile.setChecked(true);
            et_email_phone.setFilters(new InputFilter[] { new InputFilter.LengthFilter(10) });
            et_email_phone.setKeyListener(DigitsKeyListener.getInstance("0123456789"));

        }


    }
    public void printDifference(Date startDate, Date endDate) {
        //milliseconds
        long different = endDate.getTime() - startDate.getTime();

        System.out.println("startDate : " + startDate);
        System.out.println("endDate : "+ endDate);
        System.out.println("different : " + different);

        long secondsInMilli = 1000;
        long minutesInMilli = secondsInMilli * 60;
        long hoursInMilli = minutesInMilli * 60;
        long daysInMilli = hoursInMilli * 24;

        long elapsedDays = different / daysInMilli;
        different = different % daysInMilli;

        long elapsedHours = different / hoursInMilli;
        different = different % hoursInMilli;

        long elapsedMinutes = different / minutesInMilli;
        different = different % minutesInMilli;

        long elapsedSeconds = different / secondsInMilli;

        System.out.printf(
                "%d days, %d hours, %d minutes, %d seconds%n",
                elapsedDays, elapsedHours, elapsedMinutes, elapsedSeconds);
    }

    //validation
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

    //click
    @RequiresApi(api = Build.VERSION_CODES.M)
    @OnClick({R.id.txt_register, R.id.txt_forgot, R.id.ivCheck, R.id.btn_login, R.id.txt_language,
            R.id.btn_hospital, R.id.btn_individual, R.id.rb_mycareID, R.id.rb_mobile, R.id.rb_email,})
    public void onViewClicked(View view) {
        switch (view.getId()) {
            case R.id.btn_hospital:
                isSelect = "Hospital";
                btnHospital.setBackground(ContextCompat.getDrawable(getActivity(), R.drawable.btn_left_side_rounded_corner_blue));
                btnIndividual.setBackground(ContextCompat.getDrawable(getActivity(), R.drawable.btn_right_side_rounded_corner_transparent));
                btnHospital.setTextColor(getColor(R.color.white));
                btnIndividual.setTextColor(getColor(R.color.colorPrimary));
                break;
            case R.id.btn_individual:
                isSelect = "Individual";
                btnHospital.setBackground(ContextCompat.getDrawable(getActivity(), R.drawable.btn_left_side_rounded_corner_transparent));
                btnIndividual.setBackground(ContextCompat.getDrawable(getActivity(), R.drawable.btn_right_side_rounded_corner_blue));
                btnHospital.setTextColor(getColor(R.color.colorPrimary));
                btnIndividual.setTextColor(getColor(R.color.white));
                break;

            case R.id.txt_register:
                startActivity(new Intent(this, RegisterActivity.class));
                AppUtils.startFromRightToLeft(LoginActivity.this);

                break;
            case R.id.txt_forgot:
                startActivity(new Intent(this, ForgotActivity.class));
                AppUtils.startFromRightToLeft(LoginActivity.this);

                break;

            case R.id.ivCheck:
                if (clicked) {
                    clicked = false;
                    ivCheck.setImageResource(R.drawable.right);
                    if (rbEmail.isChecked())
                        MySharedPreferences.getMySharedPreferences().settype("email");
                    else
                        MySharedPreferences.getMySharedPreferences().settype("mobile");
                    MySharedPreferences mySharedPreferences = MySharedPreferences.getMySharedPreferences();

                    mySharedPreferences.setPassword(AppUtils.getText(et_password));
                    mySharedPreferences.setUserLoginId(AppUtils.getText(et_email_phone));
                    mySharedPreferences.setRemember(true);
                } else {
                    clicked = true;
                    ivCheck.setImageResource(R.drawable.reminder);
                    MySharedPreferences mySharedPreferences = MySharedPreferences.getMySharedPreferences();
                    mySharedPreferences.setRemember(false);
                }
                break;

            case R.id.btn_login:
                if (loginValidation()) {
                    SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
                    String currentDateandTime = sdf.format(new Date());

                    AppUtils.DateDifference(MySharedPreferences.getMySharedPreferences().getcurrentDatetime(), currentDateandTime);
                    if (MySharedPreferences.getMySharedPreferences().getcurrentDatetime().length() > 0) {
                        if (AppUtils.Diff_seconds > 30 || AppUtils.Diff_Hours>0 || AppUtils.Diff_Days>0) {
                            MySharedPreferences.getMySharedPreferences().setcurrentDatetime("");
                            if (rbMobile.isChecked()) {
                                if (et_email_phone.length() == 10) {
                                    sendOTPforPhoneNum();
                                } /*else if (et_email_phone.length() == 6) {
                                    sendOTPForMyCareId();
                                }*/ else {
                                    showSnackBar(getActivity(), getString(R.string.please_enter_mobile_max));
                                }

                            }
                         else   {
                                if (AppUtils.isEmailValid(AppUtils.getText(et_email_phone))) {
                                    sendOTPForEmail();
                                }
                                else{
                                    showSnackBar(getActivity(), getString(R.string.please_enter_valid_email));
                                }
                            }
                        } else {
                            showSnackBar(this, getResources().getString(R.string.send_otp_validation));
                        }
                    } else {
                        if (rbMobile.isChecked()) {
                            if (et_email_phone.length() == 10) {
                                sendOTPforPhoneNum();
                            } /*else if (et_email_phone.length() == 6) {
                                sendOTPForMyCareId();
                            }*/ else {
                                showSnackBar(getActivity(), getString(R.string.please_enter_mobile_max));
                            }
                        }
                        else {
                         if (AppUtils.isEmailValid(AppUtils.getText(et_email_phone))) {
                                sendOTPForEmail();
                            } else {
                                showSnackBar(getActivity(), getString(R.string.please_enter_valid_email));
                            }
                        }
                    }
                }

                break;
            case R.id.txt_language:
                startActivity(new Intent(this, ChangeLanguageActivity.class)
                        .putExtra("LANGUAGE", "LOGIN"));
                AppUtils.startFromRightToLeft(LoginActivity.this);
                break;
            case R.id.rb_mycareID:
                rbMycareID.setChecked(true);
                rbEmail.setChecked(false);
                rbMobile.setChecked(false);
                imgEmail.setVisibility(View.VISIBLE);
                countrypicker.setVisibility(View.GONE);
                til_email.setHint(getString(R.string.please_my_Care_id));
                et_email_phone.setInputType(InputType.TYPE_CLASS_NUMBER);
                et_email_phone.setText("");
                et_password.setText("");
                break;
            case R.id.rb_email:
                rbMycareID.setChecked(false);
                rbEmail.setChecked(true);
                rbMobile.setChecked(false);
                imgEmail.setImageResource(R.drawable.email);
                imgEmail.setVisibility(View.VISIBLE);
                countrypicker.setVisibility(View.GONE);
                til_email.setHint(getString(R.string.emailId));
                et_email_phone.setInputType(InputType.TYPE_CLASS_TEXT| InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
                et_email_phone.setText("");
                et_password.setText("");
                et_email_phone.setFilters(new InputFilter[] { new InputFilter.LengthFilter(80) });
                MySharedPreferences.getMySharedPreferences().settype("email");

                break;
            case R.id.rb_mobile:
                rbMycareID.setChecked(false);
                et_email_phone.setText("");
                et_password.setText("");
                rbEmail.setChecked(false);
                rbMobile.setChecked(true);
                imgEmail.setImageResource(R.drawable.ic_phone);
                countrypicker.setVisibility(View.VISIBLE);
                til_email.setHint(getString(R.string.mobilenumber));
                et_email_phone.setInputType(InputType.TYPE_CLASS_NUMBER);
                et_email_phone.setFilters(new InputFilter[] { new InputFilter.LengthFilter(10) });
                MySharedPreferences.getMySharedPreferences().settype("mobile");
                et_email_phone.setKeyListener(DigitsKeyListener.getInstance("0123456789"));
                break;

        }
    }


    //send otp email
    private void sendOTPForEmail() {
        if (AppUtils.isConnectedToInternet(getActivity())) {
            showProgressDialog(LoginActivity.this);
            JSONObject params=new JSONObject();
            try {
                params.put("email", AppUtils.getText(et_email_phone));
                params.put("role", "Doctor");
                params.put("password", AppUtils.getText(et_password));
                params.put("accosited_type", isSelect);
            } catch (JSONException e) {
                e.printStackTrace();
            }
            Log.e("LoginWithEmail--->",params.toString());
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
                            Toast.makeText(LoginActivity.this, verifyResponse.getMessage(), Toast.LENGTH_SHORT).show();
                            Intent intent = new Intent(LoginActivity.this, VerifyActivity.class);
                            intent.putExtra("INTENT", "LOGIN_EMAIL");
                            intent.putExtra("PHONENUM", verifyResponse.getNumber());
                            intent.putExtra("EMAIL", AppUtils.getText(et_email_phone));
                            intent.putExtra("PASSWORD", AppUtils.getText(et_password));
                            intent.putExtra("ROLE", isSelect);
                            startActivity(intent);
                            AppUtils.startFromRightToLeft(LoginActivity.this);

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

    //send otp
    private void sendOTPForMyCareId() {
        if (AppUtils.isConnectedToInternet(getActivity())) {
            showProgressDialog(LoginActivity.this);
            HashMap<String, String> params = new HashMap<>();
            params.put("mycareid", AppUtils.getText(et_email_phone));
            params.put("password", AppUtils.getText(et_password));
            params.put("accosited_type", isSelect);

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
                            Toast.makeText(LoginActivity.this, verifyResponse.getMessage(), Toast.LENGTH_SHORT).show();
                            Intent intent = new Intent(LoginActivity.this, VerifyActivity.class);

                            intent.putExtra("INTENT", "LOGIN_MYCAREID");
                            intent.putExtra("PHONENUM", verifyResponse.getNumber());
                            intent.putExtra("MYCAREID", AppUtils.getText(et_email_phone));
                            intent.putExtra("PASSWORD", AppUtils.getText(et_password));
                            intent.putExtra("ROLE", isSelect);
                            startActivity(intent);
                            AppUtils.startFromRightToLeft(LoginActivity.this);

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

    //send otp with phone number
    private void sendOTPforPhoneNum() {
        if (AppUtils.isConnectedToInternet(this)) {
            showProgressDialog(this);
            JSONObject params=new JSONObject();
            try {
                params.put("role", "Doctor");
                params.put("mobile_no", selected_country_code + AppUtils.getText(et_email_phone));
                params.put("password", AppUtils.getText(et_password));
                params.put("accosited_type", isSelect);
            } catch (JSONException e) {
                e.printStackTrace();
            }
            Log.e("LoginWithMobile",params.toString());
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
                            Toast.makeText(LoginActivity.this, generalResponse.getMessage(), Toast.LENGTH_SHORT).show();
                            Intent intent = new Intent(LoginActivity.this, VerifyActivity.class);
                            intent.putExtra("INTENT", "NUMBER_LOGIN");
                            intent.putExtra("PHONENUM", AppUtils.getText(et_email_phone));
                            intent.putExtra("PASSWORD", AppUtils.getText(et_password));
                            intent.putExtra("ROLE", isSelect);
                            intent.putExtra("COUNTRY_NAME", selected_country_name);
                            intent.putExtra("COUNTRY_CODE", selected_country_code);
                            startActivity(intent);
                            AppUtils.startFromRightToLeft(LoginActivity.this);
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

    @Override
    protected void onStart() {
        super.onStart();

    }


    /***check validation***/
    private boolean loginValidation() {
        if (rbEmail.isChecked())
            if (TextUtils.isEmpty(AppUtils.getText(et_email_phone))) {
                showSnackBar(getActivity(), getString(R.string.please_enter_email_id));
                return false;
            }
            else if (AppUtils.isNumeric(AppUtils.getText(et_email_phone))) {
                showSnackBar(getActivity(),getString(R.string.please_enter_valid_email));
            }
            else if (!AppUtils.isEmailValid(AppUtils.getText(et_email_phone))){
                showSnackBar(getActivity(),getString(R.string.please_enter_valid_email));
            }
            else if (TextUtils.isEmpty(AppUtils.getText(et_password))) {
                showSnackBar(getActivity(), getString(R.string.please_enter_password));
                return false;
            }
        if (rbMobile.isChecked())
            if (TextUtils.isEmpty(AppUtils.getText(et_email_phone))) {
                showSnackBar(getActivity(), getString(R.string.please_enter_mobile));
                return false;
            }
            else if (et_email_phone.length() != 10) {
                showSnackBar(getActivity(),getString(R.string.please_enter_valid_mobile));

            }else if (TextUtils.isEmpty(AppUtils.getText(et_password))) {
                showSnackBar(getActivity(), getString(R.string.please_enter_password));
                return false;
            } else {
                return true;
            }
        return true;
    }


    @Override
    public void onConnectionFailed(@NonNull ConnectionResult connectionResult) {

    }

    @Override
    public void onBackPressed() {
        Intent intent = new Intent(Intent.ACTION_MAIN);
        intent.addCategory(Intent.CATEGORY_HOME);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
    }
}
