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

import com.bumptech.glide.Glide;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mycaredoctor_india.dialog.DoctorProfileDialog;
import com.mycaredoctor_india.model.GeneralResponse;
import com.mycaredoctor_india.model.MedicalData;
import com.mycaredoctor_india.model.PatientListResponse.PatientList;
import com.mycaredoctor_india.model.PatientListResponse.PatientListResponse;
import com.mycaredoctor_india.R;
import com.mycaredoctor_india.adaptor.MyPatientsAdapter;
import com.mycaredoctor_india.dialog.ActionDialog;
import com.mycaredoctor_india.dialog.TockenDialog;
import com.mycaredoctor_india.onclick_listener.OnChatClick;
import com.mycaredoctor_india.onclick_listener.OnClickvalue;
import com.mycaredoctor_india.onclick_listener.OnRadioBtnSelect;
import com.mycaredoctor_india.onclick_listener.OnVideoCall;
import com.mycaredoctor_india.pagination.EndlessRecyclerOnScrollListener;
import com.mycaredoctor_india.retrofit.RetrofitRestClient;
import com.mycaredoctor_india.retrofit.RetrofitRestClient_Encryption;
import com.mycaredoctor_india.util.AppUtils;
import com.mycaredoctor_india.util.MySharedPreferences;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.Serializable;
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

public class MyPatientsActivity extends BaseActivity implements OnClickvalue, OnRadioBtnSelect, OnVideoCall, OnChatClick {

    private static final String TAG = "MyPatientsActivity";
    @BindView(R.id.txt_header_title)
    AppCompatTextView txtHeaderTitle;
    @BindView(R.id.searchview)
    AppCompatEditText searchview;
    @BindView(R.id.swipeRefreshLayout)
    SwipeRefreshLayout swipeRefreshLayout;
    @BindView(R.id.txt_no_data)
    AppCompatTextView txtNoData;
    @BindView(R.id.txtTryAgain)
    AppCompatTextView txtTryAgain;
    @BindView(R.id.main_progress)
    ProgressBar mainProgress;
    @BindView(R.id.img_search)
    AppCompatImageView imgSearch;

    private MyPatientsAdapter myPatientsAdapter;
    private static ArrayList<PatientList> arlist;
    @BindView(R.id.rv_my_patients)
    RecyclerView rv_my_patients;
    TockenDialog dialog;
    ActionDialog actionDialog;
    private int TOTAL_PAGES;
    private static final int PAGE_START = 1;
    private int currentPage = PAGE_START;
    LinearLayoutManager linearLayoutManager;
    private EndlessRecyclerOnScrollListener endlessRecyclerOnScrollListener;
    String type = MySharedPreferences.getMySharedPreferences().getAccositedType();
    DoctorProfileDialog doctorProfileDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_patients);
        ButterKnife.bind(this);
        doctorProfileDialog= new DoctorProfileDialog(getActivity());
        init();
    }

    //initialize
    private void init() {
        txtHeaderTitle.setText(R.string.my_patients);
        arlist = new ArrayList<>();
        dialog = new TockenDialog(this);
        actionDialog = new ActionDialog(this);
        arlist.clear();
        setRecyclerView();
        patientlistAPI(currentPage);
        txtNoData.setVisibility(View.GONE);
        txtTryAgain.setVisibility(View.GONE);

        imgSearch.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (TextUtils.isEmpty(Objects.requireNonNull(searchview.getText()).toString())) {
                    searchview.requestFocus();
                    showSnackBar(MyPatientsActivity.this, "Please write patient name first!");
                } else {
                    arlist.clear();
                    AppUtils.hideSoftKeyboard(MyPatientsActivity.this);
                    setRecyclerView();
                    searchPatientAPI(currentPage);
                }
            }
        });

        searchview.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                    arlist.clear();
                    AppUtils.hideSoftKeyboard(MyPatientsActivity.this);
                    setRecyclerView();
                    searchPatientAPI(currentPage);
                    return true;
                }
                return false;
            }
        });

