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
import androidx.recyclerview.widget.DefaultItemAnimator;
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
import com.mycaredoctor_india.model.AcceptPatientResponse;
import com.mycaredoctor_india.R;
import com.mycaredoctor_india.adaptor.SelectPatientAdapter;
import com.mycaredoctor_india.dialog.TockenDialog;
import com.mycaredoctor_india.onclick_listener.OnRadioBtnSelect;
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

public class SelectPatientActivity extends BaseActivity implements OnRadioBtnSelect {

    @BindView(R.id.txt_header_title)
    AppCompatTextView txtHeaderTitle;
    @BindView(R.id.ivRight)
    AppCompatImageView ivRight;
    @BindView(R.id.searchview)
    AppCompatEditText searchview;
    @BindView(R.id.lstPatient)
    RecyclerView lstPatient;
    @BindView(R.id.swipeRefreshLayout)
    SwipeRefreshLayout swipeRefreshLayout;
    public SelectPatientAdapter adapter;
    public ArrayList<AcceptPatientResponse.Datum> list = new ArrayList<>();
    TockenDialog dialog;
    public String patient_id;
    public String drugName, startDate, endDate, drugDosage, instruction, notes;
    @BindView(R.id.txt_no_data)
    AppCompatTextView txtNoData;
    @BindView(R.id.txtTryAgain)
    AppCompatTextView txtTryAgain;
    @BindView(R.id.main_progress)
    ProgressBar mainProgress;
    @BindView(R.id.img_search)
    AppCompatImageView imgSearch;
    @BindView(R.id.btn_select_Pharmacy)
    AppCompatTextView btnSubmit;

