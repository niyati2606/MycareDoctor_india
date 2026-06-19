package com.mycaredoctor_india.activity;

import android.accounts.AuthenticatorException;
import android.accounts.NetworkErrorException;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatButton;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import androidx.appcompat.widget.AppCompatEditText;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.recyclerview.widget.DefaultItemAnimator;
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
import com.mycaredoctor_india.adaptor.LabAdapter;
import com.mycaredoctor_india.dialog.CommentDialog;
import com.mycaredoctor_india.dialog.EprescriptionDialog;
import com.mycaredoctor_india.dialog.TockenDialog;
import com.mycaredoctor_india.model.GeneralResponse;
import com.mycaredoctor_india.model.LabResponse;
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

public class LabActivity extends BaseActivity implements OnClickvalue {

    @BindView(R.id.txt_header_title)
    AppCompatTextView txtHeaderTitle;
    @BindView(R.id.lstLab)
    RecyclerView lstLab;
    ArrayList<LabResponse.Datum> list = new ArrayList<>();
    LabAdapter labAdapter;
    TockenDialog dialog;
    @BindView(R.id.swipeRefreshLayout)
    SwipeRefreshLayout swipeRefreshLayout;
    @BindView(R.id.txt_no_data)
    AppCompatTextView txtNoData;
    @BindView(R.id.txtTryAgain)
    AppCompatTextView txtTryAgain;
    @BindView(R.id.btn_send)
    AppCompatButton btn_send;


    @BindView(R.id.btn_skip)
    AppCompatButton btn_skip;
    @BindView(R.id.main_progress)
    ProgressBar mainProgress;
    private static int PAGE_START = 1;
    private int currentPage = PAGE_START;
    EndlessRecyclerOnScrollListener endlessRecyclerOnScrollListener;
    LinearLayoutManager linearLayoutManager;
    private int TOTAL_PAGES;
    String patientid,value="";
    EprescriptionDialog commentDialog;
    Calendar calendar = Calendar.getInstance();
    public int position;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lab);
        ButterKnife.bind(this);
        initView();
    }

    //initview
    private void initView() {
        txtHeaderTitle.setText(getResources().getString(R.string.lablist));
        dialog = new TockenDialog(this);
        commentDialog = new EprescriptionDialog(this);
        patientid = getIntent().getStringExtra("PATIENTID");
        btn_skip.setVisibility(View.GONE);
        LabListApi();
        //swipe
        swipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                txtNoData.setVisibility(View.GONE);
                txtTryAgain.setVisibility(View.GONE);
                btn_skip.setVisibility(View.GONE);
                swipeRefreshLayout.setRefreshing(false);
                LabListApi();
            }
        });

    }


    //laboratory list
    private void LabListApi() {
        if (AppUtils.isConnectedToInternet(this)) {
            showProgressDialog(this);
            txtNoData.setVisibility(View.GONE);
            txtTryAgain.setVisibility(View.GONE);
            lstLab.setVisibility(View.VISIBLE);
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
            Log.e("Lab List --->", params.toString());

            JsonParser jsonParser = new JsonParser();
            JsonObject object = (JsonObject) jsonParser.parse(params.toString());

            Call<LabResponse> call;
            call = RetrofitRestClient_Encryption.getInstance().getLAb_List(object);
            if (call == null) return;

            call.enqueue(new Callback<LabResponse>() {
                @Override
                public void onResponse(@NonNull Call<LabResponse> call, @NonNull Response<LabResponse> response) {
                    hideProgressDialog();
                    LabResponse labResponse;
                    if (response.isSuccessful()) {
                        labResponse = response.body();
                        if (Objects.requireNonNull(labResponse).getCode() == 200) {
                            list.clear();
                            list.addAll(labResponse.getData());
                            if (list.size()>0) {
                                btn_send.setVisibility(View.VISIBLE);
                                btn_skip.setVisibility(View.VISIBLE);
                            }
                            else
                            {
                                txtNoData.setVisibility(View.VISIBLE);

                            }
                            labAdapter = new LabAdapter(LabActivity.this, list, LabActivity.this);
                            linearLayoutManager = new LinearLayoutManager(getActivity(), LinearLayoutManager.VERTICAL, false);
                            lstLab.setLayoutManager(linearLayoutManager);//Linear Items
                            lstLab.setItemAnimator(new DefaultItemAnimator());
                            lstLab.setAdapter(labAdapter);
                            labAdapter.setOnItemClickLister((view, position) -> {
                                Intent i = new Intent(getActivity(), HospitalDetalisActivity.class);
                                try {
                                    i.putExtra("fragment", "Laboratory");
                                    i.putExtra("MOBILE", labResponse.getData().get(position).getPhone());
                                    i.putExtra("EMAIL", labResponse.getData().get(position).getEmail());
                                    i.putExtra("Name", labResponse.getData().get(position).getLaboratoryName());
                                    i.putExtra("Country", labResponse.getData().get(position).getCountryId());
                                    i.putExtra("State", labResponse.getData().get(position).getStateId());
                                    i.putExtra("City", labResponse.getData().get(position).getCityId());
                                    i.putExtra("Address", labResponse.getData().get(position).getAddress());
                                    i.putExtra("IMAGE", labResponse.getData().get(position).getImage());
                                    startActivity(i);
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                            });

                        } else if (Objects.requireNonNull(labResponse).getCode() == 999) {
                            Toast.makeText(getActivity(), getResources().getString(R.string.unauthorize_attempt), Toast.LENGTH_LONG).show();
                            logout();
                        } else {
                            lstLab.setVisibility(View.GONE);
                            txtNoData.setText(labResponse.getMessage());
                            txtNoData.setVisibility(View.VISIBLE);
                            // lstLab
                        }

                    } else {
                        showSnackBar(getActivity(), response.message());
                    }
                }

                @Override
                public void onFailure(@NonNull Call<LabResponse> call, @NonNull Throwable t) {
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
                    startActivity(new Intent(getActivity(), Laboratory_Eprescription.class)
                            .putExtra("FLAG","LABORATORY")  .putExtra("ID",list.get(position).getId()).putExtra("PATIENT_ID",patientid));
                }
                break;

            case R.id.btn_skip:
                    startActivity(new Intent(getActivity(), Laboratory_Eprescription.class)
                            .putExtra("FLAG","LABORATORY") .putExtra("PATIENT_ID",patientid));
                break;

        }
    }

//validation
    private boolean validation_send() {
        if (AppUtils.getText(commentDialog.et_comments).length()==0)
        {
            Toast.makeText(getActivity(),getString(R.string.please_enter_eprescription),Toast.LENGTH_LONG).show();
            return false;
        }
        if (AppUtils.getText(commentDialog.txt_starttime).length()==0)
        {
            Toast.makeText(getActivity(),getString(R.string.please_enter_start_Date),Toast.LENGTH_LONG).show();

            return false;
        }
        if (AppUtils.getText(commentDialog.txt_end).length()==0)
        {
            Toast.makeText(getActivity(),getString(R.string.please_enter_end_Date),Toast.LENGTH_LONG).show();

            return false;
        }
        else {
            return true;
        }

    }

    private boolean validation() {
        if (TextUtils.isEmpty(value)) {
            showSnackBar(getActivity(), getString(R.string.please_select_lab_item));
            return false;
        } else {
            return true;
        }
    }

       //click
    @OnClick(R.id.txtTryAgain)
    public void onViewClicked() {
        LabListApi();
    }

    /**
     * get list of checked item and set it into list
     **/

    @Override
    public void onclick(int pos, String s) {
        position=pos;
        value=s;

        btn_skip.setVisibility(View.GONE);
    }
}
