package com.mycaredoctor_india.activity;

import android.accounts.AuthenticatorException;
import android.accounts.NetworkErrorException;
import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.appcompat.widget.AppCompatRadioButton;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.appcompat.widget.Toolbar;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.RadioGroup;
import android.widget.Toast;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mycaredoctor_india.dialog.TockenDialog;
import com.mycaredoctor_india.model.GeneralResponse;
import com.mycaredoctor_india.model.ScheduleResponse;
import com.mycaredoctor_india.model.TimeMaster;
import com.mycaredoctor_india.R;
import com.mycaredoctor_india.retrofit.RetrofitRestClient;
import com.mycaredoctor_india.retrofit.RetrofitRestClient_Encryption;
import com.mycaredoctor_india.util.AppUtils;
import com.mycaredoctor_india.util.MySharedPreferences;

import org.json.JSONException;
import org.json.JSONObject;

import java.net.SocketTimeoutException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class WeekScheduleActivity extends BaseActivity {
    private static final String TAG = "WeekScheduleActivity";
    @BindView(R.id.ivBackArrow)
    AppCompatImageView ivBackArrow;
    @BindView(R.id.txt_header_title)
    AppCompatTextView txtHeaderTitle;
    @BindView(R.id.ivRight)
    AppCompatImageView ivRight;
    @BindView(R.id.toolbar)
    Toolbar toolbar;
    @BindView(R.id.rb_mon_fri_mor_open)
    AppCompatRadioButton rbMonFriMorOpen;
    @BindView(R.id.rb_mon_fri_mor_close)
    AppCompatRadioButton rbMonFriMorClose;
    @BindView(R.id.rg_mon_fri_mor)
    RadioGroup rgMonFriMor;
    @BindView(R.id.tv_mon_fri_mor_start)
    AppCompatTextView tvMonFriMorStart;
    @BindView(R.id.tv_mon_fri_mor_end)
    AppCompatTextView tvMonFriMorEnd;
    @BindView(R.id.lin_mon_fri_mor_time)
    LinearLayout linMonFriMorTime;
    @BindView(R.id.rb_mon_fri_eve_open)
    AppCompatRadioButton rbMonFriEveOpen;
    @BindView(R.id.rb_mon_fri_eve_close)
    AppCompatRadioButton rbMonFriEveClose;
    @BindView(R.id.rg_mon_fri_eve)
    RadioGroup rgMonFriEve;
    @BindView(R.id.tv_mon_fri_eve_start)
    AppCompatTextView tvMonFriEveStart;
    @BindView(R.id.tv_mon_fri_eve_end)
    AppCompatTextView tvMonFriEveEnd;
    @BindView(R.id.lin_mon_fri_eve_time)
    LinearLayout linMonFriEveTime;
    @BindView(R.id.rb_sat_mor_open)
    AppCompatRadioButton rbSatMorOpen;
    @BindView(R.id.rb_sat_mor_close)
    AppCompatRadioButton rbSatMorClose;
    @BindView(R.id.rg_sat_mor)
    RadioGroup rgSatMor;
    @BindView(R.id.tv_sat_mor_start)
    AppCompatTextView tvSatMorStart;
    @BindView(R.id.tv_sat_mor_end)
    AppCompatTextView tvSatMorEnd;
    @BindView(R.id.lin_sat_mor_time)
    LinearLayout linSatMorTime;
    @BindView(R.id.rb_sat_eve_open)
    AppCompatRadioButton rbSatEveOpen;
    @BindView(R.id.rb_sat_eve_close)
    AppCompatRadioButton rbSatEveClose;
    @BindView(R.id.rg_sat_eve)
    RadioGroup rgSatEve;
    @BindView(R.id.tv_sat_eve_start)
    AppCompatTextView tvSatEveStart;
    @BindView(R.id.tv_sat_eve_end)
    AppCompatTextView tvSatEveEnd;
    @BindView(R.id.lin_sat_eve_time)
    LinearLayout linSatEveTime;
    @BindView(R.id.rb_sun_mor_open)
    AppCompatRadioButton rbSunMorOpen;
    @BindView(R.id.rb_sun_mor_close)
    AppCompatRadioButton rbSunMorClose;
    @BindView(R.id.rg_sun_mor)
    RadioGroup rgSunMor;
    @BindView(R.id.tv_sun_mor_start)
    AppCompatTextView tvSunMorStart;
    @BindView(R.id.tv_sun_mor_end)
    AppCompatTextView tvSunMorEnd;
    @BindView(R.id.lin_sun_mor_time)
    LinearLayout linSunMorTime;
    @BindView(R.id.rb_sun_eve_open)
    AppCompatRadioButton rbSunEveOpen;
    @BindView(R.id.rb_sun_eve_close)
    AppCompatRadioButton rbSunEveClose;
    @BindView(R.id.rg_sun_eve)
    RadioGroup rgSunEve;
    @BindView(R.id.tv_sun_eve_start)
    AppCompatTextView tvSunEveStart;
    @BindView(R.id.tv_sun_eve_end)
    AppCompatTextView tvSunEveEnd;
    @BindView(R.id.lin_sun_eve_time)
    LinearLayout linSunEveTime;
    @BindView(R.id.btn_submit)
    AppCompatButton btnSubmit;
    List<TimeMaster> timeMasterList;
    List<ScheduleResponse.Datum> list = new ArrayList<>();
    ScheduleResponse scheduleResponse;
    TockenDialog dialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.week_schedule);
        ButterKnife.bind(this);
        txtHeaderTitle.setText(getString(R.string.weekschdule));
        timeMasterList = new ArrayList<>();
        dialog = new TockenDialog(this);
        rgOnCheckChange();
        getschedulelist();
    }

    private void getschedulelist() {
        if (AppUtils.isConnectedToInternet(getActivity())) {
            showProgressDialog(getActivity());
            JSONObject params = new JSONObject();
            try {
                if (MySharedPreferences.getMySharedPreferences().getAccositedType().equalsIgnoreCase("Hospital"))
                    params.put("hospital_id", "" + MySharedPreferences.getMySharedPreferences().getHospitalId());
                params.put("user_id", String.valueOf(MySharedPreferences.getMySharedPreferences().getDoctorID()));
                params.put("user_device_id", MySharedPreferences.getMySharedPreferences().getDeviceId());
                params.put("access_token", MySharedPreferences.getMySharedPreferences().getAccessToken());

            } catch (JSONException e) {
                e.printStackTrace();
            }
            Log.e("Schedule List --->", params.toString());

            JsonParser jsonParser = new JsonParser();
            JsonObject object = (JsonObject) jsonParser.parse(params.toString());

            Call<ScheduleResponse> call;
            call = RetrofitRestClient_Encryption.getInstance().getScheduleList(object);
            if (call == null) return;

            call.enqueue(new Callback<ScheduleResponse>() {
                @Override
                public void onResponse(@NonNull Call<ScheduleResponse> call, @NonNull Response<ScheduleResponse> response) {
                    hideProgressDialog();

                    if (response.isSuccessful()) {
                        scheduleResponse = response.body();
                        if (Objects.requireNonNull(scheduleResponse).getCode() == 200) {
                            list.addAll(scheduleResponse.getData());
                            setData(list);
                        } else if (Objects.requireNonNull(scheduleResponse).getCode() == 999) {
                            Toast.makeText(getActivity(), getResources().getString(R.string.unauthorize_attempt), Toast.LENGTH_LONG).show();
                            logout();
                        } else {
                            showSnackBar(getActivity(), scheduleResponse.getMessage());
                        }

                    } else {
                        showSnackBar(getActivity(), response.message());
                    }
                }

                @Override
                public void onFailure(@NonNull Call<ScheduleResponse> call, @NonNull Throwable t) {
                    hideProgressDialog();
                    getMethodFailure(t);
                }
            });

        } else {
            hideProgressDialog();

        }
    }

    /**
     * check validation of gitting data from get schedule time api
     **/
    private void setData(List<ScheduleResponse.Datum> list) {
        if (list.get(0).getMorningOpenCloseFlag().equals("Y")) {
            tvMonFriMorStart.setText(list.get(0).getMorningStartTime());
            tvMonFriMorEnd.setText(list.get(0).getMorningEndTime());
            rbMonFriMorOpen.setChecked(true);
        } else {
            linMonFriMorTime.setVisibility(View.GONE);
            rbMonFriMorClose.setChecked(true);
        }

        if (list.get(0).getEveningOpenCloseFlag().equals("Y")) {
            tvMonFriEveStart.setText(list.get(0).getEveningStartTime());
            tvMonFriEveEnd.setText(list.get(0).getEveningEndTime());
            rbMonFriEveOpen.setChecked(true);
        } else {
            linMonFriEveTime.setVisibility(View.GONE);
            rbMonFriEveClose.setChecked(true);
        }

        if (list.get(1).getMorningOpenCloseFlag().equals("Y")) {
            tvSatMorStart.setText(list.get(1).getMorningStartTime());
            tvSatMorEnd.setText(list.get(1).getMorningEndTime());
            rbSatMorOpen.setChecked(true);
        } else {
            linSatMorTime.setVisibility(View.GONE);
            rbSatMorClose.setChecked(true);
        }

        if (list.get(1).getEveningOpenCloseFlag().equals("Y")) {
            tvSatEveStart.setText(list.get(1).getEveningStartTime());
            tvSatEveEnd.setText(list.get(1).getEveningEndTime());
            rbSatEveOpen.setChecked(true);
        } else {
            linSatEveTime.setVisibility(View.GONE);
            rbSatEveClose.setChecked(true);
        }

        if (list.get(2).getMorningOpenCloseFlag().equals("Y")) {
            tvSunMorStart.setText(list.get(2).getMorningStartTime());
            tvSunMorEnd.setText(list.get(2).getMorningEndTime());
            rbSunMorOpen.setChecked(true);
        } else {
            linSunMorTime.setVisibility(View.GONE);
            rbSunMorClose.setChecked(true);
        }

        if (list.get(2).getEveningOpenCloseFlag().equals("Y")) {
            tvSunEveStart.setText(list.get(2).getEveningStartTime());
            tvSunEveEnd.setText(list.get(2).getEveningEndTime());
            rbSunEveOpen.setChecked(true);
        } else {
            linSunEveTime.setVisibility(View.GONE);
            rbSunEveClose.setChecked(true);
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

    private void rgOnCheckChange() {
        rgMonFriMor.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                if (rbMonFriMorOpen.isChecked()) {
                    linMonFriMorTime.setVisibility(View.VISIBLE);
                } else if (rbMonFriMorClose.isChecked()) {
                    linMonFriMorTime.setVisibility(View.GONE);
                    tvMonFriMorStart.setText("");
                    tvMonFriMorEnd.setText("");
                }
            }
        });

        rgMonFriEve.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                if (rbMonFriEveOpen.isChecked()) {
                    linMonFriEveTime.setVisibility(View.VISIBLE);
                } else if (rbMonFriEveClose.isChecked()) {
                    linMonFriEveTime.setVisibility(View.GONE);
                    tvMonFriEveStart.setText("");
                    tvMonFriEveEnd.setText("");
                }
            }
        });

        rgSatMor.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                if (rbSatMorOpen.isChecked()) {
                    linSatMorTime.setVisibility(View.VISIBLE);
                } else if (rbSatMorClose.isChecked()) {
                    linSatMorTime.setVisibility(View.GONE);
                    tvSatMorStart.setText("");
                    tvSatMorEnd.setText("");
                }
            }
        });

        rgSatEve.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                if (rbSatEveOpen.isChecked()) {
                    linSatEveTime.setVisibility(View.VISIBLE);
                } else if (rbSatEveClose.isChecked()) {
                    linSatEveTime.setVisibility(View.GONE);
                    tvSatEveStart.setText("");
                    tvSatEveEnd.setText("");
                }
            }
        });

        rgSunMor.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                if (rbSunMorOpen.isChecked()) {
                    linSunMorTime.setVisibility(View.VISIBLE);
                } else if (rbSunMorClose.isChecked()) {
                    linSunMorTime.setVisibility(View.GONE);
                    tvSunMorStart.setText("");
                    tvSunMorEnd.setText("");
                }
            }
        });

        rgSunEve.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                if (rbSunEveOpen.isChecked()) {
                    linSunEveTime.setVisibility(View.VISIBLE);
                } else if (rbSunEveClose.isChecked()) {
                    linSunEveTime.setVisibility(View.GONE);
                    tvSunEveStart.setText("");
                    tvSunEveEnd.setText("");
                }
            }
        });
    }

    //click
    @OnClick({R.id.ivBackArrow, R.id.tv_mon_fri_mor_start, R.id.tv_mon_fri_mor_end, R.id.tv_mon_fri_eve_start, R.id.tv_mon_fri_eve_end, R.id.tv_sat_mor_start, R.id.tv_sat_mor_end, R.id.tv_sat_eve_start, R.id.tv_sat_eve_end, R.id.tv_sun_mor_start, R.id.tv_sun_mor_end, R.id.tv_sun_eve_start, R.id.tv_sun_eve_end, R.id.btn_submit,R.id.ivRight})
    public void onViewClicked(View view) {
        switch (view.getId()) {
            case R.id.ivBackArrow:
                onBackPressed();
                break;
            case R.id.tv_mon_fri_mor_start:
                selectTime(tvMonFriMorStart);
                break;
            case R.id.tv_mon_fri_mor_end:
                selectTime(tvMonFriMorEnd);
                break;
            case R.id.tv_mon_fri_eve_start:
                selectTime(tvMonFriEveStart);
                break;
            case R.id.tv_mon_fri_eve_end:
                selectTime(tvMonFriEveEnd);
                break;
            case R.id.tv_sat_mor_start:
                selectTime(tvSatMorStart);
                break;
            case R.id.tv_sat_mor_end:
                selectTime(tvSatMorEnd);
                break;
            case R.id.tv_sat_eve_start:
                selectTime(tvSatEveStart);
                break;
            case R.id.tv_sat_eve_end:
                selectTime(tvSatEveEnd);
                break;
            case R.id.tv_sun_mor_start:
                selectTime(tvSunMorStart);
                break;
            case R.id.tv_sun_mor_end:
                selectTime(tvSunMorEnd);
                break;
            case R.id.tv_sun_eve_start:
                selectTime(tvSunEveStart);
                break;
            case R.id.tv_sun_eve_end:
                selectTime(tvSunEveEnd);
                break;
            case R.id.btn_submit:
                if (validation())
                    allCheck();
                break;
            case R.id.ivRight:
                dialog.show();
                break;
        }
    }


    private boolean validation() {

        if (!tvMonFriMorStart.getText().toString().isEmpty() && !tvMonFriMorEnd.getText().toString().isEmpty()) {
            if (compare_time_start_and_end(tvMonFriMorStart.getText().toString(), tvMonFriMorEnd.getText().toString()) == false) {
//                showSnackBar(getActivity(), "Please enter monday-friday morning start time less than morning end time");
                Toast.makeText(this, "Monday-Friday morning end time less than morning start time", Toast.LENGTH_SHORT).show();
                return false;
            }
        }

        if (!tvMonFriEveStart.getText().toString().isEmpty() && !tvMonFriEveEnd.getText().toString().isEmpty()) {
            if (compare_time_start_and_end(tvMonFriEveStart.getText().toString(), tvMonFriEveEnd.getText().toString()) == false) {
//                showSnackBar(getActivity(), "Please enter monday-friday evening start time less than evening end time");
                Toast.makeText(this, "Monday-Friday evening end time less than evening start time", Toast.LENGTH_SHORT).show();
                return false;
            }
        }

        if (!tvSatMorStart.getText().toString().isEmpty() && !tvSatMorEnd.getText().toString().isEmpty()) {
            if (compare_time_start_and_end(tvSatMorStart.getText().toString(), tvSatMorEnd.getText().toString()) == false) {
//                showSnackBar(getActivity(), "Please enter saturday morning start time less than morning end time");
                Toast.makeText(this, "Saturday morning end time less than morning start time", Toast.LENGTH_SHORT).show();
                return false;
            }
        }

        if (!tvSatEveStart.getText().toString().isEmpty() && !tvSatEveEnd.getText().toString().isEmpty()) {
            if (compare_time_start_and_end(tvSatEveStart.getText().toString(), tvSatEveEnd.getText().toString()) == false) {
//                showSnackBar(getActivity(), "Please enter saturday evening start time less than evening end time");
                Toast.makeText(this, "Saturday evening end time less than evening start time", Toast.LENGTH_SHORT).show();
                return false;
            }
        }

        if (!tvSunMorStart.getText().toString().isEmpty() && !tvSunMorEnd.getText().toString().isEmpty()) {
            if (compare_time_start_and_end(tvSunMorStart.getText().toString(), tvSunMorEnd.getText().toString()) == false) {
//                showSnackBar(getActivity(), "Please enter sunday morning start time less than morning end time");
                Toast.makeText(this, "Sunday morning end time less than morning start time", Toast.LENGTH_SHORT).show();
                return false;
            }
        }

        if (!tvSunEveStart.getText().toString().isEmpty() && !tvSunEveEnd.getText().toString().isEmpty()) {
            if (compare_time_start_and_end(tvSunEveStart.getText().toString(), tvSunEveEnd.getText().toString()) == false) {
//                showSnackBar(getActivity(), "Please enter sunday evening start time less than evening end time");
                Toast.makeText(this, "Sunday morning end time less than morning start time", Toast.LENGTH_SHORT).show();
                return false;
            }
        }

        if (rbMonFriMorOpen.isChecked()) {
            if (TextUtils.isEmpty(AppUtils.getText(tvMonFriMorStart)) || TextUtils.isEmpty(AppUtils.getText(tvMonFriMorEnd))) {
                Toast.makeText(this, getString(R.string.monday_friday) + " Morning : Start & End Time Required!", Toast.LENGTH_SHORT).show();
                return false;
            }
        }
        if (rbMonFriEveOpen.isChecked()) {
            if (TextUtils.isEmpty(AppUtils.getText(tvMonFriEveStart)) || TextUtils.isEmpty(AppUtils.getText(tvMonFriEveEnd))) {
                Toast.makeText(this, getString(R.string.monday_friday) + " Evening : Start & End Time Required!", Toast.LENGTH_SHORT).show();
                return false;
            }
        }
        if (rbSatMorOpen.isChecked()) {
            if (TextUtils.isEmpty(tvSatMorStart.getText().toString()) || TextUtils.isEmpty(tvSatMorEnd.getText().toString())) {
                Toast.makeText(this, getString(R.string.saturday) + " Morning : Start & End Time Required!", Toast.LENGTH_SHORT).show();
                return false;
            }
        }
        if (rbSatEveOpen.isChecked()) {
            if (TextUtils.isEmpty(tvSatEveStart.getText().toString()) || TextUtils.isEmpty(tvSatEveEnd.getText().toString())) {
                Toast.makeText(this, getString(R.string.saturday) + " Evening : Start & End Time Required!", Toast.LENGTH_SHORT).show();
                return false;
            }
        }
        if (rbSunMorOpen.isChecked()) {
            if (TextUtils.isEmpty(tvSunMorStart.getText().toString()) || TextUtils.isEmpty(tvSunMorEnd.getText().toString())) {
                Toast.makeText(this, getString(R.string.sunday) + " Morning : Start & End Time Required!", Toast.LENGTH_SHORT).show();
                return false;
            }
        }
        if (rbSunEveOpen.isChecked()) {
            if (TextUtils.isEmpty(tvSunEveStart.getText().toString()) || TextUtils.isEmpty(tvSunEveEnd.getText().toString())) {
                Toast.makeText(this, getString(R.string.sunday) + " Evening : Start & End Time Required!", Toast.LENGTH_SHORT).show();
                return false;
            }
        }
        return true;
    }

    private void allCheck() {
        String workingWeekStartDay = "", morningStartTime = "", morningEndTime = "", eveningStartTime = "", eveningEndTime = "",
                openCloseFlag_morning = "", openCloseFlag_eve = "";
        timeMasterList.clear();
        if (rbMonFriMorOpen.isChecked() || rbMonFriEveOpen.isChecked()) {
            workingWeekStartDay = getString(R.string.monday_friday);

            if (rbMonFriMorOpen.isChecked()) {
                morningStartTime = tvMonFriMorStart.getText().toString();
                morningEndTime = tvMonFriMorEnd.getText().toString();
                openCloseFlag_morning = "Y";
            } else {
                morningStartTime = "";
                morningEndTime = "";
                openCloseFlag_morning = "N";
            }
            if (rbMonFriEveOpen.isChecked()) {
                eveningStartTime = tvMonFriEveStart.getText().toString();
                eveningEndTime = tvMonFriEveEnd.getText().toString();
                openCloseFlag_eve = "Y";
            } else {
                openCloseFlag_eve = "N";
                eveningStartTime = "";
                eveningEndTime = "";
            }
            TimeMaster master = new TimeMaster();
            master.setWorkingWeekStartDay(workingWeekStartDay);
            master.setMorningStartTime(morningStartTime);
            master.setMorningEndTime(morningEndTime);
            master.setEveningStartTime(eveningStartTime);
            master.setEveningEndTime(eveningEndTime);
            master.setMorning_open_close_flag(openCloseFlag_morning);
            master.setEvening_open_close_flag(openCloseFlag_eve);
            timeMasterList.add(master);
        } else {
            TimeMaster master = new TimeMaster();
            master.setWorkingWeekStartDay(getString(R.string.monday_friday));
            master.setMorningStartTime("");
            master.setMorningEndTime("");
            master.setEveningStartTime("");
            master.setEveningEndTime("");
            master.setMorning_open_close_flag("N");
            master.setEvening_open_close_flag("N");
            timeMasterList.add(master);

        }
        if (rbSatMorOpen.isChecked() || rbSatEveOpen.isChecked()) {
            workingWeekStartDay = getString(R.string.saturday);

            if (rbSatMorOpen.isChecked()) {
                morningStartTime = tvSatMorStart.getText().toString();
                morningEndTime = tvSatMorEnd.getText().toString();
                openCloseFlag_morning = "Y";
            } else {
                morningStartTime = "";
                morningEndTime = "";
                openCloseFlag_morning = "N";
            }
            if (rbSatEveOpen.isChecked()) {
                eveningStartTime = tvSatEveStart.getText().toString();
                eveningEndTime = tvSatEveEnd.getText().toString();

                openCloseFlag_eve = "Y";
            } else {
                eveningStartTime = "";
                eveningEndTime = "";
                openCloseFlag_eve = "N";
            }
            TimeMaster master = new TimeMaster();
            master.setWorkingWeekStartDay(workingWeekStartDay);
            master.setMorningStartTime(morningStartTime);
            master.setMorningEndTime(morningEndTime);
            master.setEveningStartTime(eveningStartTime);
            master.setEveningEndTime(eveningEndTime);
            master.setMorning_open_close_flag(openCloseFlag_morning);
            master.setEvening_open_close_flag(openCloseFlag_eve);
            timeMasterList.add(master);
        } else {
            TimeMaster master = new TimeMaster();
            master.setWorkingWeekStartDay(getString(R.string.saturday));
            master.setMorningStartTime("");
            master.setMorningEndTime("");
            master.setEveningStartTime("");
            master.setEveningEndTime("");
            master.setMorning_open_close_flag("N");
            master.setEvening_open_close_flag("N");
            timeMasterList.add(master);
        }

        if (rbSunMorOpen.isChecked() || rbSunEveOpen.isChecked()) {
            workingWeekStartDay = getString(R.string.sunday);

            if (rbSunMorOpen.isChecked()) {
                openCloseFlag_morning = "Y";
                morningStartTime = tvSunMorStart.getText().toString();
                morningEndTime = tvSunMorEnd.getText().toString();
            } else {
                openCloseFlag_morning = "N";
                morningStartTime = "";
                morningEndTime = "";
            }
            if (rbSunEveOpen.isChecked()) {
                eveningStartTime = tvSunEveStart.getText().toString();
                eveningEndTime = tvSunEveEnd.getText().toString();
                openCloseFlag_eve = "Y";
            } else {
                eveningStartTime = "";
                eveningEndTime = "";
                openCloseFlag_eve = "N";
            }
            TimeMaster master = new TimeMaster();
            master.setWorkingWeekStartDay(workingWeekStartDay);
            master.setMorningStartTime(morningStartTime);
            master.setMorningEndTime(morningEndTime);
            master.setEveningStartTime(eveningStartTime);
            master.setEveningEndTime(eveningEndTime);
            master.setMorning_open_close_flag(openCloseFlag_morning);
            master.setEvening_open_close_flag(openCloseFlag_eve);
            timeMasterList.add(master);
        } else {
            TimeMaster master = new TimeMaster();
            master.setWorkingWeekStartDay(getString(R.string.sunday));
            master.setMorningStartTime("");
            master.setMorningEndTime("");
            master.setEveningStartTime("");
            master.setEveningEndTime("");
            master.setMorning_open_close_flag("N");
            master.setEvening_open_close_flag("N");
            timeMasterList.add(master);

        }

        updateTime(timeMasterList);

    }

    //select time
    private void selectTime(AppCompatTextView textView) {
        Calendar currentTime = Calendar.getInstance();
        int hour = currentTime.get(Calendar.HOUR_OF_DAY);
        int minute = currentTime.get(Calendar.MINUTE);

        TimePickerDialog timePickerDialog = new TimePickerDialog(this, AlertDialog.THEME_HOLO_LIGHT,
                (timePicker, selectedHour, selectedMinute) -> {
                    Calendar datetime = Calendar.getInstance();
                    datetime.set(Calendar.HOUR_OF_DAY, selectedHour);
                    datetime.set(Calendar.MINUTE, selectedMinute);
                    @SuppressLint("SimpleDateFormat")
                    SimpleDateFormat sdf = new SimpleDateFormat("hh:mm a");
                    textView.setText(sdf.format(datetime.getTime()));
                }, hour, minute, false);
        timePickerDialog.setTitle("Select Time");
        timePickerDialog.show();
    }

    //update time
    private void updateTime(List<TimeMaster> timeMasterList) {
        if (AppUtils.isConnectedToInternet(WeekScheduleActivity.this)) {
            showProgressDialog(WeekScheduleActivity.this);
            Gson gson = new GsonBuilder().create();
            JsonArray service = gson.toJsonTree(timeMasterList).getAsJsonArray();
            JSONObject params = new JSONObject();
            try {
                params.put("hospital_id", "" + MySharedPreferences.getMySharedPreferences().getHospitalId());
                params.put("user_id", "" + MySharedPreferences.getMySharedPreferences().getDoctorID());
                params.put("time_master", String.valueOf(service));
            } catch (JSONException e) {
                e.printStackTrace();
            }
            Log.e("updateTime --->", params.toString());

            JsonParser jsonParser = new JsonParser();
            JsonObject object = (JsonObject) jsonParser.parse(params.toString());

            Call<GeneralResponse> call;
            call = RetrofitRestClient_Encryption.getInstance().updateWorkSchedule(object);
            if (call == null) return;
            call.enqueue(new Callback<GeneralResponse>() {
                @Override
                public void onResponse(Call<GeneralResponse> call, Response<GeneralResponse> response) {
                    AppUtils.hideProgressDialog();
                    GeneralResponse gRes = response.body();

                    if (gRes != null) {
                        if (gRes.getCode() == 200) {
                            Toast.makeText(WeekScheduleActivity.this, "" + gRes.getMessage(), Toast.LENGTH_SHORT).show();
                            onBackPressed();
                        } else if (Objects.requireNonNull(gRes).getCode() == 999) {
                            Toast.makeText(getActivity(), getResources().getString(R.string.unauthorize_attempt), Toast.LENGTH_LONG).show();
                            logout();
                        } else {
                            Toast.makeText(WeekScheduleActivity.this, "" + gRes.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        hideProgressDialog();
                        Toast.makeText(WeekScheduleActivity.this, "Some thing went wrong", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<GeneralResponse> call, Throwable t) {
                    AppUtils.hideProgressDialog();
                    try {
                        if (t instanceof SocketTimeoutException) {
                            Toast.makeText(WeekScheduleActivity.this, getString(R.string.connection_timeout), Toast.LENGTH_SHORT).show();
                        } else if (t instanceof NetworkErrorException) {
                            Toast.makeText(WeekScheduleActivity.this, getString(R.string.network_error), Toast.LENGTH_SHORT).show();
                        } else if (t instanceof AuthenticatorException) {
                            Toast.makeText(WeekScheduleActivity.this, getString(R.string.authentiation_error), Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(WeekScheduleActivity.this, getString(R.string.something_went_wrong), Toast.LENGTH_SHORT).show();
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            });
        }
    }
}