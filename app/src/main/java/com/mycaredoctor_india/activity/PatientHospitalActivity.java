package com.mycaredoctor_india.activity;

import android.accounts.AuthenticatorException;
import android.accounts.NetworkErrorException;
import android.content.Intent;
import androidx.annotation.NonNull;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import android.os.Bundle;
import androidx.appcompat.widget.AppCompatEditText;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.text.TextUtils;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.mycaredoctor_india.dialog.DoctorProfileDialog;
import com.mycaredoctor_india.model.PatientHospital_Resonse;
import com.mycaredoctor_india.R;
import com.mycaredoctor_india.adaptor.PatientHospitalAdaptor;
import com.mycaredoctor_india.dialog.TockenDialog;
import com.mycaredoctor_india.pagination.EndlessRecyclerOnScrollListener;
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

public class PatientHospitalActivity extends BaseActivity {

    @BindView(R.id.txt_header_title)
    AppCompatTextView txtHeaderTitle;
    @BindView(R.id.searchview)
    AppCompatEditText searchview;
    @BindView(R.id.lstPatient)
    RecyclerView lstPatient;
    @BindView(R.id.swipeRefreshLayout)
    SwipeRefreshLayout swipeRefreshLayout;
    TockenDialog dialog;
    public PatientHospitalAdaptor adapter;
    public ArrayList<PatientHospital_Resonse.Datum> list = new ArrayList<>();
    String getIntent;
    @BindView(R.id.txt_no_data)
    AppCompatTextView txtNoData;
    @BindView(R.id.txtTryAgain)
    AppCompatTextView txtTryAgain;
    @BindView(R.id.img_search)
    AppCompatImageView imgSearch;
    @BindView(R.id.main_progress)
    ProgressBar mainProgress;
    private int TOTAL_PAGES;
    private static final int PAGE_START = 1;
    private int currentPage = PAGE_START;
    String hospital_id;
    LinearLayoutManager linearLayoutManager;
    private EndlessRecyclerOnScrollListener endlessRecyclerOnScrollListener;
    DoctorProfileDialog doctorProfileDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_patients_docs);
        ButterKnife.bind(this);
        doctorProfileDialog = new DoctorProfileDialog(getActivity());
        initView();
    }

    //initialize
    private void initView() {
        Intent intent = getIntent();
        getIntent = intent.getStringExtra("SELECTPATIENT");
        hospital_id = intent.getStringExtra("HOSPITAL_ID");
        txtNoData.setVisibility(View.GONE);
        txtTryAgain.setVisibility(View.GONE);
        dialog = new TockenDialog(this);
        txtHeaderTitle.setText(R.string.select_Patient);

        list.clear();
        setRecyclerView();
        PatientHospital(currentPage);


        imgSearch.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (TextUtils.isEmpty(Objects.requireNonNull(searchview.getText()).toString())) {
                    searchview.requestFocus();
                    showSnackBar(PatientHospitalActivity.this, "Please write patient name first!");
                } else {
                    AppUtils.hideSoftKeyboard(PatientHospitalActivity.this);
                    list.clear();
                    setRecyclerView();
                    searchPatientAPI(currentPage);
                }
            }
        });

        searchview.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                    AppUtils.hideSoftKeyboard(PatientHospitalActivity.this);
                    list.clear();
                    setRecyclerView();
                    searchPatientAPI(currentPage);
                    return true;
                }
                return false;
            }
        });

        //swipe
        swipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                txtNoData.setVisibility(View.GONE);
                txtTryAgain.setVisibility(View.GONE);
                searchview.setText("");
                list.clear();
                setRecyclerView();
                swipeRefreshLayout.setRefreshing(false);
                PatientHospital(currentPage);
            }
        });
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

    //ic_hospital.png patient api
    private void PatientHospital(int page) {
        if (AppUtils.isConnectedToInternet(getActivity())) {
            if (page == 1) {
                mainProgress.setVisibility(View.VISIBLE);
            }
            txtNoData.setVisibility(View.GONE);
            txtTryAgain.setVisibility(View.GONE);
            HashMap<String, String> params = new HashMap<>();
            params.put("doctor_userid", String.valueOf(MySharedPreferences.getMySharedPreferences().getDoctorID()));
            params.put("device_user_id", MySharedPreferences.getMySharedPreferences().getDeviceId());
            params.put("access_token", MySharedPreferences.getMySharedPreferences().getAccessToken());
            params.put("hospital_id", "" + hospital_id);
            params.put("page", String.valueOf(page));
            Call<PatientHospital_Resonse> call;
            call = RetrofitRestClient.getInstance().getPatient_Hospital(params);

            if (call == null) return;

            call.enqueue(new Callback<PatientHospital_Resonse>() {
                @Override
                public void onResponse(@NonNull Call<PatientHospital_Resonse> call, @NonNull Response<PatientHospital_Resonse> response) {
                    mainProgress.setVisibility(View.GONE);
                    PatientHospital_Resonse listResponse;
                    if (response.isSuccessful()) {
                        listResponse = response.body();
                        if (Objects.requireNonNull(listResponse).getCode() == 200) {

                            lstPatient.setVisibility(View.VISIBLE);
                            TOTAL_PAGES = listResponse.getTotalpage();
                            adapter.getList().addAll(listResponse.getData());
                            adapter.notifyDataSetChanged();

                            adapter.setOnItemClickLister(new PatientHospitalAdaptor.OnItemClickLister() {
                                @Override
                                public void itemClicked(View view, int position) {
                                    startActivity(new Intent(PatientHospitalActivity.this, PatientDetailActivity.class)
                                            .putExtra("NAME", list.get(position).getName()).putExtra("EMAIL", list.get(position).getEmail())
                                            .putExtra("MOBILE", list.get(position).getMobile()).putExtra("IMAGE", list.get(position).getImage()));
                                    AppUtils.startFromRightToLeft(PatientHospitalActivity.this);

                                }
                            });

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
                public void onFailure(@NonNull Call<PatientHospital_Resonse> call, @NonNull Throwable t) {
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

    //Setting recycler view
    private void setRecyclerView() {
        lstPatient.setHasFixedSize(true);
        adapter = new PatientHospitalAdaptor(PatientHospitalActivity.this, list,PatientHospitalActivity.this);
        linearLayoutManager = new LinearLayoutManager(getActivity(), LinearLayoutManager.VERTICAL, false);
        lstPatient.setLayoutManager(linearLayoutManager);//Linear Items
        lstPatient.setItemAnimator(new DefaultItemAnimator());
        lstPatient.setAdapter(adapter);
        endlessRecyclerOnScrollListener = new EndlessRecyclerOnScrollListener(linearLayoutManager) {
            @Override
            public void onLoadMore(int current_page) {
                PatientHospital(current_page);
            }
        };
        lstPatient.addOnScrollListener(endlessRecyclerOnScrollListener);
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
            HashMap<String, String> params = new HashMap<>();
            params.put("doctor_userid", String.valueOf(MySharedPreferences.getMySharedPreferences().getDoctorID()));
            params.put("device_user_id", MySharedPreferences.getMySharedPreferences().getDeviceId());
            params.put("access_token", MySharedPreferences.getMySharedPreferences().getAccessToken());
            params.put("hospital_id", "" + hospital_id);
            params.put("patient_search", AppUtils.getText(searchview));
            params.put("page", String.valueOf(page));


            Call<PatientHospital_Resonse> call;
            call = RetrofitRestClient.getInstance().getPatient_Hospital(params);

            if (call == null) return;

            call.enqueue(new Callback<PatientHospital_Resonse>() {
                @Override
                public void onResponse(@NonNull Call<PatientHospital_Resonse> call, @NonNull Response<PatientHospital_Resonse> response) {
                    mainProgress.setVisibility(View.GONE);
                    PatientHospital_Resonse listResponse;
                    if (response.isSuccessful()) {
                        listResponse = response.body();
                        if (Objects.requireNonNull(listResponse).getCode() == 200) {

                            lstPatient.setVisibility(View.VISIBLE);
                            TOTAL_PAGES = listResponse.getTotalpage();
                            adapter.getList().addAll(listResponse.getData());
                            adapter.notifyDataSetChanged();

                            adapter.setOnItemClickLister(new PatientHospitalAdaptor.OnItemClickLister() {
                                @Override
                                public void itemClicked(View view, int position) {
                                    startActivity(new Intent(PatientHospitalActivity.this, PatientDetailActivity.class)
                                            .putExtra("NAME", list.get(position).getName()).putExtra("EMAIL", list.get(position).getEmail())
                                            .putExtra("MOBILE", list.get(position).getMobile()).putExtra("IMAGE", list.get(position).getImage()));
                                    AppUtils.startFromRightToLeft(PatientHospitalActivity.this);

                                }
                            });
                        }
                        else if (Objects.requireNonNull(listResponse).getCode() == 999) {
                            Toast.makeText(getActivity(), getResources().getString(R.string.unauthorize_attempt), Toast.LENGTH_LONG).show();
                            logout();
                        }
                        else {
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
                public void onFailure(@NonNull Call<PatientHospital_Resonse> call, @NonNull Throwable t) {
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
    @OnClick({R.id.ivBackArrow, R.id.ivRight})
    public void onViewClicked(View view) {
        switch (view.getId()) {
            case R.id.ivBackArrow:
                finish();
                AppUtils.finishFromLeftToRight(PatientHospitalActivity.this);
                break;
            case R.id.ivRight:
                dialog.show();
                break;
        }
    }

    //try again
    @OnClick(R.id.txtTryAgain)
    public void onViewClicked() {
        list.clear();
        setRecyclerView();
        PatientHospital(currentPage);
    }
}
