package com.mycaredoctor_india.activity;

import android.accounts.AuthenticatorException;
import android.accounts.NetworkErrorException;
import android.content.Intent;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import androidx.appcompat.widget.AppCompatEditText;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.text.TextUtils;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mycaredoctor_india.model.AppointmentListResponse.AppointmentList;
import com.mycaredoctor_india.model.AppointmentListResponse.AppointmentListModel;
import com.mycaredoctor_india.R;
import com.mycaredoctor_india.adaptor.ScheduleListAdapter;
import com.mycaredoctor_india.dialog.TockenDialog;
import com.mycaredoctor_india.onclick_listener.OnMenuselection;
import com.mycaredoctor_india.retrofit.RetrofitRestClient;
import com.mycaredoctor_india.retrofit.RetrofitRestClient_Encryption;
import com.mycaredoctor_india.util.AppUtils;
import com.mycaredoctor_india.util.MySharedPreferences;
import com.mycaredoctor_india.video_calling.activity.MultiPartyActivity;

import org.json.JSONException;
import org.json.JSONObject;

import java.net.SocketTimeoutException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Objects;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ScheduleListActivity extends BaseActivity implements OnMenuselection {

    @BindView(R.id.txt_header_title)
    AppCompatTextView txtHeaderTitle;
    @BindView(R.id.searchview)
    AppCompatEditText searchview;
    @BindView(R.id.lstAppointment)
    RecyclerView lstAppointment;
    @BindView(R.id.swipeRefreshLayout)
    SwipeRefreshLayout swipeRefreshLayout;
    ArrayList<AppointmentList> list = new ArrayList<>();
    ScheduleListAdapter adapter;
    TockenDialog dialog;
    @BindView(R.id.txt_no_data)
    AppCompatTextView txtNoData;
    @BindView(R.id.txtTryAgain)
    AppCompatTextView txtTryAgain;
    @BindView(R.id.main_progress)
    ProgressBar mainProgress;
    @BindView(R.id.img_search)
    AppCompatImageView imgSearch;
    private int TOTAL_PAGES;
    private static final int PAGE_START = 1;
    private int currentPage = PAGE_START;
    String roomname = "";
    String id = String.valueOf(MySharedPreferences.getMySharedPreferences().getDoctorID());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_schedule_list);
        ButterKnife.bind(this);
        initView();
    }

    private void initView() {
        txtHeaderTitle.setText(R.string.appointments);
        dialog = new TockenDialog(this);
        roomname = getIntent().getStringExtra("ROOMNAME");
        txtNoData.setVisibility(View.GONE);
        txtTryAgain.setVisibility(View.GONE);
        list.clear();
        appointmentListAPI();
        imgSearch.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (TextUtils.isEmpty(Objects.requireNonNull(searchview.getText()).toString())) {
                    searchview.requestFocus();
                    showSnackBar(ScheduleListActivity.this, "Please write patient name first!");
                } else {
                    AppUtils.hideSoftKeyboard(ScheduleListActivity.this);
                    list.clear();
                    appointmentListAPI();
                }
            }
        });

        searchview.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                    AppUtils.hideSoftKeyboard(ScheduleListActivity.this);
                    list.clear();
                    appointmentListAPI();
                    return true;
                }
                return false;
            }
        });


        swipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                txtNoData.setVisibility(View.VISIBLE);
                txtTryAgain.setVisibility(View.VISIBLE);
                searchview.setText("");
                list.clear();
                swipeRefreshLayout.setRefreshing(false);
                appointmentListAPI();

            }
        });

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

    /*
     * for appointment List api
     * */
    private void appointmentListAPI() {
        if (AppUtils.isConnectedToInternet(getActivity())) {
            mainProgress.setVisibility(View.VISIBLE);
            txtNoData.setVisibility(View.GONE);
            txtTryAgain.setVisibility(View.GONE);
            lstAppointment.setVisibility(View.VISIBLE);
            JSONObject params = new JSONObject();
            try {
                if (MySharedPreferences.getMySharedPreferences().getAccositedType().equalsIgnoreCase("Hospital"))
                    params.put("hospital_id", String.valueOf(MySharedPreferences.getMySharedPreferences().getHospitalId()));
                params.put("user_id", String.valueOf(MySharedPreferences.getMySharedPreferences().getDoctorID()));
                params.put("user_device_id", MySharedPreferences.getMySharedPreferences().getDeviceId());
                params.put("access_token", MySharedPreferences.getMySharedPreferences().getAccessToken());
                params.put("appointment_search", AppUtils.getText(searchview));
            } catch (JSONException e) {
                e.printStackTrace();
            }
            Log.e("AppointmentList --->", params.toString());

            JsonParser jsonParser = new JsonParser();
            JsonObject object = (JsonObject) jsonParser.parse(params.toString());

            Call<AppointmentListModel> call;
            call = RetrofitRestClient_Encryption.getInstance().appoinmentList_Api(object);
            if (call == null) return;
            call.enqueue(new Callback<AppointmentListModel>() {
                @Override
                public void onResponse(@NonNull Call<AppointmentListModel> call, @NonNull Response<AppointmentListModel> response) {
                    mainProgress.setVisibility(View.GONE);
                    AppointmentListModel listResponse;
                    if (response.isSuccessful()) {
                        listResponse = response.body();
                        if (Objects.requireNonNull(listResponse).getCode() == 200) {
                            lstAppointment.setVisibility(View.VISIBLE);
                            list.addAll(listResponse.getData());
                            lstAppointment.setLayoutManager(new LinearLayoutManager(ScheduleListActivity.this));
                            adapter = new ScheduleListAdapter(ScheduleListActivity.this, list, ScheduleListActivity.this);
                            lstAppointment.setAdapter(adapter);

                        } else if (Objects.requireNonNull(listResponse).getCode() == 999) {
                            Toast.makeText(getActivity(), getResources().getString(R.string.unauthorize_attempt), Toast.LENGTH_LONG).show();
                            logout();
                        } else {
                            lstAppointment.setVisibility(View.GONE);
                            txtNoData.setVisibility(View.VISIBLE);
                            txtNoData.setText(listResponse.getMessage());
                        }

                    } else {
                        showSnackBar(getActivity(), response.message());
                    }
                }

                @Override
                public void onFailure(@NonNull Call<AppointmentListModel> call, @NonNull Throwable t) {
                    mainProgress.setVisibility(View.GONE);
                    getMethodFailure(t);
                }
            });

        } else {
            mainProgress.setVisibility(View.GONE);
            lstAppointment.setVisibility(View.GONE);
            txtNoData.setVisibility(View.VISIBLE);
            txtNoData.setText(getResources().getString(R.string.please_check_your_network));
            txtTryAgain.setVisibility(View.VISIBLE);
        }
    }


    //click
    @OnClick({R.id.ivBackArrow, R.id.ivRight})
    public void onViewClicked(View view) {
        switch (view.getId()) {
            case R.id.ivBackArrow:
                AppUtils.hideSoftKeyboard(getActivity());
                finish();
                break;
            case R.id.ivRight:
                dialog.show();

                break;
        }
    }

    @OnClick(R.id.txtTryAgain)
    public void onViewClicked() {
        list.clear();
        appointmentListAPI();
    }


    @Override
    public void onClick_Radio(int pos, String s) {
        if (s.equalsIgnoreCase("chat")) {
            startActivity(new Intent(this, ChatActivity.class)
                    .putExtra("PATIENT_ID", String.valueOf(list.get(pos).getUserId()))
                    .putExtra("PATIENT_NAME", list.get(pos).getPatientName())
                    .putExtra("Image", list.get(pos).getProfile_photo())
            );
        } else if (s.equalsIgnoreCase("video")) {
            if (list.get(pos).getCall_flag().equalsIgnoreCase("Y")) {
                startActivity(new Intent(this, MultiPartyActivity.class)
                        .putExtra("PATIENT_ID", list.get(pos).getUserId())
                        .putExtra("PAYMENT_ID", list.get(pos).getPayment_id())
                        .putExtra("PATIENTNAME", list.get(pos).getPatientName())
                        .putExtra("ROOMNAME", list.get(pos).getComment())
                        .putExtra("INTENT", "ScheduleListActivity")
                        .putExtra("CONFERENCE_CALL", list.get(pos).getConferanceCall())
                        .putExtra("CONFERENCE_USER_ID", list.get(pos).getConferanceUserId())
                        .putExtra("AMOUNT", list.get(pos).getAmount())
                        .putExtra("APPOINTMENT_ID", "" + list.get(pos).getId())
                );
                AppUtils.finishFromLeftToRight(this);

            } else {
                Toast.makeText(ScheduleListActivity.this, getString(R.string.initiate_call), Toast.LENGTH_LONG).show();
            }
          /* if (roomname!=null) {
               if (roomname.equalsIgnoreCase(list.get(pos).getComment())) {
                   startActivity(new Intent(this, MultiPartyActivity.class)
                           .putExtra("PATIENT_ID", list.get(pos).getUserId())
                           .putExtra("ROOMNAME", list.get(pos).getComment())
                           .putExtra("INTENT", "MyPatientsActivity")
                           .putExtra("CONFERENCE_CALL", list.get(pos).getConferanceCall())
                           .putExtra("CONFERENCE_USER_ID", list.get(pos).getConferanceUserId())
                           .putExtra("AMOUNT", list.get(pos).getAmount())
                           .putExtra("APPOINTMENT_ID", "" + list.get(pos).getId())
                   );
                   AppUtils.finishFromLeftToRight(this);
               }
               else if (list.get(pos).getConferanceUserId().equalsIgnoreCase(id))
               {
                   startActivity(new Intent(this, MultiPartyActivity.class)
                           .putExtra("PATIENT_ID", list.get(pos).getUserId())
                           .putExtra("ROOMNAME", list.get(pos).getComment())
                           .putExtra("INTENT", "MyPatientsActivity")
                           .putExtra("CONFERENCE_USER_ID", list.get(pos).getConferanceUserId())
                           .putExtra("CONFERENCE_CALL", list.get(pos).getConferanceCall())
                           .putExtra("AMOUNT", list.get(pos).getAmount())
                           .putExtra("APPOINTMENT_ID", "" + list.get(pos).getId())
                   );
                   AppUtils.finishFromLeftToRight(this);
               }


               else
               {
                   Toast.makeText(ScheduleListActivity.this,getString(R.string.initiate_call),Toast.LENGTH_LONG).show();
               }

           }
            else if (list.get(pos).getConferanceUserId().equalsIgnoreCase(id))
            {
                startActivity(new Intent(this, MultiPartyActivity.class)
                        .putExtra("PATIENT_ID", list.get(pos).getUserId())
                        .putExtra("ROOMNAME", list.get(pos).getComment())
                        .putExtra("INTENT", "MyPatientsActivity")
                        .putExtra("CONFERENCE_USER_ID", list.get(pos).getConferanceUserId())
                        .putExtra("CONFERENCE_CALL", list.get(pos).getConferanceCall())
                        .putExtra("AMOUNT", list.get(pos).getAmount())
                        .putExtra("APPOINTMENT_ID", "" + list.get(pos).getId())
                );
                AppUtils.finishFromLeftToRight(this);
            }
            else
            {
                Toast.makeText(ScheduleListActivity.this,getString(R.string.initiate_call),Toast.LENGTH_LONG).show();
            }*/
        }


    }
}