    private int TOTAL_PAGES;
    private static final int PAGE_START = 1;
    private int currentPage = PAGE_START;
    LinearLayoutManager linearLayoutManager;
    private EndlessRecyclerOnScrollListener endlessRecyclerOnScrollListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_select_patient);
        ButterKnife.bind(this);
        initView();
    }

    private void initView() {
        dialog = new TockenDialog(this);
        txtHeaderTitle.setText(R.string.select_Patient);
        txtNoData.setVisibility(View.GONE);
        txtTryAgain.setVisibility(View.GONE);

        Intent intent = getIntent();
        if (intent != null) {
            drugName = intent.getStringExtra("DRUG_NAME");
            startDate = intent.getStringExtra("START_DATE");
            endDate = intent.getStringExtra("END_DATE");
            drugDosage = intent.getStringExtra("DRUG_DOSAGE");
            instruction = intent.getStringExtra("INSTRUCTION");
            notes = intent.getStringExtra("NOTES");

        }
        list.clear();
        setRecyclerView();
        patientlistAPI(currentPage);

        imgSearch.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (TextUtils.isEmpty(Objects.requireNonNull(searchview.getText()).toString())) {
                    searchview.requestFocus();
                    showSnackBar(SelectPatientActivity.this, "Please write patient name first!");
                    //btnSubmit.setVisibility(View.GONE);
                } else {
                    list.clear();
                    setRecyclerView();
                    AppUtils.hideSoftKeyboard(SelectPatientActivity.this);
                    btnSubmit.setVisibility(View.GONE);
                    searchPatientAPI(currentPage);
                }
            }
        });

        searchview.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                    list.clear();
                    setRecyclerView();
                    AppUtils.hideSoftKeyboard(SelectPatientActivity.this);
                    searchPatientAPI(currentPage);
                    return true;
                }
                return false;
            }
        });


        swipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                txtNoData.setVisibility(View.GONE);
                txtTryAgain.setVisibility(View.GONE);
                list.clear();
                setRecyclerView();
                swipeRefreshLayout.setRefreshing(false);
                patientlistAPI(currentPage);
            }
        });
    }


    //Setting recycler view
    private void setRecyclerView() {
        lstPatient.setHasFixedSize(true);
        adapter = new SelectPatientAdapter(SelectPatientActivity.this, list, SelectPatientActivity.this);
        linearLayoutManager = new LinearLayoutManager(getActivity(), LinearLayoutManager.VERTICAL, false);
        lstPatient.setLayoutManager(linearLayoutManager);//Linear Items
        lstPatient.setItemAnimator(new DefaultItemAnimator());
        lstPatient.setAdapter(adapter);
        endlessRecyclerOnScrollListener = new EndlessRecyclerOnScrollListener(linearLayoutManager) {
            @Override
            public void onLoadMore(int current_page) {
                patientlistAPI(current_page);
            }
        };
        lstPatient.addOnScrollListener(endlessRecyclerOnScrollListener);
    }

    //click
    @OnClick({R.id.ivBackArrow, R.id.ivRight, R.id.btn_select_Pharmacy, R.id.txtTryAgain})
    public void onViewClicked(View view) {
        switch (view.getId()) {
            case R.id.ivBackArrow:
                finish();
                AppUtils.finishFromLeftToRight(this);
                break;
            case R.id.ivRight:
                dialog.show();
                break;
            case R.id.btn_select_Pharmacy:
                if (patient_id != null) {
                    Intent intent = new Intent(SelectPatientActivity.this, UploadActivity.class);
                    intent.putExtra("PATIENTID", patient_id);
                    startActivity(intent);
                    AppUtils.startFromRightToLeft(SelectPatientActivity.this);
                } else {
                    showSnackBar(this, getResources().getString(R.string.please_select_patient));
                }

                break;
            case R.id.txtTryAgain:
                list.clear();
                setRecyclerView();
                patientlistAPI(currentPage);
                break;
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

    /*
     * for patient List api
     * */
    private void patientlistAPI(final int page) {
        if (AppUtils.isConnectedToInternet(getActivity())) {
            if (page == 1) {
                mainProgress.setVisibility(View.VISIBLE);
            }
            txtNoData.setVisibility(View.GONE);
            txtTryAgain.setVisibility(View.GONE);
            JSONObject params = new JSONObject();
            try {
                params.put("hospital_id", "" + MySharedPreferences.getMySharedPreferences().getHospitalId());
                params.put("doctor_userid", String.valueOf(MySharedPreferences.getMySharedPreferences().getDoctorID()));
                params.put("device_user_id", MySharedPreferences.getMySharedPreferences().getDeviceId());
                params.put("access_token", MySharedPreferences.getMySharedPreferences().getAccessToken());
                params.put("page", String.valueOf(page));

            } catch (JSONException e) {
                e.printStackTrace();
            }
            Log.e("AcceptPatient --->", params.toString());

            JsonParser jsonParser = new JsonParser();
            JsonObject object = (JsonObject) jsonParser.parse(params.toString());

            Call<AcceptPatientResponse> call;
            call = RetrofitRestClient_Encryption.getInstance().getacceptpatientlist(object);
            if (call == null) return;

            call.enqueue(new Callback<AcceptPatientResponse>() {
                @Override
                public void onResponse(@NonNull Call<AcceptPatientResponse> call, @NonNull Response<AcceptPatientResponse> response) {
                    mainProgress.setVisibility(View.GONE);
                    AcceptPatientResponse listResponse;
                    if (response.isSuccessful()) {
                        listResponse = response.body();
                        if (Objects.requireNonNull(listResponse).getCode() == 200) {

                            lstPatient.setVisibility(View.VISIBLE);
                            TOTAL_PAGES = listResponse.getTotalpage();
                            adapter.getList().addAll(listResponse.getData());
                            adapter.notifyDataSetChanged();

                        } else if (Objects.requireNonNull(listResponse).getCode() == 999) {
                            Toast.makeText(getActivity(), getResources().getString(R.string.unauthorize_attempt), Toast.LENGTH_LONG).show();
                            logout();
                        } else if (Objects.requireNonNull(listResponse).getCode() == 301) {
                            if (page > TOTAL_PAGES && TOTAL_PAGES != 0) {
                                txtNoData.setVisibility(View.GONE);
                            }
                            endlessRecyclerOnScrollListener.previousState();
                            adapter.showLoadMore(false);

                        } else {
                            txtNoData.setVisibility(View.VISIBLE);
                            txtNoData.setVisibility(View.VISIBLE);
                            if (page > TOTAL_PAGES && TOTAL_PAGES != 0) {
                                txtNoData.setVisibility(View.GONE);
                            }
                            endlessRecyclerOnScrollListener.previousState();
                            adapter.showLoadMore(false);
                        }

                    } else {
                        showSnackBar(getActivity(), response.message());
                        endlessRecyclerOnScrollListener.previousState();
                    }
                }

                @Override
                public void onFailure(@NonNull Call<AcceptPatientResponse> call, @NonNull Throwable t) {
                    adapter.showLoadMore(false);
                    endlessRecyclerOnScrollListener.previousState();
                    mainProgress.setVisibility(View.GONE);
                    getMethodFailure(t);
                }
            });

        } else {
            mainProgress.setVisibility(View.GONE);
            adapter.showLoadMore(false);
            endlessRecyclerOnScrollListener.previousState();
            txtNoData.setVisibility(View.VISIBLE);
            txtNoData.setText(getResources().getString(R.string.please_check_your_network));
            txtTryAgain.setVisibility(View.VISIBLE);
        }
    }

    /*
     * for search patient api
     * */
    private void searchPatientAPI(final int page) {
        if (AppUtils.isConnectedToInternet(getActivity())) {
            if (page == 1) {
                mainProgress.setVisibility(View.VISIBLE);
            }
            txtNoData.setVisibility(View.GONE);
            txtTryAgain.setVisibility(View.GONE);
            JSONObject params = new JSONObject();
            try {
                params.put("hospital_id", "" + MySharedPreferences.getMySharedPreferences().getHospitalId());
                params.put("doctor_userid", String.valueOf(MySharedPreferences.getMySharedPreferences().getDoctorID()));
                params.put("device_user_id", MySharedPreferences.getMySharedPreferences().getDeviceId());
                params.put("access_token", MySharedPreferences.getMySharedPreferences().getAccessToken());
                params.put("patient_search", AppUtils.getText(searchview));
                params.put("page", String.valueOf(page));
            } catch (JSONException e) {
                e.printStackTrace();
            }
            Log.e("AcceptPatient --->", params.toString());

            JsonParser jsonParser = new JsonParser();
            JsonObject object = (JsonObject) jsonParser.parse(params.toString());

            Call<AcceptPatientResponse> call;
            call = RetrofitRestClient_Encryption.getInstance().getacceptpatientlist(object);
            if (call == null) return;


            call.enqueue(new Callback<AcceptPatientResponse>() {
                @Override
                public void onResponse(@NonNull Call<AcceptPatientResponse> call, @NonNull Response<AcceptPatientResponse> response) {
                    mainProgress.setVisibility(View.GONE);
                    AcceptPatientResponse listResponse;
                    if (response.isSuccessful()) {
                        listResponse = response.body();
                        if (Objects.requireNonNull(listResponse).getCode() == 200) {
                            lstPatient.setVisibility(View.VISIBLE);
                            btnSubmit.setVisibility(View.VISIBLE);
                            TOTAL_PAGES = listResponse.getTotalpage();
                            adapter.getList().addAll(listResponse.getData());
                            adapter.notifyDataSetChanged();
                        } else if (Objects.requireNonNull(listResponse).getCode() == 999) {
                            Toast.makeText(getActivity(), getResources().getString(R.string.unauthorize_attempt), Toast.LENGTH_LONG).show();
                            logout();
                        } else if (Objects.requireNonNull(listResponse).getCode() == 301) {
                            if (page > TOTAL_PAGES && TOTAL_PAGES != 0) {
                                txtNoData.setVisibility(View.GONE);
                            }
                            endlessRecyclerOnScrollListener.previousState();
                            adapter.showLoadMore(false);
                        } else {
                            txtNoData.setVisibility(View.VISIBLE);
                            txtNoData.setText(listResponse.getMessage());
                            if (page > TOTAL_PAGES && TOTAL_PAGES != 0) {
                                txtNoData.setVisibility(View.GONE);
                            }
                            endlessRecyclerOnScrollListener.previousState();
                            adapter.showLoadMore(false);
                        }

                    } else {
                        showSnackBar(getActivity(), response.message());
                        endlessRecyclerOnScrollListener.previousState();
                    }
                }

                @Override
                public void onFailure(@NonNull Call<AcceptPatientResponse> call, @NonNull Throwable t) {
                    adapter.showLoadMore(false);
                    endlessRecyclerOnScrollListener.previousState();
                    mainProgress.setVisibility(View.GONE);
                    getMethodFailure(t);
                }
            });

        } else {
            mainProgress.setVisibility(View.GONE);
            adapter.showLoadMore(false);
            endlessRecyclerOnScrollListener.previousState();
            txtNoData.setVisibility(View.VISIBLE);
            txtNoData.setText(getResources().getString(R.string.please_check_your_network));
            txtTryAgain.setVisibility(View.VISIBLE);
        }
    }


    @Override
    public void onClick_Radio(int pos) {
        patient_id = String.valueOf(list.get(pos).getPatientId());
    }

}