//swiperlayout
        swipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                txtNoData.setVisibility(View.GONE);
                txtTryAgain.setVisibility(View.GONE);
                searchview.setText("");
                arlist.clear();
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
        rv_my_patients.setHasFixedSize(true);
        myPatientsAdapter = new MyPatientsAdapter(MyPatientsActivity.this, arlist, MyPatientsActivity.this,MyPatientsActivity.this);
        linearLayoutManager = new LinearLayoutManager(getActivity(), LinearLayoutManager.VERTICAL, false);
        rv_my_patients.setLayoutManager(linearLayoutManager);//Linear Items
        rv_my_patients.setItemAnimator(new DefaultItemAnimator());
        rv_my_patients.setAdapter(myPatientsAdapter);
        endlessRecyclerOnScrollListener = new EndlessRecyclerOnScrollListener(linearLayoutManager) {
            @Override
            public void onLoadMore(int current_page) {
                patientlistAPI(current_page);
            }
        };
        rv_my_patients.addOnScrollListener(endlessRecyclerOnScrollListener);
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
                    params.put("hospital_id", String.valueOf(MySharedPreferences.getMySharedPreferences().getHospitalId()));
                params.put("doctor_userid", String.valueOf(MySharedPreferences.getMySharedPreferences().getDoctorID()));
                params.put("patient_search", AppUtils.getText(searchview));
                params.put("access_token", MySharedPreferences.getMySharedPreferences().getAccessToken());
                params.put("page", String.valueOf(page));
            } catch (JSONException e) {
                e.printStackTrace();
            }
            Log.e("searchPatient --->", params.toString());

            JsonParser jsonParser = new JsonParser();
            JsonObject object = (JsonObject) jsonParser.parse(params.toString());

            Call<PatientListResponse> call;
            call = RetrofitRestClient_Encryption.getInstance().getPatient_List_Api(object);
            if (call == null) return;

            call.enqueue(new Callback<PatientListResponse>() {
                @Override
                public void onResponse(@NonNull Call<PatientListResponse> call, @NonNull Response<PatientListResponse> response) {
                    mainProgress.setVisibility(View.GONE);
                    PatientListResponse listResponse;
                    if (response.isSuccessful()) {
                        listResponse = response.body();
                        if (Objects.requireNonNull(listResponse).getCode() == 200) {
                            rv_my_patients.setVisibility(View.VISIBLE);
                            txtNoData.setVisibility(View.GONE);
                            TOTAL_PAGES = listResponse.getTotalpage();
                            myPatientsAdapter.getList().addAll(listResponse.getData());
                            myPatientsAdapter.notifyDataSetChanged();

                            myPatientsAdapter.setOnItemClickLister(new MyPatientsAdapter.OnItemClickLister() {
                                @Override
                                public void itemClicked(View view, int position) {
                                    startActivity(new Intent(MyPatientsActivity.this, PatientDetailActivity.class)
                                            .putExtra("NAME", arlist.get(position).getName())
                                            .putExtra("EMAIL", arlist.get(position).getEmail())
                                            .putExtra("MOBILE", arlist.get(position).getMobile())
                                            .putExtra("IMAGE", arlist.get(position).getImage()));
                                }
                            });

                        } else if (Objects.requireNonNull(listResponse).getCode() == 999) {
                            Toast.makeText(getActivity(), getResources().getString(R.string.unauthorize_attempt), Toast.LENGTH_LONG).show();
                            logout();
                        } else if (Objects.requireNonNull(listResponse).getCode() == 301) {
                            if (page > TOTAL_PAGES && TOTAL_PAGES != 0) {
                                txtNoData.setVisibility(View.GONE);
                            }
                            endlessRecyclerOnScrollListener.previousState();
                            myPatientsAdapter.showLoadMore(false);

                        } else {
                            txtNoData.setVisibility(View.VISIBLE);
                            txtNoData.setText(listResponse.getMessage());
                            if (page > TOTAL_PAGES && TOTAL_PAGES != 0) {
                                txtNoData.setVisibility(View.GONE);
                            }
                            endlessRecyclerOnScrollListener.previousState();
                            myPatientsAdapter.showLoadMore(false);
                        }

                    } else {
                        showSnackBar(getActivity(), response.message());
                        endlessRecyclerOnScrollListener.previousState();
                    }
                }

                @Override
                public void onFailure(@NonNull Call<PatientListResponse> call, @NonNull Throwable t) {
                    myPatientsAdapter.showLoadMore(false);
                    endlessRecyclerOnScrollListener.previousState();
                    mainProgress.setVisibility(View.GONE);
                    getMethodFailure(t);
                }
            });

        } else {
            mainProgress.setVisibility(View.GONE);
            myPatientsAdapter.showLoadMore(false);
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
                if (MySharedPreferences.getMySharedPreferences().getAccositedType().equalsIgnoreCase("Hospital")) {
                    params.put("hospital_id", String.valueOf(MySharedPreferences.getMySharedPreferences().getHospitalId()));
                    params.put("accosited_type", "Hospital");
                } else {
                    params.put("accosited_type", "Individual");

                }
                params.put("doctor_userid", String.valueOf(MySharedPreferences.getMySharedPreferences().getDoctorID()));
                params.put("access_token", MySharedPreferences.getMySharedPreferences().getAccessToken());
                params.put("user_device_id", MySharedPreferences.getMySharedPreferences().getDeviceId());
                params.put("page", String.valueOf(page));

            } catch (JSONException e) {
                e.printStackTrace();
            }
            Log.e("searchPatient --->", params.toString());

            JsonParser jsonParser = new JsonParser();
            JsonObject object = (JsonObject) jsonParser.parse(params.toString());

            Call<PatientListResponse> call;
            call = RetrofitRestClient_Encryption.getInstance().getPatient_List_Api(object);
            if (call == null) return;

            call.enqueue(new Callback<PatientListResponse>() {
                @Override
                public void onResponse(@NonNull Call<PatientListResponse> call, @NonNull Response<PatientListResponse> response) {
                    PatientListResponse listResponse;
                    mainProgress.setVisibility(View.GONE);
                    if (response.isSuccessful()) {
                        listResponse = response.body();
                        if (Objects.requireNonNull(listResponse).getCode() == 200) {
                            TOTAL_PAGES = listResponse.getTotalpage();
                            myPatientsAdapter.getList().addAll(listResponse.getData());
                            myPatientsAdapter.notifyDataSetChanged();
                            myPatientsAdapter.setOnItemClickLister(new MyPatientsAdapter.OnItemClickLister() {
                                @Override
                                public void itemClicked(View view, int position) {
                                    ArrayList<String> tobbacolist = new ArrayList<>();
                                    ArrayList<String> drugproduct = new ArrayList<>();
                                    ArrayList<String> painproduct = new ArrayList<>();
                                    ArrayList<MedicalData> medicaldatalist = new ArrayList<>();
                                    //tobbaco list
                                    for (int i = 0; i < arlist.get(position).getTobaccoProduct().size(); i++) {
                                        tobbacolist.add(arlist.get(position).getTobaccoProduct().get(i).getName());
                                    }

                                    //DRUG PRODUCT
                                    for (int i = 0; i < arlist.get(position).getDrugProduct().size(); i++) {
                                        drugproduct.add(arlist.get(position).getDrugProduct().get(i).getName());
                                    }

                                    //PAIN PRODUCT
                                    for (int i = 0; i < arlist.get(position).getPainHistory().size(); i++) {
                                        painproduct.add(arlist.get(position).getPainHistory().get(i).getPainId());
                                    }

                                    //medical data list such as familhy persional and surgery
                                    for (int i = 0; i < arlist.get(position).getMedicalData().size(); i++) {
                                        MedicalData medicalData = new MedicalData();
                                        medicalData.setHistoryType(arlist.get(position).getMedicalData().get(i).getHistoryType());
                                        medicalData.setDiseasType(arlist.get(position).getMedicalData().get(i).getDiseasType());
                                        medicalData.setDiseasDate(arlist.get(position).getMedicalData().get(i).getDiseasDate());
                                        medicalData.setAffectedBodyPart(arlist.get(position).getMedicalData().get(i).getAffectedBodyPart());
                                        medicalData.setNote(arlist.get(position).getMedicalData().get(i).getNote());
                                        medicaldatalist.add(medicalData);
                                    }
                                    // ArrayList<Object> object = new ArrayList<Object>();
                                    Bundle bundlemedical = new Bundle();
                                    bundlemedical.putSerializable("MEDICAL_LIST", medicaldatalist);
                                    Bundle bundletobbaco = new Bundle();
                                    bundletobbaco.putSerializable("Tobbacolist", (Serializable) tobbacolist);
                                    Bundle bundledrug = new Bundle();
                                    bundledrug.putSerializable("Druglist", (Serializable) drugproduct);
                                    Intent intent = new Intent(MyPatientsActivity.this, PatientDetailActivity.class);
                                    intent.putExtra("NAME", arlist.get(position).getName());
                                    intent.putExtra("EMAIL", arlist.get(position).getEmail());
                                    intent.putExtra("MOBILE", arlist.get(position).getMobile());
                                    intent.putExtra("IMAGE", arlist.get(position).getImage());
                                    intent.putExtra("Remark", arlist.get(position).getRemark());
                                    intent.putExtra("ETHNICITY", arlist.get(position).getEthnicity());
                                    intent.putExtra("INSURANCE", arlist.get(position).getInsuranceHolder());
                                    intent.putExtra("INSURANCE_TYPE", arlist.get(position).getInsuranceType());
                                    intent.putExtra("INSURANCE_NUMBER", arlist.get(position).getInsuranceNumber());
                                    intent.putExtra("BLOOD_TYPE", arlist.get(position).getBloodType());
                                    intent.putExtra("ALLERGIES", arlist.get(position).getAllergyName());
                                    intent.putExtra("TOBACCO_DURATION", arlist.get(position).getTobaccoDuration());

                                    if (arlist.get(position).getMedicalfamily().equalsIgnoreCase("Y"))
                                        intent.putExtra("MedicalFamilyDisease", "Yes");
                                    else
                                        intent.putExtra("MedicalFamilyDisease", "No");

                                    if (arlist.get(position).getMedicalsurgery().equalsIgnoreCase("Y"))
                                        intent.putExtra("MedicalSurgeryDisease", "Yes");
                                    else
                                        intent.putExtra("MedicalSurgeryDisease", "No");

                                    if (arlist.get(position).getPersonalHistory().equalsIgnoreCase("Y")) {
                                        intent.putExtra("MedicalPersionalDisease", "Yes");
                                    } else {
                                        intent.putExtra("MedicalPersionalDisease", "No");
                                    }
                                    //For Allergy
                                    if (arlist.get(position).getAllergyflag().equalsIgnoreCase("Y")) {
                                        intent.putExtra("ALERGY_FLAG", "Yes");
                                    } else {
                                        intent.putExtra("ALERGY_FLAG", "No");
                                    }

                                    //For Alcohal
                                    if (arlist.get(position).getAlcohol().equalsIgnoreCase("Y")) {
                                        intent.putExtra("ALCOHOL", "Yes");
                                    } else {
                                        intent.putExtra("ALCOHOL", "No");
                                    }

                                    //For Drug
                                    if (arlist.get(position).getDrug().equalsIgnoreCase("Y")) {
                                        intent.putExtra("DRUG", "Yes");
                                    } else {
                                        intent.putExtra("DRUG", "No");
                                    }

                                    //For Tobacco
                                    if (arlist.get(position).getTobacco().equalsIgnoreCase("Y")) {
                                        intent.putExtra("TOBBACO", "Yes");
                                    } else {
                                        intent.putExtra("TOBBACO", "No");
                                    }


                                    intent.putExtra("ALCOHOL_DURATION", arlist.get(position).getAlcoholDuration());
                                    intent.putExtra("DRUG_DURATION", arlist.get(position).getDrugDuration());
                                    //      intent.putExtra("SURGURY_TIME", arlist.get(position).getPain_count());
                                    if (painproduct.size() > 0)
                                        intent.putExtra("LEVEL_PAIN", String.valueOf(arlist.get(position).getPainHistory().get(0).getPainScore()));
                                    else
                                        intent.putExtra("LEVEL_PAIN", String.valueOf(0));

                                    intent.putExtra("MEDICAL_LIST", bundlemedical);
                                    intent.putExtra("Tobbacolist", bundletobbaco);
                                    intent.putExtra("Druglist", bundledrug);
                                    startActivity(intent);
                                }
                            });
                        } else if (Objects.requireNonNull(listResponse).getCode() == 999) {
                            Toast.makeText(getActivity(), getResources().getString(R.string.unauthorize_attempt), Toast.LENGTH_LONG).show();
                            logout();
                        } else {
                            txtNoData.setText(listResponse.getMessage());
                            txtNoData.setVisibility(View.VISIBLE);
                            if (page > TOTAL_PAGES && TOTAL_PAGES != 0) {
                                txtNoData.setVisibility(View.GONE);
                            }
                            endlessRecyclerOnScrollListener.previousState();
                            myPatientsAdapter.showLoadMore(false);
                        }

                    } else {
                        showSnackBar(getActivity(), response.message());
                        endlessRecyclerOnScrollListener.previousState();
                    }
                }

                @Override
                public void onFailure(@NonNull Call<PatientListResponse> call, @NonNull Throwable t) {
                    myPatientsAdapter.showLoadMore(false);
                    endlessRecyclerOnScrollListener.previousState();
                    mainProgress.setVisibility(View.GONE);

                    getMethodFailure(t);
                }
            });

        } else {
            mainProgress.setVisibility(View.GONE);
            myPatientsAdapter.showLoadMore(false);
            endlessRecyclerOnScrollListener.previousState();
            txtNoData.setVisibility(View.VISIBLE);
            txtNoData.setText(getResources().getString(R.string.please_check_your_network));
            txtTryAgain.setVisibility(View.VISIBLE);
        }
    }

    //click
    @OnClick({R.id.ivBackArrow, R.id.ivRight, R.id.txtTryAgain})
    public void onViewClicked(View view) {
        switch (view.getId()) {
            case R.id.ivBackArrow:
                finish();
                AppUtils.finishFromLeftToRight(MyPatientsActivity.this);
                break;
            case R.id.ivRight:
                dialog.show();
                break;

            case R.id.txtTryAgain:
                arlist.clear();
                setRecyclerView();
                patientlistAPI(currentPage);
                break;
        }
    }

    @Override
    public void onClick_Chat(int pos) {
    }

    @Override
    public void onClick_Radio(int pos) {

    }

    @Override
    public void onClick_VideoCall(int pos) {


    }

    //perform action on video call or chat
    @Override
    public void onclick(int pos, String s) {
        if (s.equalsIgnoreCase("Accept")) {
            connectApi(pos, s, type);
        } else if (s.equalsIgnoreCase("reject")) {
            connectApi(pos, s, type);
        }
    }

    //connnect api
    private void connectApi(int pos, String s, String type) {
        if (AppUtils.isConnectedToInternet(getActivity())) {
            showProgressDialog(MyPatientsActivity.this);
            JSONObject params = new JSONObject();
            try {
                if (MySharedPreferences.getMySharedPreferences().getAccositedType().equalsIgnoreCase("Hospital"))
                    params.put("hospital_id", String.valueOf(MySharedPreferences.getMySharedPreferences().getHospitalId()));
                params.put("access_token", "" + MySharedPreferences.getMySharedPreferences().getAccessToken());
                params.put("user_device_id", "" + MySharedPreferences.getMySharedPreferences().getDeviceId());
                params.put("patient_user_id", "" + arlist.get(pos).getPatientId());
                params.put("user_id", "" + MySharedPreferences.getMySharedPreferences().getDoctorID());
                params.put("accosited_type", type);
                params.put("status", "" + s);

            } catch (JSONException e) {
                e.printStackTrace();
            }
            Log.e("Accept-Reject --->", params.toString());

            JsonParser jsonParser = new JsonParser();
            JsonObject object = (JsonObject) jsonParser.parse(params.toString());

            Call<GeneralResponse> call;
            call = RetrofitRestClient_Encryption.getInstance().getAccept_reject(object);
            if (call == null) return;

            call.enqueue(new Callback<GeneralResponse>() {
                @Override
                public void onResponse(@NonNull Call<GeneralResponse> call, @NonNull Response<GeneralResponse> response) {
                    hideProgressDialog();
                    GeneralResponse generalResponse;
                    if (response.isSuccessful()) {
                        generalResponse = response.body();
                        if (Objects.requireNonNull(generalResponse).getCode() == 200) {
                            Toast.makeText(MyPatientsActivity.this, generalResponse.getMessage(), Toast.LENGTH_SHORT).show();
                            finish();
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
                public void onFailure(@NonNull Call<GeneralResponse> call, @NonNull Throwable t) {
                    hideProgressDialog();
                    getMethodFailure(t);
                }
            });

        } else {
            showSnackBar(getActivity(), getString(R.string.please_check_your_network));
        }

    }
}
