package com.mycaredoctor_india.activity;

import android.accounts.AuthenticatorException;
import android.accounts.NetworkErrorException;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatEditText;
import androidx.appcompat.widget.AppCompatTextView;

import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.DatePicker;
import android.widget.Toast;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mycaredoctor_india.dialog.CommentDialog;
import com.mycaredoctor_india.model.GeneralResponse;
import com.mycaredoctor_india.R;
import com.mycaredoctor_india.dialog.ConfirmationDialog;
import com.mycaredoctor_india.dialog.TockenDialog;
import com.mycaredoctor_india.retrofit.RetrofitRestClient;
import com.mycaredoctor_india.retrofit.RetrofitRestClient_Encryption;
import com.mycaredoctor_india.util.AppUtils;
import com.mycaredoctor_india.util.MySharedPreferences;

import org.json.JSONException;
import org.json.JSONObject;

import java.net.SocketTimeoutException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;
import java.util.Objects;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class MakeAnAppoimentActivity extends BaseActivity {
    @BindView(R.id.txt_header_title)
    AppCompatTextView txtHeaderTitle;
    @BindView(R.id.txt_name)
    AppCompatEditText edtName;
    @BindView(R.id.txt_date_time)
    AppCompatEditText txtDateTime;
    @BindView(R.id.txt_description)
    AppCompatEditText txtDescription;
    @BindView(R.id.edt_appointment_fees)
    AppCompatEditText edtAppointmentFees;
    final Calendar myCalendar = Calendar.getInstance();
    DatePickerDialog.OnDateSetListener date;
    TimePickerDialog mTimePicker;
    String myFormat = "dd/MM/yyyy", strNamne = "", strDateTime = "", strComment = "", paymentid = "";
    String id;
    String am_pm = "";
    SimpleDateFormat sdf;
    TockenDialog dialog;
    int hour = myCalendar.get(Calendar.HOUR_OF_DAY);
    int minute = myCalendar.get(Calendar.MINUTE);
    ConfirmationDialog confirmationDialog;
    String conference_call, conference_user_id = "", doctorid = "", hospialid = "", conference_hoxpital_id = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_make_an__appoiment_);
        ButterKnife.bind(this);
        initView();
    }

    //initialize
    private void initView() {
        txtHeaderTitle.setText(R.string.make_an_appointment);
        dialog = new TockenDialog(this);
        confirmationDialog = new ConfirmationDialog(this);
        Intent intent = getIntent();
        strNamne = intent.getStringExtra("NAME");
        strDateTime = intent.getStringExtra("DATE_TIME");
        strComment = intent.getStringExtra("COMMENT");
        paymentid = intent.getStringExtra("Paymentid");
        conference_user_id = intent.getStringExtra("Conference_user_id");
        conference_hoxpital_id = intent.getStringExtra("CONFERENCE_HOSPITAL_ID");
        hospialid = intent.getStringExtra("HOSPITAL_ID");
        id = intent.getStringExtra("ID");
        conference_call = intent.getStringExtra("Conference_call");
        doctorid = "" + MySharedPreferences.getMySharedPreferences().getDoctorID();
        edtName.setText(strNamne);
        txtDateTime.setText(strDateTime);
        txtDescription.setText(strComment);
        date = new DatePickerDialog.OnDateSetListener() {
            @Override
            public void onDateSet(DatePicker view, int year, int month, int dayOfMonth) {
                myCalendar.set(Calendar.YEAR, year);
                myCalendar.set(Calendar.MONTH, month);
                myCalendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);

                //In which you need put here
                sdf = new SimpleDateFormat(myFormat, Locale.US);
                txtDateTime.setText(hour + ":" + minute + am_pm + " " + sdf.format(myCalendar.getTime()));

            }
        };

    }

    //click
    @OnClick({R.id.ivBackArrow, R.id.ivRight, R.id.btn_approve_appo, R.id.btn_cancel, R.id.txt_date_time})
    public void onViewClicked(View view) {
        switch (view.getId()) {
            case R.id.ivBackArrow:
                finish();
                AppUtils.finishFromLeftToRight(MakeAnAppoimentActivity.this);
                break;
            case R.id.ivRight:
                dialog.show();
                break;
            case R.id.btn_approve_appo:
                if (appointmentValidation()) {
                    confirm_cancel_API("Approved", "");
                }
                break;
            case R.id.btn_cancel:
                CommentDialog refundDailog = new CommentDialog(getActivity());
                refundDailog.btnOk.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (AppUtils.getText(refundDailog.et_comments).length() > 0) {
                            confirm_cancel_API("Reject", AppUtils.getText(refundDailog.et_comments));
                            refundDailog.dismiss();
                        }else
                            showSnackBar(getActivity(), getString(R.string.please_enter_comments));
                    }
                });
                refundDailog.btn_cancel.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        refundDailog.dismiss();
                    }
                });
                refundDailog.show();
                break;
            case R.id.txt_date_time:
                break;
        }
    }

    //appointment validation
    private boolean appointmentValidation() {
        if (TextUtils.isEmpty(AppUtils.getText(txtDateTime))) {
            showSnackBar(getActivity(), getString(R.string.please_enter_date_time));
            return false;
        }
        /*if (TextUtils.isEmpty(AppUtils.getText(txtDescription))) {
            showSnackBar(getActivity(), getString(R.string.please_enter_description));
            return false;
        }*/ else {
            return true;
        }
    }

    /*
     * for appointment confirm cancel List api
     * */
    private void confirm_cancel_API(String status, String comment) {
        if (AppUtils.isConnectedToInternet(getActivity())) {
            showProgressDialog(MakeAnAppoimentActivity.this);
            JSONObject params = new JSONObject();
            try {
                if (MySharedPreferences.getMySharedPreferences().getAccositedType().equalsIgnoreCase("Hospital")) {
                    if (conference_hoxpital_id.equalsIgnoreCase(""))
                        params.put("hospital_id", hospialid);
                    else
                        params.put("hospital_id", conference_hoxpital_id);
                }
                if (status.equalsIgnoreCase("Reject")) {
                    params.put("payment_id", paymentid);
                    params.put("comments", comment);
                }
                params.put("conference_hospital_id", conference_hoxpital_id);
                params.put("user_id", String.valueOf(MySharedPreferences.getMySharedPreferences().getDoctorID()));
                params.put("status", status);
                params.put("user_device_id", MySharedPreferences.getMySharedPreferences().getDeviceId());
                params.put("access_token", MySharedPreferences.getMySharedPreferences().getAccessToken());
                params.put("id", id);
                if (conference_user_id.equalsIgnoreCase(doctorid))
                    params.put("conferance_id", "Y");
                else
                    params.put("conferance_id", "N");
            } catch (JSONException e) {
                e.printStackTrace();
            }
            Log.e("appointment --->", params.toString());

            JsonParser jsonParser = new JsonParser();
            JsonObject object = (JsonObject) jsonParser.parse(params.toString());

            Call<GeneralResponse> call;
            call = RetrofitRestClient_Encryption.getInstance().appoinment_confirm_reject_Api(object);
            if (call == null) return;

            call.enqueue(new Callback<GeneralResponse>() {
                @Override
                public void onResponse(@NonNull Call<GeneralResponse> call, @NonNull Response<GeneralResponse> response) {
                    hideProgressDialog();
                    GeneralResponse generalResponse;
                    if (response.isSuccessful()) {
                        generalResponse = response.body();
                        if (Objects.requireNonNull(generalResponse).getCode() == 200) {
                            Toast.makeText(MakeAnAppoimentActivity.this, generalResponse.getMessage(), Toast.LENGTH_SHORT).show();
                            startActivity(new Intent(MakeAnAppoimentActivity.this, DashBoardActivity.class).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK));
                            AppUtils.finishFromLeftToRight(MakeAnAppoimentActivity.this);
                            finish();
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
                    getMethodFailure(t);
                }
            });

        } else {
            showSnackBar(getActivity(), getString(R.string.please_check_your_network));
        }
    }

    //run time validation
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

}
