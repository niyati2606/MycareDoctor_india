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
import com.mycaredoctor_india.model.AddPrescriptionResponse.AddPrescriptionModel;
import com.mycaredoctor_india.model.PharmacyResponse.PharmacyList;
import com.mycaredoctor_india.model.PharmacyResponse.PharmacyResponse;
import com.mycaredoctor_india.R;
import com.mycaredoctor_india.adaptor.SelectPharmacyAdapter;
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

public class SelectPharmacyActivity extends BaseActivity implements OnRadioBtnSelect {
    @BindView(R.id.searchview)
    AppCompatEditText searchview;
    @BindView(R.id.lstPharmacy)
    RecyclerView lstPharmacy;
    @BindView(R.id.btnSubmit)
    AppCompatTextView btnSubmit;
    @BindView(R.id.swipeRefreshLayout)
    SwipeRefreshLayout swipeRefreshLayout;
    public SelectPharmacyAdapter adapter;
    public ArrayList<PharmacyList> list = new ArrayList<>();
    @BindView(R.id.txt_header_title)
    AppCompatTextView txtHeaderTitle;
    Long pharmacy_id, patient_id;
    public String drugName, startDate, endDate, drugDosage, instruction, notes;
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
    LinearLayoutManager linearLayoutManager;
    private EndlessRecyclerOnScrollListener endlessRecyclerOnScrollListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_select_pharmacy);
        ButterKnife.bind(this);
        initView();
    }
