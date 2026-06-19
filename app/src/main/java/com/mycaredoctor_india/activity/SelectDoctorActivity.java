package com.mycaredoctor_india.activity;

import android.accounts.AuthenticatorException;
import android.accounts.NetworkErrorException;
import android.content.Intent;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.util.Log;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mycaredoctor_india.dialog.DoctorProfileDialog;
import com.mycaredoctor_india.model.SelectDoctorResponse.SelectDoctorList;
import com.mycaredoctor_india.model.SelectDoctorResponse.SelectDoctorModel;
import com.mycaredoctor_india.R;
import com.mycaredoctor_india.adaptor.SelectDoctorAdapter;
import com.mycaredoctor_india.dialog.TockenDialog;
import com.mycaredoctor_india.pagination.EndlessRecyclerOnScrollListener;
import com.mycaredoctor_india.retrofit.RetrofitRestClient;
import com.mycaredoctor_india.retrofit.RetrofitRestClient_Encryption;
import com.mycaredoctor_india.util.AppUtils;
import com.mycaredoctor_india.util.MySharedPreferences;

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

public class SelectDoctorActivity extends BaseActivity {

    @BindView(R.id.txt_header_title)
    AppCompatTextView txtHeaderTitle;
    @BindView(R.id.lstDoctor)
    RecyclerView lstDoctor;
    String patient_name = "", intent_flag = "";
    int patient_id;
    public SelectDoctorAdapter adapter;
    public ArrayList<SelectDoctorList> list = new ArrayList<>();
    TockenDialog dialog;
    @BindView(R.id.txt_no_data)
    AppCompatTextView txtNoData;
    @BindView(R.id.txtTryAgain)
    AppCompatTextView txtTryAgain;
    @BindView(R.id.swipeRefreshLayout)
    SwipeRefreshLayout swipeRefreshLayout;
    @BindView(R.id.main_progress)
    ProgressBar mainProgress;
    private int TOTAL_PAGES;
    private static final int PAGE_START = 1;
    private int currentPage = PAGE_START;

