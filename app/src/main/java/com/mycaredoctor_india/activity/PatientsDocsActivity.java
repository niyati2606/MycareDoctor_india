package com.mycaredoctor_india.activity;

import android.accounts.AuthenticatorException;
import android.accounts.NetworkErrorException;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Build;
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

import com.bumptech.glide.Glide;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mycaredoctor_india.dialog.DoctorProfileDialog;
import com.mycaredoctor_india.model.AcceptPatientResponse;
import com.mycaredoctor_india.R;
import com.mycaredoctor_india.adaptor.PatientsDocsAdapter;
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

public class PatientsDocsActivity extends BaseActivity {

    @BindView(R.id.txt_header_title)
    AppCompatTextView txtHeaderTitle;
    @BindView(R.id.searchview)
    AppCompatEditText searchview;
    @BindView(R.id.lstPatient)
    RecyclerView lstPatient;
    @BindView(R.id.swipeRefreshLayout)
    SwipeRefreshLayout swipeRefreshLayout;
    TockenDialog dialog;
    public PatientsDocsAdapter adapter;
    public ArrayList<AcceptPatientResponse.Datum> list = new ArrayList<>();
    String getIntent;
    @BindView(R.id.txt_no_data)
    AppCompatTextView txtNoData;
    @BindView(R.id.txtTryAgain)
    AppCompatTextView txtTryAgain;
    @BindView(R.id.img_search)
    AppCompatImageView imgSearch;
    @BindView(R.id.main_progress)
    ProgressBar mainProgress;
    private int TOTAL_PAGES,hospital_id;
    private static final int PAGE_START = 1;
    private int currentPage = PAGE_START;
    LinearLayoutManager linearLayoutManager;
    private EndlessRecyclerOnScrollListener endlessRecyclerOnScrollListener;
    DoctorProfileDialog doctorProfileDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_patients_docs);
        ButterKnife.bind(this);
        doctorProfileDialog =new DoctorProfileDialog(getActivity());
                initView();
    }

    //initialize
    private void initView() {
        Intent intent = getIntent();
        getIntent = intent.getStringExtra("SELECTPATIENT");
        txtNoData.setVisibility(View.GONE);
        txtTryAgain.setVisibility(View.GONE);
        dialog = new TockenDialog(this);
        txtHeaderTitle.setText(R.string.select_Patient);

        list.clear();
        setRecyclerView();

        patientlistAPI(currentPage);

        imgSearch.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (TextUtils.isEmpty(Objects.requireNonNull(searchview.getText()).toString())) {
                    searchview.requestFocus();
                    showSnackBar(PatientsDocsActivity.this, "Please write patient name first!");
                } else {
                    AppUtils.hideSoftKeyboard(PatientsDocsActivity.this);
                    list.clear();
                    setRecyclerView();
                    searchPatientAPI(currentPage);
                }
            }
        });

        //searchview
        searchview.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                    AppUtils.hideSoftKeyboard(PatientsDocsActivity.this);
                    list.clear();
                    setRecyclerView();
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
                searchview.setText("");
                list.clear();
                setRecyclerView();
                swipeRefreshLayout.setRefreshing(false);
                patientlistAPI(currentPage);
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


    //Setting recycler view
    private void setRecyclerView() {
        lstPatient.setHasFixedSize(true);
        adapter = new PatientsDocsAdapter(PatientsDocsActivity.this, list,PatientsDocsActivity.this);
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

    /* *
        for patient List api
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
                if (MySharedPreferences.getMySharedPreferences().getAccositedType().equalsIgnoreCase("Hospital"))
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

                            adapter.setOnItemClickLister(new PatientsDocsAdapter.OnItemClickLister() {
                                @Override
                                public void itemClicked(View view, int position) {
                                    if (getIntent.equals("DOCUMENT")) {
                                        startActivity(new Intent(PatientsDocsActivity.this, PatientDocumentDetailsActivity.class)
                                                .putExtra("PATIENT_NAME", list.get(position).getName()).putExtra("PATIENT_ID", list.get(position).getPatientId()));
                                        AppUtils.startFromRightToLeft(PatientsDocsActivity.this);
                                    } else if (getIntent.equals("MYNOTE")) {
                                        startActivity(new Intent(PatientsDocsActivity.this, PatientNoteActivity.class)
                                                .putExtra("PATIENT_NAME", list.get(position).getName()).putExtra("PATIENT_ID", list.get(position).getPatientId())
                                                .putExtra("NOTES", "SELECT_PATIENT"));
                                        AppUtils.startFromRightToLeft(PatientsDocsActivity.this);
                                    } else if (getIntent.equals("HOSPITAL")) {
                                        startActivity(new Intent(PatientsDocsActivity.this, PatientDetailActivity.class)
                                                .putExtra("NAME", list.get(position).getName()).putExtra("EMAIL", list.get(position).getEmail())
                                                .putExtra("MOBILE", list.get(position).getMobile()).putExtra("IMAGE", list.get(position).getImage()));
                                        AppUtils.startFromRightToLeft(PatientsDocsActivity.this);
                                    }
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
                if (MySharedPreferences.getMySharedPreferences().getAccositedType().equalsIgnoreCase("Hospital"))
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
                            TOTAL_PAGES = listResponse.getTotalpage();
                            adapter.getList().addAll(listResponse.getData());
                            adapter.notifyDataSetChanged();

                            adapter.setOnItemClickLister(new PatientsDocsAdapter.OnItemClickLister() {
                                @Override
                                public void itemClicked(View view, int position) {
                                    if (getIntent.equals("DOCUMENT")) {
                                        startActivity(new Intent(PatientsDocsActivity.this, PatientDocumentDetailsActivity.class)
                                                .putExtra("PATIENT_NAME", list.get(position).getName()).putExtra("PATIENT_ID", list.get(position).getPatientId()));
                                        AppUtils.startFromRightToLeft(PatientsDocsActivity.this);
                                    } else if (getIntent.equals("MYNOTE")) {
                                        startActivity(new Intent(PatientsDocsActivity.this, PatientNoteActivity.class)
                                                .putExtra("PATIENT_NAME", list.get(position).getName()).putExtra("PATIENT_ID", list.get(position).getPatientId())
                                                .putExtra("NOTES", "SELECT_PATIENT"));
                                        AppUtils.startFromRightToLeft(PatientsDocsActivity.this);
                                    } else if (getIntent.equals("HOSPITAL")) {
                                        startActivity(new Intent(PatientsDocsActivity.this, PatientDetailActivity.class)
                                                .putExtra("NAME", list.get(position).getName()).putExtra("EMAIL", list.get(position).getEmail())
                                                .putExtra("MOBILE", list.get(position).getMobile()).putExtra("IMAGE", list.get(position).getImage()));
                                        AppUtils.startFromRightToLeft(PatientsDocsActivity.this);
                                    }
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
                AppUtils.finishFromLeftToRight(PatientsDocsActivity.this);
                break;
            case R.id.ivRight:
                dialog.show();
                break;



        }
    }


    //click
    @OnClick(R.id.txtTryAgain)
    public void onViewClicked() {
        list.clear();
        setRecyclerView();
        patientlistAPI(currentPage);
    }
}
