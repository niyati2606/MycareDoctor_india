package com.mycaredoctor_india.activity;

import android.accounts.AuthenticatorException;
import android.accounts.NetworkErrorException;
import android.content.Intent;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.appcompat.widget.Toolbar;
import android.util.Log;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.Toast;

import com.mycaredoctor_india.R;
import com.mycaredoctor_india.adaptor.SelectHospitalAdaptor;
import com.mycaredoctor_india.dialog.TockenDialog;
import com.mycaredoctor_india.model.HospitalResponsde;
import com.mycaredoctor_india.model.Hospital_ListResponse;
import com.mycaredoctor_india.onclick_listener.OnRadioBtnSelect;
import com.mycaredoctor_india.retrofit.RetrofitRestClient;
import com.mycaredoctor_india.util.AppUtils;
import com.mycaredoctor_india.util.MySharedPreferences;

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

public class SelectHospitalActivity extends BaseActivity implements OnRadioBtnSelect {

    @BindView(R.id.ivBackArrow)
    AppCompatImageView ivBackArrow;
    @BindView(R.id.txt_header_title)
    AppCompatTextView txtHeaderTitle;
    @BindView(R.id.ivRight)
    AppCompatImageView ivRight;
    @BindView(R.id.rl_header)
    LinearLayout rlHeader;
    @BindView(R.id.toolbar)
    Toolbar toolbar;
    @BindView(R.id.rec_hospital)
    RecyclerView recHospital;
    @BindView(R.id.txt_no_data)
    AppCompatTextView txtNoData;
    @BindView(R.id.txtTryAgain)
    AppCompatTextView txtTryAgain;
    boolean backarrow;
    ArrayList<Hospital_ListResponse.Datum> hospitalLists = new ArrayList<>();
    TockenDialog dialog;
    @BindView(R.id.btsubmit)
    AppCompatButton btsubmit;
    String hospital_id, hospital_name;

    SelectHospitalAdaptor selectHospitalAdaptor;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_select_hospital);
        ButterKnife.bind(this);
        initview();


    }

    private void initview() {
        dialog = new TockenDialog(this);
        //check the back arrow possibility with boolean true or false
        backarrow = getIntent().getBooleanExtra("BackArrow", false);
        if (backarrow == true)
            ivBackArrow.setVisibility(View.VISIBLE);
        else
            ivBackArrow.setVisibility(View.INVISIBLE);

        txtHeaderTitle.setText(getString(R.string.select_Hospital));
        hospitalApi();
    }

    /*show the ic_hospital.png list from which we select
                ic_hospital.png in which we want to consult*/
    private void hospitalApi() {
        if (AppUtils.isConnectedToInternet(getActivity())) {
            showProgressDialog(getActivity());
            HashMap<String, String> params = new HashMap<>();
            params.put("user_device_id", MySharedPreferences.getMySharedPreferences().getDeviceId());
            params.put("user_id", "" + MySharedPreferences.getMySharedPreferences().getDoctorID());

            Call<Hospital_ListResponse> call;
            call = RetrofitRestClient.getInstance().get_Hospital_listApi(params);
            if (call == null) return;
            call.enqueue(new Callback<Hospital_ListResponse>() {
                @Override
                public void onResponse(@NonNull Call<Hospital_ListResponse> call, @NonNull Response<Hospital_ListResponse> response) {
                    hideProgressDialog();
                    Hospital_ListResponse hospital_listResponse;
                    if (response.isSuccessful()) {
                        hospitalLists.clear();
                        hospital_listResponse = response.body();
                        if (Objects.requireNonNull(hospital_listResponse).getCode() == 200) {
                            hospitalLists.addAll(hospital_listResponse.getData());
                            recHospital.setLayoutManager(new LinearLayoutManager(SelectHospitalActivity.this));
                            recHospital.setAdapter(new SelectHospitalAdaptor(SelectHospitalActivity.this, hospitalLists, SelectHospitalActivity.this));
                        } else if (Objects.requireNonNull(hospital_listResponse).getCode() == 999) {
                            Toast.makeText(getActivity(), getResources().getString(R.string.unauthorize_attempt), Toast.LENGTH_LONG).show();
                            logout();
                        } else {
                            recHospital.setVisibility(View.GONE);
                            txtNoData.setText(hospital_listResponse.getMessage());
                            txtNoData.setVisibility(View.VISIBLE);
                        }

                    } else {
                        showSnackBar(getActivity(), response.message());
                    }
                }

                @Override
                public void onFailure(@NonNull Call<Hospital_ListResponse> call, @NonNull Throwable t) {
                    hideProgressDialog();
                    getMethodFailure(t);
                }
            });

        } else {
            showSnackBar(getActivity(), getString(R.string.please_check_your_network));
        }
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

    @OnClick({R.id.ivRight, R.id.ivBackArrow, R.id.btsubmit})
    public void onViewClicked(View view) {
        switch (view.getId()) {
            case R.id.ivRight:
                dialog.show();
                break;
            case R.id.ivBackArrow:
                finish();
                break;
            case R.id.btsubmit:
                if (hospital_id != null) {
                    selectHospital();
                } else
                    Toast.makeText(getActivity(), "Please Select at least one Hospital", Toast.LENGTH_SHORT).show();

                break;
        }
    }

    private void selectHospital() {
        if (AppUtils.isConnectedToInternet(getActivity())) {
            showProgressDialog(getActivity());
            HashMap<String, String> params = new HashMap<>();
            params.put("user_id", "" + MySharedPreferences.getMySharedPreferences().getDoctorID());
            params.put("access_token", MySharedPreferences.getMySharedPreferences().getAccessToken());
            params.put("user_device_id", MySharedPreferences.getMySharedPreferences().getDeviceId());
            params.put("hospital_id", hospital_id);
            Call<HospitalResponsde> call;
            call = RetrofitRestClient.getInstance().getHospital(params);

            if (call == null) return;

            call.enqueue(new Callback<HospitalResponsde>() {
                @Override
                public void onResponse(@NonNull Call<HospitalResponsde> call, @NonNull Response<HospitalResponsde> response) {
                    hideProgressDialog();
                    HospitalResponsde generalResponse;
                    if (response.isSuccessful()) {
                        generalResponse = response.body();
                        if (Objects.requireNonNull(generalResponse).getCode() == 200) {
                            Toast.makeText(getActivity(), generalResponse.getMessage(), Toast.LENGTH_SHORT).show();
                            setHospitalData(generalResponse);
                            Intent intent = new Intent(getActivity(), DashBoardActivity.class);
                            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                            startActivity(intent);
                            finish();
                           /* startActivity(new Intent(getActivity(), DashBoardActivity.class));
                            getIntent().addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                            finish();*/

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
                public void onFailure(@NonNull Call<HospitalResponsde> call, @NonNull Throwable t) {
                    hideProgressDialog();
                    getMethodFailure(t);
                }
            });

        } else {
            showSnackBar(getActivity(), getString(R.string.please_check_your_network));
        }
    }


    private void setHospitalData(HospitalResponsde generalResponse) {
        MySharedPreferences mySharedPreferences = MySharedPreferences.getMySharedPreferences();
        mySharedPreferences.setHospitalId(generalResponse.getHospitalId());

    }

    /*  getting ic_hospital.png id from clicking
      radio button*/
    @Override
    public void onClick_Radio(int pos) {
        hospital_id = hospitalLists.get(pos).getId();
        hospital_name = hospitalLists.get(pos).getHospitalName();
        //  hospitalApi();
    }
}
