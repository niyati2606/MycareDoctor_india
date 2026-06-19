package com.mycaredoctor_india.activity;

import android.accounts.AuthenticatorException;
import android.accounts.NetworkErrorException;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.AppCompatEditText;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.text.TextUtils;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.widget.DatePicker;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mycaredoctor_india.R;
import com.mycaredoctor_india.adaptor.MedicineDetalAdapter;
import com.mycaredoctor_india.adaptor.PharmacyAdapter;
import com.mycaredoctor_india.dialog.CommentDialog;
import com.mycaredoctor_india.dialog.EprescriptionDialog;
import com.mycaredoctor_india.dialog.TockenDialog;
import com.mycaredoctor_india.model.GeneralResponse;
import com.mycaredoctor_india.model.PharmacyResponse.PharmacyList;
import com.mycaredoctor_india.model.PharmacyResponse.PharmacyResponse;
import com.mycaredoctor_india.model.PharmacylistResponse;
import com.mycaredoctor_india.onclick_listener.OnClickvalue;
import com.mycaredoctor_india.onclick_listener.SendListItem;
import com.mycaredoctor_india.pagination.EndlessRecyclerOnScrollListener;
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
import java.util.Objects;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PharmacyActivity extends BaseActivity implements OnClickvalue {

    private static final String TAG = "PharmacyActivity";
    @BindView(R.id.txt_header_title)
    AppCompatTextView txtHeaderTitle;
    @BindView(R.id.btn_send)
    AppCompatButton btn_send;
    @BindView(R.id.btn_skip)
    AppCompatButton btn_skip;
    @BindView(R.id.lstPharmacy)
    RecyclerView lstPharmacy;
    //ArrayList<Integer> arrayList = new ArrayList<Integer>();
    ArrayList<PharmacylistResponse.Datum> list = new ArrayList<>();
    PharmacyAdapter pharmacyAdapter;
    TockenDialog dialog;
    @BindView(R.id.swipeRefreshLayout)
    SwipeRefreshLayout swipeRefreshLayout;
    @BindView(R.id.txt_no_data)
    AppCompatTextView txtNoData;
    @BindView(R.id.txtTryAgain)
    AppCompatTextView txtTryAgain;
    private static int PAGE_START = 1;
    private int currentPage = PAGE_START;
    private int TOTAL_PAGES;
    @BindView(R.id.main_progress)
    ProgressBar mainProgress;
    EndlessRecyclerOnScrollListener endlessRecyclerOnScrollListener;
    LinearLayoutManager linearLayoutManager;
    String patientid, value = "";
    EprescriptionDialog commentDialog;
    Calendar calendar = Calendar.getInstance();
    public int position;
    MedicineDetalAdapter medicineDetalAdapter;
    ArrayList<Integer> al = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pharmacy);
        ButterKnife.bind(this);
        initView();
    }

    //initialize
    private void initView() {
        txtHeaderTitle.setText(getString(R.string.pharmacy));
        dialog = new TockenDialog(this);
        commentDialog = new EprescriptionDialog(this);
        patientid = getIntent().getStringExtra("PATIENTID");
        txtNoData.setVisibility(View.GONE);
        txtTryAgain.setVisibility(View.GONE);
        Intent intent = getIntent();
        btn_skip.setVisibility(View.GONE);
        pharmacylist();
      /*  searchview.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                list.clear();
               pharmacylist();
                return true;
            }
        });
*/

        swipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                txtNoData.setVisibility(View.GONE);
                txtTryAgain.setVisibility(View.GONE);
                //   searchview.setText("");
                swipeRefreshLayout.setRefreshing(false);
                pharmacylist();
            }
        });

    }

    /**
     * pharmacy search
     **/
    private void pharmacylist() {
        if (AppUtils.isConnectedToInternet(getActivity())) {
            showProgressDialog(this);
            txtNoData.setVisibility(View.GONE);
            txtTryAgain.setVisibility(View.GONE);
            JSONObject params = new JSONObject();
            try {
                params.put("user_id", "" + MySharedPreferences.getMySharedPreferences().getDoctorID());
                params.put("user_device_id", MySharedPreferences.getMySharedPreferences().getDeviceId());
                params.put("access_token", MySharedPreferences.getMySharedPreferences().getAccessToken());
                params.put("city_id", MySharedPreferences.getMySharedPreferences().getCityId());
                params.put("state_id", MySharedPreferences.getMySharedPreferences().getStateId());
            } catch (JSONException e) {
                e.printStackTrace();
            }
            Log.e("Pharmacy List --->", params.toString());

            JsonParser jsonParser = new JsonParser();
            JsonObject object = (JsonObject) jsonParser.parse(params.toString());

            Call<PharmacylistResponse> call;
            call = RetrofitRestClient_Encryption.getInstance().getPharmacyLIst(object);
            if (call == null) return;
            call.enqueue(new Callback<PharmacylistResponse>() {
                @Override
                public void onResponse(@NonNull Call<PharmacylistResponse> call, @NonNull Response<PharmacylistResponse> response) {
                    hideProgressDialog();
                    PharmacylistResponse pharmacyResponse;
                    if (response.isSuccessful()) {
                        pharmacyResponse = response.body();
                        if (Objects.requireNonNull(pharmacyResponse).getCode() == 200) {
                            list.clear();
                            list.addAll(pharmacyResponse.getData());
                            if (list.size()>0){
                                btn_send.setVisibility(View.VISIBLE);
                                btn_skip.setVisibility(View.VISIBLE);
                            }

                            else
                                txtNoData.setVisibility(View.VISIBLE);

                            lstPharmacy.setVisibility(View.VISIBLE);
                            lstPharmacy.setLayoutManager(new LinearLayoutManager(PharmacyActivity.this));
                            pharmacyAdapter = new PharmacyAdapter(PharmacyActivity.this, list, PharmacyActivity.this);
                            lstPharmacy.setAdapter(pharmacyAdapter);
                            pharmacyAdapter.setOnItemClickLister((view, position) -> {
                                Intent i = new Intent(getActivity(), HospitalDetalisActivity.class);
                                try {
                                    i.putExtra("fragment", "Pharmacy");
                                    i.putExtra("MOBILE", pharmacyResponse.getData().get(position).getPhone());
                                    i.putExtra("EMAIL", pharmacyResponse.getData().get(position).getEmail());
                                    i.putExtra("Name", pharmacyResponse.getData().get(position).getPharmacyName());
                                    i.putExtra("Country", pharmacyResponse.getData().get(position).getCountryId());
                                    i.putExtra("State", pharmacyResponse.getData().get(position).getStateId());
                                    i.putExtra("City", pharmacyResponse.getData().get(position).getCityId());
                                    i.putExtra("Address", pharmacyResponse.getData().get(position).getAddress());
                                    i.putExtra("IMAGE", pharmacyResponse.getData().get(position).getImage());
                                    startActivity(i);
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                            });
                        } else if (Objects.requireNonNull(pharmacyResponse).getCode() == 999) {
                            Toast.makeText(getActivity(), getResources().getString(R.string.unauthorize_attempt), Toast.LENGTH_LONG).show();
                            logout();
                        } else {
                            lstPharmacy.setVisibility(View.GONE);
                            txtNoData.setText(pharmacyResponse.getMessage());
                            txtNoData.setVisibility(View.VISIBLE);
                        }

                    } else {
                        showSnackBar(getActivity(), response.message());
                    }
                }

                @Override
                public void onFailure(@NonNull Call<PharmacylistResponse> call, @NonNull Throwable t) {
                    hideProgressDialog();
                    getMethodFailure(t);
                }
            });

        } else {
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
    @OnClick({R.id.ivBackArrow, R.id.ivRight, R.id.btn_send,R.id.btn_skip})
    public void onViewClicked(View view) {
        switch (view.getId()) {
            case R.id.ivBackArrow:
                finish();
                AppUtils.finishFromLeftToRight(getActivity());
                break;
            case R.id.ivRight:
                dialog.show();
                break;
            case R.id.btn_send:
                if (validation()) {
                    startActivity(new Intent(getActivity(), Medicinedetail_Activity.class)
                            .putExtra("FLAG","PHARMACY").putExtra("ID",list.get(position).getId()).putExtra("PATIENT_ID",patientid));
                }
                break;
            case R.id.btn_skip:
                    startActivity(new Intent(getActivity(), Medicinedetail_Activity.class)
                            .putExtra("FLAG","PHARMACY").putExtra("PATIENT_ID",patientid));
                break;

        }
    }

    private boolean validation_send() {
        if (AppUtils.getText(commentDialog.et_comments).length() == 0) {
//            showSnackBar(getActivity(),getString(R.string.please_enter_eprescription));
            Toast.makeText(getActivity(), getString(R.string.please_enter_eprescription), Toast.LENGTH_LONG).show();
            return false;
        }
        if (AppUtils.getText(commentDialog.txt_starttime).length() == 0) {
            Toast.makeText(getActivity(), getString(R.string.please_enter_start_Date), Toast.LENGTH_LONG).show();

            return false;
        }
        if (AppUtils.getText(commentDialog.txt_end).length() == 0) {
            Toast.makeText(getActivity(), getString(R.string.please_enter_end_Date), Toast.LENGTH_LONG).show();

            return false;
        } else {
            return true;
        }

    }


    private boolean validation() {
        if (TextUtils.isEmpty(value)) {
            showSnackBar(getActivity(), getString(R.string.please_select_pharmacy_item));
            return false;
        } else {
            return true;
        }
    }

    /**
     * send prescription to pharmacy
     *
     * @param text
     */
    private void sendApi(String text) {
        if (AppUtils.isConnectedToInternet(getActivity())) {
            showProgressDialog(this);
            txtNoData.setVisibility(View.GONE);
            txtTryAgain.setVisibility(View.GONE);
            lstPharmacy.setVisibility(View.VISIBLE);
            JSONObject params = new JSONObject();
            try {
                params.put("physician_user_id", String.valueOf(MySharedPreferences.getMySharedPreferences().getDoctorID()));
                params.put("user_device_id", MySharedPreferences.getMySharedPreferences().getDeviceId());
                params.put("access_token", MySharedPreferences.getMySharedPreferences().getAccessToken());
                params.put("pharmacy_id", "" + list.get(position).getId());
                params.put("e_prescription", text);
                params.put("start_date", AppUtils.getText(commentDialog.txt_starttime));
                params.put("expire_date", AppUtils.getText(commentDialog.txt_end));
                params.put("patient_user_id", patientid);

            } catch (JSONException e) {
                e.printStackTrace();
            }
            Log.e("prescriptionPH--->", params.toString());

            JsonParser jsonParser = new JsonParser();
            JsonObject object = (JsonObject) jsonParser.parse(params.toString());

            Call<GeneralResponse> call;
            call = RetrofitRestClient_Encryption.getInstance().getVerifyOtpApi(object);
            if (call == null) return;


            call.enqueue(new Callback<GeneralResponse>() {
                @Override
                public void onResponse(@NonNull Call<GeneralResponse> call, @NonNull Response<GeneralResponse> response) {
                    hideProgressDialog();
                    GeneralResponse generalResponse;
                    if (response.isSuccessful()) {
                        generalResponse = response.body();
                        if (Objects.requireNonNull(generalResponse).getCode() == 200) {
                            Toast.makeText(PharmacyActivity.this, generalResponse.getMessage(), Toast.LENGTH_LONG).show();
                            //  startActivity(new Intent(PharmacyActivity.this, DashBoardActivity.class).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK));
                            finish();
                        } else if (Objects.requireNonNull(generalResponse).getCode() == 999) {
                            Toast.makeText(getActivity(), getResources().getString(R.string.unauthorize_attempt), Toast.LENGTH_LONG).show();
                            logout();
                        } else {
                            lstPharmacy.setVisibility(View.GONE);
                            txtNoData.setText(generalResponse.getMessage());
                            txtNoData.setVisibility(View.VISIBLE);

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
            txtNoData.setVisibility(View.VISIBLE);
            txtNoData.setText(getResources().getString(R.string.please_check_your_network));
            txtTryAgain.setVisibility(View.VISIBLE);
        }
    }

    @OnClick(R.id.txtTryAgain)
    public void onViewClicked() {
        pharmacylist();
    }

    /**
     * get list of checked item and set it into list
     **/
    @Override
    public void onclick(int pos, String s) {
        position = pos;
        value = s;

        btn_skip.setVisibility(View.GONE);

    }
}