//initialize
    private void initView() {
        txtHeaderTitle.setText(R.string.select_Pharmacy);
        dialog = new TockenDialog(this);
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
            patient_id = intent.getLongExtra("PATIENTID", 0);
        }
        list.clear();
        setRecyclerView();
        pharmacylistAPI(currentPage);

        swipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                searchview.setText("");
                list.clear();
                setRecyclerView();
                AppUtils.hideSoftKeyboard(SelectPharmacyActivity.this);
                swipeRefreshLayout.setRefreshing(false);
                pharmacylistAPI(currentPage);
            }
        });

        imgSearch.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (TextUtils.isEmpty(Objects.requireNonNull(searchview.getText()).toString())) {
                    searchview.requestFocus();
                    showSnackBar(SelectPharmacyActivity.this, "Please write pharmacy name first!");
                } else {
                    list.clear();
                    setRecyclerView();
                    AppUtils.hideSoftKeyboard(SelectPharmacyActivity.this);
                    searchPharmacyAPI(currentPage);
                }
            }
        });

        searchview.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                    list.clear();
                    setRecyclerView();
                    AppUtils.hideSoftKeyboard(SelectPharmacyActivity.this);
                    searchPharmacyAPI(currentPage);
                    return true;
                }
                return false;
            }
        });

    }

    //Setting recycler view
    private void setRecyclerView() {
        lstPharmacy.setHasFixedSize(true);
        adapter = new SelectPharmacyAdapter(getActivity(), list,SelectPharmacyActivity.this);
        linearLayoutManager = new LinearLayoutManager(getActivity(), LinearLayoutManager.VERTICAL, false);
        lstPharmacy.setLayoutManager(linearLayoutManager);//Linear Items
        lstPharmacy.setItemAnimator(new DefaultItemAnimator());
        lstPharmacy.setAdapter(adapter);
        endlessRecyclerOnScrollListener = new EndlessRecyclerOnScrollListener(linearLayoutManager) {
            @Override
            public void onLoadMore(int current_page) {
                pharmacylistAPI(current_page);
            }
        };
        lstPharmacy.addOnScrollListener(endlessRecyclerOnScrollListener);

    }

    //search pha
    private void searchPharmacyAPI(final int page) {
        if (AppUtils.isConnectedToInternet(getActivity())) {
            if (page == 1) {
                mainProgress.setVisibility(View.VISIBLE);
            }
            txtNoData.setVisibility(View.GONE);
            txtTryAgain.setVisibility(View.GONE);
            HashMap<String, String> params = new HashMap<>();
            params.put("user_id", String.valueOf(patient_id));
            params.put("user_device_id", MySharedPreferences.getMySharedPreferences().getDeviceId());
            params.put("access_token", MySharedPreferences.getMySharedPreferences().getAccessToken());
            params.put("pharmacy_search", AppUtils.getText(searchview));
            params.put("page", String.valueOf(page));
            Call<PharmacyResponse> call;
            call = RetrofitRestClient.getInstance().getPharmacyList_Api(params);
            if (call == null) return;
            call.enqueue(new Callback<PharmacyResponse>() {
                @Override
                public void onResponse(@NonNull Call<PharmacyResponse> call, @NonNull Response<PharmacyResponse> response) {
                    mainProgress.setVisibility(View.GONE);
                    PharmacyResponse listResponse;
                    if (response.isSuccessful()) {
                        listResponse = response.body();
                        if (Objects.requireNonNull(listResponse).getCode() == 200) {
                            lstPharmacy.setVisibility(View.VISIBLE);
                            TOTAL_PAGES = listResponse.getTotalpage();
                            adapter.getList().addAll(listResponse.getData());
                            adapter.notifyDataSetChanged();
                        }
                        else if (Objects.requireNonNull(listResponse).getCode() == 999) {
                            Toast.makeText(getActivity(), getResources().getString(R.string.unauthorize_attempt), Toast.LENGTH_LONG).show();
                            logout();
                        }

                        else if (Objects.requireNonNull(listResponse).getCode() == 301) {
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
                public void onFailure(@NonNull Call<PharmacyResponse> call, @NonNull Throwable t) {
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
     * for Pharmacy List api
     * */
    private void pharmacylistAPI(final int page) {
        if (AppUtils.isConnectedToInternet(getActivity())) {
            if (page == 1) {
                mainProgress.setVisibility(View.VISIBLE);
            }
            txtNoData.setVisibility(View.GONE);
            txtTryAgain.setVisibility(View.GONE);
            HashMap<String, String> params = new HashMap<>();
            params.put("user_id", String.valueOf(patient_id));
            params.put("user_device_id", MySharedPreferences.getMySharedPreferences().getDeviceId());
            params.put("access_token", MySharedPreferences.getMySharedPreferences().getAccessToken());
            params.put("page", String.valueOf(page));

            Call<PharmacyResponse> call;
            call = RetrofitRestClient.getInstance().getPharmacyList_Api(params);

            if (call == null) return;

            call.enqueue(new Callback<PharmacyResponse>() {
                @Override
                public void onResponse(@NonNull Call<PharmacyResponse> call, @NonNull Response<PharmacyResponse> response) {
                    mainProgress.setVisibility(View.GONE);
                    PharmacyResponse listResponse;
                    if (response.isSuccessful()) {
                        listResponse = response.body();
                        if (Objects.requireNonNull(listResponse).getCode() == 200) {
                            lstPharmacy.setVisibility(View.VISIBLE);
                            TOTAL_PAGES = listResponse.getTotalpage();
                            adapter.getList().addAll(listResponse.getData());
                            adapter.notifyDataSetChanged();

                        }
                        else if (Objects.requireNonNull(listResponse).getCode() == 999) {
                            Toast.makeText(getActivity(), getResources().getString(R.string.unauthorize_attempt), Toast.LENGTH_LONG).show();
                            logout();
                        }
                        else {
                            lstPharmacy.setVisibility(View.GONE);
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
                public void onFailure(@NonNull Call<PharmacyResponse> call, @NonNull Throwable t) {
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
    @OnClick({R.id.ivBackArrow, R.id.ivRight, R.id.btnSubmit})
    public void onViewClicked(View view) {
        switch (view.getId()) {
            case R.id.ivBackArrow:
                finish();
                AppUtils.finishFromLeftToRight(SelectPharmacyActivity.this);
                break;
            case R.id.ivRight:
                dialog.show();
                break;
            case R.id.btnSubmit:
                if (pharmacy_id != null) {
          //          writePrescriptionAPI();
                } else {
                    showSnackBar(this, getResources().getString(R.string.please_select_pharmacy));
                }

                break;
        }
    }


    /*
     * for Pharmacy List api
     * */
   /* private void writePrescriptionAPI() {
        if (AppUtils.isConnectedToInternet(getActivity())) {
            showProgressDialog(SelectPharmacyActivity.this);
            HashMap<String, String> params = new HashMap<>();
            params.put("physician_user_id", String.valueOf(MySharedPreferences.getMySharedPreferences().getDoctorID()));
            params.put("patient_user_id", String.valueOf(patient_id));
            params.put("drug_name", drugName);
            params.put("instruction", instruction);
            params.put("physician_notes", notes);
            params.put("preferred_pharmacy", String.valueOf(pharmacy_id));
            params.put("user_device_id", MySharedPreferences.getMySharedPreferences().getDeviceId());
            params.put("access_token", MySharedPreferences.getMySharedPreferences().getAccessToken());
            params.put("dosage", drugDosage);
            params.put("start_date", startDate);
            params.put("expire_date", endDate);

            Call<AddPrescriptionModel> call;
            call = RetrofitRestClient.getInstance().add_prescription_Api(params);

            if (call == null) return;

            call.enqueue(new Callback<AddPrescriptionModel>() {
                @Override
                public void onResponse(@NonNull Call<AddPrescriptionModel> call, @NonNull Response<AddPrescriptionModel> response) {
                    hideProgressDialog();
                    AddPrescriptionModel prescriptionModel;
                    if (response.isSuccessful()) {
                        prescriptionModel = response.body();
                        if (Objects.requireNonNull(prescriptionModel).getCode() == 200) {
                            Toast.makeText(SelectPharmacyActivity.this, prescriptionModel.getMessage(), Toast.LENGTH_SHORT).show();
                            startActivity(new Intent(SelectPharmacyActivity.this, DashBoardActivity.class));
                            AppUtils.finishFromLeftToRight(SelectPharmacyActivity.this);
                            finish();

                        }
                        else if (Objects.requireNonNull(prescriptionModel).getCode() == 999) {
                            Toast.makeText(getActivity(), getResources().getString(R.string.unauthorize_attempt), Toast.LENGTH_LONG).show();
                            logout();
                        }
                        else {
                            showSnackBar(getActivity(), prescriptionModel.getMessage());
                        }

                    } else {
                        showSnackBar(getActivity(), response.message());
                    }
                }

                @Override
                public void onFailure(@NonNull Call<AddPrescriptionModel> call, @NonNull Throwable t) {
                    hideProgressDialog();
                    getMethodFailure(t);
                }
            });

        } else {
            showSnackBar(getActivity(), getString(R.string.please_check_your_network));
        }
    }
*/    @Override
    public void onClick_Radio(int pos) {
        pharmacy_id = Long.valueOf(list.get(pos).getId());
    }

    @OnClick(R.id.txtTryAgain)
    public void onViewClicked() {
        list.clear();
        setRecyclerView();
        pharmacylistAPI(currentPage);
    }

}
