package com.mycaredoctor_india.activity;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.AppCompatEditText;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.accounts.AuthenticatorException;
import android.accounts.NetworkErrorException;
import android.app.Activity;
import android.app.DatePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mycaredoctor_india.R;
import com.mycaredoctor_india.adaptor.MedicineDetalAdapter;
import com.mycaredoctor_india.model.GeneralResponse;
import com.mycaredoctor_india.model.Medical;
import com.mycaredoctor_india.model.MedicalDetails;
import com.mycaredoctor_india.onclick_listener.OnClickvalue;
import com.mycaredoctor_india.retrofit.RetrofitRestClient;
import com.mycaredoctor_india.retrofit.RetrofitRestClient_Encryption;
import com.mycaredoctor_india.util.AppUtils;
import com.mycaredoctor_india.util.MySharedPreferences;

import org.json.JSONException;
import org.json.JSONObject;

import java.net.SocketTimeoutException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Objects;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class Medicinedetail_Activity extends BaseActivity implements OnClickvalue {
    @BindView(R.id.recycle_medicine)
    RecyclerView recycle_medicine;
    @BindView(R.id.bt_send)
    AppCompatButton bt_send;
    @BindView(R.id.txt_starttime)
    AppCompatTextView txt_starttime;
    @BindView(R.id.txt_end)
    AppCompatTextView txt_end;
    @BindView(R.id.et_remark)
    AppCompatEditText et_remark;
    @BindView(R.id.li_enddate)
    LinearLayout li_enddate;
    @BindView(R.id.li_startdate)
    LinearLayout li_startdate;
    @BindView(R.id.ivRight)
    AppCompatImageView ivRight;
    MedicineDetalAdapter medicineDetalAdapter;
    @BindView(R.id.txt_header_title)
    AppCompatTextView txtHeaderTitle;
    Calendar calendar = Calendar.getInstance();
    ArrayList<MedicalDetails> medicalDetailslist = new ArrayList<MedicalDetails>();
    ArrayList<Medical> al = new ArrayList<Medical>();
    String  patient_id, flag = "";
    int id;
    DatePickerDialog datePickerDialog;
    public boolean isavailable;
    Date date1, date2;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_medicinedetail_);
        ButterKnife.bind(this);
        initview();
    }

    private void initview() {
        ivRight.setVisibility(View.INVISIBLE);
        id = getIntent().getIntExtra("ID", 0);
        patient_id = getIntent().getStringExtra("PATIENT_ID");
        flag = getIntent().getStringExtra("FLAG");
        txtHeaderTitle.setText(getString(R.string.eprescription));
        MedicalDetails medicalDetails = new MedicalDetails();
        medicalDetails.setName("");
        medicalDetails.setFrequency("");
        medicalDetails.setTotaldays("");
        medicalDetailslist.add(medicalDetails);
        medicineDetalAdapter = new MedicineDetalAdapter(medicalDetailslist, getActivity(), Medicinedetail_Activity.this);
        RecyclerView.LayoutManager mnLayoutManager = new LinearLayoutManager(getApplicationContext());
        recycle_medicine.setLayoutManager(mnLayoutManager);
        recycle_medicine.setItemAnimator(new DefaultItemAnimator());
        recycle_medicine.setAdapter(medicineDetalAdapter);


    }

    @OnClick({R.id.layout_additems, R.id.bt_send, R.id.li_startdate, R.id.li_enddate, R.id.ivBackArrow})
    public void onclick(View view) {
        switch (view.getId()) {
            case R.id.layout_additems:
                setview();
                break;
            case R.id.ivBackArrow:
                finish();
                break;

            case R.id.bt_send:
                if (validation()) {
                    sendApi_pharmacy();
                }
                break;
            case R.id.li_startdate:
                hideKeyboard(this);
                datePickerDialog = new DatePickerDialog(Medicinedetail_Activity.this,
                        new DatePickerDialog.OnDateSetListener() {
                            @Override
                            public void onDateSet(DatePicker datePicker, int year, int month, int day) {
                                SimpleDateFormat simpledateformat = new SimpleDateFormat("yyyy-MM-dd");
                                Calendar newDate = Calendar.getInstance();
                                newDate.set(year, month, day);
                                String selectedDate = simpledateformat.format(newDate.getTime());
                                txt_starttime.setText(selectedDate);
                            }
                        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));
                datePickerDialog.getDatePicker().setMinDate(calendar.getTimeInMillis());
                datePickerDialog.show();

                break;
            case R.id.li_enddate:
                hideKeyboard(this);
                datePickerDialog = new DatePickerDialog(Medicinedetail_Activity.this,
                        new DatePickerDialog.OnDateSetListener() {
                            @Override
                            public void onDateSet(DatePicker datePicker, int year, int month, int day) {
                                SimpleDateFormat simpledateformat = new SimpleDateFormat("yyyy-MM-dd");
                                Calendar newDate = Calendar.getInstance();
                                newDate.set(year, month, day);
                                String selectedDate = simpledateformat.format(newDate.getTime());
                                txt_end.setText(selectedDate);
                            }
                        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));
                datePickerDialog.getDatePicker().setMinDate(calendar.getTimeInMillis());
                datePickerDialog.show();
                break;
        }
    }

    //laboratory send prescription
    private void sendApi_laboratory() {
        Gson gson = new GsonBuilder().create();
        JsonArray medicalarray = gson.toJsonTree(al).getAsJsonArray();
        if (AppUtils.isConnectedToInternet(getActivity())) {
            showProgressDialog(this);
            JSONObject params = new JSONObject();
            try {
                params.put("physician_user_id", String.valueOf(MySharedPreferences.getMySharedPreferences().getDoctorID()));
                params.put("user_device_id", MySharedPreferences.getMySharedPreferences().getDeviceId());
                params.put("access_token", MySharedPreferences.getMySharedPreferences().getAccessToken());
                params.put("laboratory_id", "" + id);
                params.put("e_prescription", "" + medicalarray);
                params.put("start_date", AppUtils.getText(txt_starttime));
                params.put("expire_date", AppUtils.getText(txt_end));
                params.put("patient_user_id", patient_id);
            } catch (JSONException e) {
                e.printStackTrace();
            }
            Log.e("sendApi_laboratory --->", params.toString());

            JsonParser jsonParser = new JsonParser();
            JsonObject object = (JsonObject) jsonParser.parse(params.toString());

            Call<GeneralResponse> call;
            call = RetrofitRestClient_Encryption.getInstance().sendpres_laboratory(object);
            if (call == null) return;

            call.enqueue(new Callback<GeneralResponse>() {
                @Override
                public void onResponse(@NonNull Call<GeneralResponse> call, @NonNull Response<GeneralResponse> response) {
                    hideProgressDialog();
                    GeneralResponse generalResponse;
                    if (response.isSuccessful()) {
                        generalResponse = response.body();
                        if (Objects.requireNonNull(generalResponse).getCode() == 200) {
                            Toast.makeText(Medicinedetail_Activity.this, generalResponse.getMessage(), Toast.LENGTH_LONG).show();
                            startActivity(new Intent(Medicinedetail_Activity.this, DashBoardActivity.class).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK));
                            finish();
                        } else if (Objects.requireNonNull(generalResponse).getCode() == 999) {
                            Toast.makeText(getActivity(), getResources().getString(R.string.unauthorize_attempt), Toast.LENGTH_LONG).show();
                            logout();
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
            //      txtNoData.setText(getResources().getString(R.string.please_check_your_network));
            showSnackBar(getActivity(), getString(R.string.please_check_your_network));
        }
    }

    /**
     * send prescription to pharmacy
     */
    private void sendApi_pharmacy() {
        Gson gson = new GsonBuilder().create();
        JsonArray medicalarray = gson.toJsonTree(al).getAsJsonArray();
        if (AppUtils.isConnectedToInternet(getActivity())) {
            showProgressDialog(this);
            JSONObject params = new JSONObject();
            try {
                if (MySharedPreferences.getMySharedPreferences().getAccositedType().equalsIgnoreCase("Hospital"))
                    params.put("hospital_id", String.valueOf(MySharedPreferences.getMySharedPreferences().getHospitalId()));
                params.put("physician_user_id", String.valueOf(MySharedPreferences.getMySharedPreferences().getDoctorID()));
                params.put("user_device_id", MySharedPreferences.getMySharedPreferences().getDeviceId());
                params.put("access_token", MySharedPreferences.getMySharedPreferences().getAccessToken());
                if (id > 0)
                    params.put("pharmacy_id", "" + id);
                params.put("e_prescription", "" + medicalarray);
                params.put("start_date", AppUtils.getText(txt_starttime));
                params.put("expire_date", AppUtils.getText(txt_end));
                params.put("patient_user_id", patient_id);
                params.put("remarks", AppUtils.getText(et_remark));

            } catch (JSONException e) {
                e.printStackTrace();
            }
            Log.e("send prescription --->", params.toString());

            JsonParser jsonParser = new JsonParser();
            JsonObject object = (JsonObject) jsonParser.parse(params.toString());

            Call<GeneralResponse> call;
            call = RetrofitRestClient_Encryption.getInstance().sendPres_Pharmacy(object);
            if (call == null) return;

            call.enqueue(new Callback<GeneralResponse>() {
                @Override
                public void onResponse(@NonNull Call<GeneralResponse> call, @NonNull Response<GeneralResponse> response) {
                    hideProgressDialog();
                    GeneralResponse generalResponse;
                    if (response.isSuccessful()) {
                        generalResponse = response.body();
                        if (Objects.requireNonNull(generalResponse).getCode() == 200) {
                            Toast.makeText(Medicinedetail_Activity.this, generalResponse.getMessage(), Toast.LENGTH_LONG).show();
                            startActivity(new Intent(Medicinedetail_Activity.this, DashBoardActivity.class).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK));
                            finish();
                        } else if (Objects.requireNonNull(generalResponse).getCode() == 999) {
                            Toast.makeText(getActivity(), getResources().getString(R.string.unauthorize_attempt), Toast.LENGTH_LONG).show();
                            logout();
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
            //      txtNoData.setText(getResources().getString(R.string.please_check_your_network));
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

    public static void hideKeyboard(Medicinedetail_Activity activity) {
        InputMethodManager imm = (InputMethodManager) activity.getSystemService(Activity.INPUT_METHOD_SERVICE);
        //Find the currently focused view, so we can grab the correct window token from it.
        View view = activity.getCurrentFocus();
        //If no view currently has focus, create a new one, just so we can grab a window token from it
        if (view == null) {
            view = new View(activity);
        }
        imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
    }

    //validtion
    private boolean validation() {
        datedifference();
        isavailable = true;
        al.clear();
        for (int i = 0; i < medicalDetailslist.size(); i++) {
            View views = recycle_medicine.getChildAt(i);
            EditText et_medicinename = views.findViewById(R.id.et_medicinename);
            EditText et_morning = views.findViewById(R.id.et_morning);
            EditText et_afternoon = views.findViewById(R.id.et_afternoon);
            EditText et_eve = views.findViewById(R.id.et_eve);
            EditText et_totaldays = views.findViewById(R.id.et_totaldays);
            Medical medical = new Medical();
            medical.setName(et_medicinename.getText().toString());
            medical.setFrequency(et_morning.getText().toString() + "-" + et_afternoon.getText().toString() + "-" + et_eve.getText().toString());
            medical.setTotaldays(et_totaldays.getText().toString());
            al.add(medical);
            if (TextUtils.isEmpty(AppUtils.getText(et_medicinename))) {
                showSnackBar(getActivity(), getString(R.string.please_enter_medicine_name));
                isavailable = false;
                break;
            } else if (TextUtils.isEmpty(AppUtils.getText(et_morning))) {
                showSnackBar(getActivity(), getString(R.string.please_enter_morning_frequency));
                isavailable = false;
                break;
            } else if (TextUtils.isEmpty(AppUtils.getText(et_afternoon))) {
                showSnackBar(getActivity(), getString(R.string.please_enter_afternoon_frequency));
                isavailable = false;
                break;
            } else if (TextUtils.isEmpty(AppUtils.getText(et_eve))) {
                showSnackBar(getActivity(), getString(R.string.please_enter_eve_frequency));
                isavailable = false;
                break;
            } else if (TextUtils.isEmpty(AppUtils.getText(et_totaldays))) {
                showSnackBar(getActivity(), getString(R.string.please_enter_total_days));
                isavailable = false;
                break;
            }

        }
        if (isavailable == false) {
            return false;
        } else if (TextUtils.isEmpty(AppUtils.getText(txt_starttime))) {
            showSnackBar(getActivity(), getString(R.string.please_enter_start_Date));
            return false;
        } else if (TextUtils.isEmpty(AppUtils.getText(txt_end))) {
            showSnackBar(getActivity(), getString(R.string.please_enter_end_Date));
            return false;
        } /*else if (TextUtils.isEmpty(AppUtils.getText(et_remark))) {
            showSnackBar(getActivity(), getString(R.string.please_enter_remark));
            return false;
        }*/
        else if (isTimeAfter(date1, date2) == false) {
            showSnackBar(getActivity(), "Please enter start date less than  end date");
            return false;
        }else {
            return true;

        }
    }

    private void datedifference() {
        date2 = null;
        try {
            date2 = new SimpleDateFormat("yyyy-MM-dd").parse(txt_end.getText().toString());
        } catch (ParseException e) {
            e.printStackTrace();
        }
        String sDate1 = txt_starttime.getText().toString();
        date1 = null;
        try {
            date1 = new SimpleDateFormat("yyyy-MM-dd").parse(sDate1);
        } catch (ParseException e) {
            e.printStackTrace();
        }
        System.out.println(sDate1 + "\t" + date1);

    }

    private void setview() {
        // al.add(1);
        MedicalDetails medicalDetails = new MedicalDetails();
        medicalDetails.setName("");
        medicalDetails.setFrequency("");
        medicalDetails.setTotaldays("");
        medicalDetailslist.add(medicalDetails);
        medicineDetalAdapter = new MedicineDetalAdapter(medicalDetailslist, getActivity(), Medicinedetail_Activity.this);
        RecyclerView.LayoutManager mnLayoutManager = new LinearLayoutManager(getApplicationContext());
        recycle_medicine.setLayoutManager(mnLayoutManager);
        recycle_medicine.setItemAnimator(new DefaultItemAnimator());
        recycle_medicine.setAdapter(medicineDetalAdapter);

    }

    //remove index
    @Override
    public void onclick(int pos, String s) {
        medicalDetailslist.remove(pos);
        medicineDetalAdapter = new MedicineDetalAdapter(medicalDetailslist, getActivity(), Medicinedetail_Activity.this);
        RecyclerView.LayoutManager mnLayoutManager = new LinearLayoutManager(getApplicationContext());
        recycle_medicine.setLayoutManager(mnLayoutManager);
        recycle_medicine.setItemAnimator(new DefaultItemAnimator());
        recycle_medicine.setAdapter(medicineDetalAdapter);

    }
}