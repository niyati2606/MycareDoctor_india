package com.mycaredoctor_india.activity;

import android.content.Intent;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import androidx.appcompat.widget.AppCompatEditText;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.util.Log;
import android.view.View;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mycaredoctor_india.model.PrescripationDataResponse.CategoryList;
import com.mycaredoctor_india.model.PrescripationDataResponse.PrescripationDateModel;
import com.mycaredoctor_india.R;
import com.mycaredoctor_india.adaptor.PrescripationDataAdapter;
import com.mycaredoctor_india.adaptor.PrescriptionDateDetailAdapter;
import com.mycaredoctor_india.dialog.TockenDialog;
import com.mycaredoctor_india.retrofit.RetrofitRestClient;
import com.mycaredoctor_india.retrofit.RetrofitRestClient_Encryption;
import com.mycaredoctor_india.util.AppUtils;
import com.mycaredoctor_india.util.MySharedPreferences;

import org.json.JSONException;
import org.json.JSONObject;

import java.net.SocketTimeoutException;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PrescriptionsActivity extends BaseActivity {

    @BindView(R.id.searchview)
    AppCompatEditText searchview;
    @BindView(R.id.lstPrescriptions)
    RecyclerView lstPrescriptions;
    @BindView(R.id.btnAdd)
    AppCompatImageView btnAdd;
    PrescripationDataAdapter adapter;
    @BindView(R.id.txt_header_title)
    AppCompatTextView txtHeaderTitle;
    @BindView(R.id.swipeRefreshLayout)
    SwipeRefreshLayout swipeRefreshLayout;
    TockenDialog dialog;
    @BindView(R.id.txt_no_data)
    AppCompatTextView txtNoData;
    @BindView(R.id.txtTryAgain)
    AppCompatTextView txtTryAgain;
    List<PrescripationDateModel.Datum> prescriptionResponseList;
    List<CategoryList> categoryLists;
    PrescriptionDateDetailAdapter prescriptionDateDetailAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_prescriptions);
        ButterKnife.bind(this);
        initView();
        PrescriptionList_Api();
    }

    private void initView() {
        txtHeaderTitle.setText(R.string.prescriptions);
        dialog = new TockenDialog(this);
        swipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                txtNoData.setVisibility(View.GONE);
                txtTryAgain.setVisibility(View.GONE);
                searchview.setText("");
                setRecyclerViewData();
                swipeRefreshLayout.setRefreshing(false);
                PrescriptionList_Api();
            }
        });
    }


    /*
     * for prescription List api
     * */

    private void PrescriptionList_Api() {
        showProgressDialog(getActivity());
        txtNoData.setVisibility(View.GONE);
        txtTryAgain.setVisibility(View.GONE);
        JSONObject params = new JSONObject();
        try {
            if (MySharedPreferences.getMySharedPreferences().getAccositedType().equalsIgnoreCase("Hospital"))
                params.put("hospital_id", String.valueOf(MySharedPreferences.getMySharedPreferences().getHospitalId()));
            params.put("user_id", "" + MySharedPreferences.getMySharedPreferences().getDoctorID());
            params.put("user_device_id", MySharedPreferences.getMySharedPreferences().getDeviceId());
            params.put("access_token", MySharedPreferences.getMySharedPreferences().getAccessToken());
        } catch (JSONException e) {
            e.printStackTrace();
        }
        Log.e("PrescriptionList --->", params.toString());

        JsonParser jsonParser = new JsonParser();
        JsonObject object = (JsonObject) jsonParser.parse(params.toString());

        Call<PrescripationDateModel> call;
        call = RetrofitRestClient_Encryption.getInstance().prescripation_data(object);
        if (call == null) return;

        call.enqueue(new Callback<PrescripationDateModel>() {
            @Override
            public void onResponse(@NonNull Call<PrescripationDateModel> call, @NonNull Response<PrescripationDateModel> response) {
                hideProgressDialog();
                final PrescripationDateModel workStartDayResponse;
                if (response.isSuccessful()) {
                    workStartDayResponse = response.body();
                    if (workStartDayResponse != null) {
                        if (Objects.requireNonNull(workStartDayResponse).getCode() == 200) {
                            prescriptionResponseList = workStartDayResponse.getData();
                            setRecyclerViewData();
                        } else {
                            //showSnackBar(getApplicationContext(), workStartDayResponse.getMessage());
                            swipeRefreshLayout.setVisibility(View.GONE);
                            txtNoData.setText(workStartDayResponse.getMessage());
                            txtNoData.setVisibility(View.VISIBLE);
                        }
                    } else {
                        showSnackBar(getApplicationContext(), getString(R.string.something_went_wrong));
                    }
                } else {
                    showSnackBar(getApplicationContext(), response.message());
                }
            }

            @Override
            public void onFailure(@NonNull Call<PrescripationDateModel> call, @NonNull Throwable t) {
                hideProgressDialog();
                if (t instanceof SocketTimeoutException) {
                    showSnackBar(getApplicationContext(), getString(R.string.connection_timeout));
                } else {
                    t.printStackTrace();
                    showSnackBar(getApplicationContext(), getString(R.string.something_went_wrong));
                }
            }
        });
    }

    //set data for recycleview
    public void setRecyclerViewData() {
        lstPrescriptions.setLayoutManager(new LinearLayoutManager(getApplicationContext()));
        prescriptionDateDetailAdapter = new PrescriptionDateDetailAdapter(getApplicationContext(), prescriptionResponseList);
        lstPrescriptions.setAdapter(prescriptionDateDetailAdapter);

    }

    //click
    @OnClick({R.id.ivBackArrow, R.id.ivRight, R.id.btnAdd, R.id.txtTryAgain})
    public void onViewClicked(View view) {
        switch (view.getId()) {
            case R.id.ivBackArrow:
                finish();
                AppUtils.finishFromLeftToRight(PrescriptionsActivity.this);
                break;
            case R.id.ivRight:
                dialog.show();
                break;
            case R.id.btnAdd:
                startActivity(new Intent(PrescriptionsActivity.this, SelectPatientActivity.class)
                        .putExtra("ADDPRE", "PRE_LIST"));
                AppUtils.startFromRightToLeft(PrescriptionsActivity.this);
                break;
            case R.id.txtTryAgain:
                PrescriptionList_Api();
                break;

        }
    }

}