    LinearLayoutManager linearLayoutManager;
    private EndlessRecyclerOnScrollListener endlessRecyclerOnScrollListener;
    DoctorProfileDialog doctorProfileDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_select_doctor);
        ButterKnife.bind(this);
        doctorProfileDialog = new DoctorProfileDialog(getActivity());
        initView();
    }

    //initialize
    private void initView() {
        dialog = new TockenDialog(this);
        txtNoData.setVisibility(View.GONE);
        txtTryAgain.setVisibility(View.GONE);
        Intent intent = getIntent();
        patient_id = intent.getIntExtra("PATIENT_ID", 0);
        patient_name = intent.getStringExtra("PATIENT_NAME");
        intent_flag = intent.getStringExtra("SELECT");
        txtHeaderTitle.setText(R.string.select_Doctor);
        list.clear();
        doctorlistAPI();

        swipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                txtNoData.setVisibility(View.GONE);
                txtTryAgain.setVisibility(View.GONE);
                list.clear();
                swipeRefreshLayout.setRefreshing(false);
                doctorlistAPI();
            }
        });

    }

 //click
    @OnClick({R.id.ivBackArrow, R.id.ivRight})
    public void onViewClicked(View view) {
        switch (view.getId()) {
            case R.id.ivBackArrow:
                finish();
                AppUtils.finishFromLeftToRight(this);
                break;
            case R.id.ivRight:
                dialog.show();
                break;
        }
    }

    /*
     * for Doctor List api
     * */
    private void doctorlistAPI() {
        if (AppUtils.isConnectedToInternet(getActivity())) {
            txtNoData.setVisibility(View.GONE);
            txtTryAgain.setVisibility(View.GONE);
            JSONObject params = new JSONObject();
            try {
                params.put("user_device_id", String.valueOf(MySharedPreferences.getMySharedPreferences().getDeviceId()));
                params.put("user_id", String.valueOf(patient_id));
                params.put("doctor_id", ""+MySharedPreferences.getMySharedPreferences().getDoctorID());
                params.put("access_token", "" + MySharedPreferences.getMySharedPreferences().getAccessToken());
            } catch (JSONException e) {
                e.printStackTrace();
            }
            Log.e("doctorlist --->", params.toString());

            JsonParser jsonParser = new JsonParser();
            JsonObject object = (JsonObject) jsonParser.parse(params.toString());

            Call<SelectDoctorModel> call;
            call = RetrofitRestClient_Encryption.getInstance().doctorList_Api(object);
            if (call == null) return;

            call.enqueue(new Callback<SelectDoctorModel>() {
                @Override
                public void onResponse(@NonNull Call<SelectDoctorModel> call, @NonNull Response<SelectDoctorModel> response) {
                    mainProgress.setVisibility(View.GONE);
                    SelectDoctorModel listResponse;
                    if (response.isSuccessful()) {
                        listResponse = response.body();
                        if (Objects.requireNonNull(listResponse).getCode() == 200) {
                            list.addAll(listResponse.getData());
                            lstDoctor.setVisibility(View.VISIBLE);
                            linearLayoutManager = new LinearLayoutManager(getActivity(), LinearLayoutManager.VERTICAL, false);
                            lstDoctor.setLayoutManager(linearLayoutManager);//Linear Items
                            lstDoctor.setItemAnimator(new DefaultItemAnimator());
                            adapter = new SelectDoctorAdapter(getActivity(), list,SelectDoctorActivity.this,null,"");
                            lstDoctor.setAdapter(adapter);
                            adapter.setOnItemClickLister(new SelectDoctorAdapter.OnItemClickLister() {
                                @Override
                                public void itemClicked(View view, int position) {
                                    if (intent_flag.equals("MEDICAL")) {
                                        startActivity(new Intent(SelectDoctorActivity.this, MedicalDocumentActivity.class)
                                                .putExtra("PATIENT_ID", patient_id)
                                                .putExtra("HOSPITLID", list.get(position).getHospital_id())
                                                .putExtra("DOCTOR_ID", list.get(position).getUserId()));
                                    } else if (intent_flag.equals("NOTES")) {
                                        startActivity(new Intent(SelectDoctorActivity.this, PatientNoteActivity.class)
                                                .putExtra("PATIENT_NAME", patient_name)
                                                .putExtra("PATIENT_ID", patient_id)
                                                .putExtra("NOTES", "SELECT_DOCTOR")
                                                .putExtra("HOSPITLID", list.get(position).getHospital_id())
                                                .putExtra("DOCTOR_ID", list.get(position).getUserId())
                                        );
                                    }

                                }
                            });

                        }
                        else if (Objects.requireNonNull(listResponse).getCode() == 999) {
                            Toast.makeText(getActivity(), getResources().getString(R.string.unauthorize_attempt), Toast.LENGTH_LONG).show();
                            logout();
                        }
                        else {
                            txtNoData.setText(listResponse.getMessage());
                            txtNoData.setVisibility(View.VISIBLE);
                        }

                    } else {
                        showSnackBar(getActivity(), response.message());
                    }
                }

                @Override
                public void onFailure(@NonNull Call<SelectDoctorModel> call, @NonNull Throwable t) {
                    mainProgress.setVisibility(View.GONE);
                    getMethodFailure(t);
                }
            });

        } else {
            mainProgress.setVisibility(View.GONE);
            txtNoData.setVisibility(View.VISIBLE);
            txtNoData.setText(getResources().getString(R.string.please_check_your_network));
            txtTryAgain.setVisibility(View.VISIBLE);
        }
    }
  //click
    @OnClick(R.id.txtTryAgain)
    public void onViewClicked() {
        list.clear();
        doctorlistAPI();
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
}
