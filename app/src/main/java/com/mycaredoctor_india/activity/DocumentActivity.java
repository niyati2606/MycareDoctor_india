package com.mycaredoctor_india.activity;

import android.accounts.AuthenticatorException;
import android.accounts.NetworkErrorException;
import android.content.Intent;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.util.Log;
import android.view.View;
import android.widget.Toast;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mycaredoctor_india.model.DocumentDataListResponse.DocumentListModel;
import com.mycaredoctor_india.R;
import com.mycaredoctor_india.adaptor.DocumentDateAdapter;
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

public class DocumentActivity extends BaseActivity {
    @BindView(R.id.txt_header_title)
    AppCompatTextView txtHeaderTitle;
    @BindView(R.id.lstDocument)
    RecyclerView lstDocument;
    @BindView(R.id.swipeRefreshLayout)
    SwipeRefreshLayout swipeRefreshLayout;
    public DocumentDateAdapter adapter;
    TockenDialog dialog;
    int patient_id, document_id;
    @BindView(R.id.txt_no_data)
    AppCompatTextView txtNoData;
    @BindView(R.id.txtTryAgain)
    AppCompatTextView txtTryAgain;
    List<DocumentListModel.Datum> data;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_document);
        ButterKnife.bind(this);
        initView();
    }

    //initialize
    private void initView() {
        dialog = new TockenDialog(this);
        txtHeaderTitle.setText(R.string.attachment);
        txtNoData.setVisibility(View.GONE);
        txtTryAgain.setVisibility(View.GONE);
        Intent intent = getIntent();
        document_id = intent.getIntExtra("FOLDER_ID", 0);
        patient_id = intent.getIntExtra("PATIENT_ID", 0);
        documentlistAPI();
        swipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                txtNoData.setVisibility(View.GONE);
                txtTryAgain.setVisibility(View.GONE);
                data.clear();
                swipeRefreshLayout.setRefreshing(false);
                documentlistAPI();

            }
        });
    }

    /*
     * for patient Document List api
     * */
    private void documentlistAPI() {
        if (AppUtils.isConnectedToInternet(getActivity())) {
            showProgressDialog(DocumentActivity.this);
            txtNoData.setVisibility(View.GONE);
            txtTryAgain.setVisibility(View.GONE);
            lstDocument.setVisibility(View.VISIBLE);
            JSONObject params = new JSONObject();
            try {
                params.put("user_id", String.valueOf(MySharedPreferences.getMySharedPreferences().getDoctorID()));
                params.put("document_type_id", String.valueOf(document_id));
                params.put("user_device_id", MySharedPreferences.getMySharedPreferences().getDeviceId());
                params.put("patient_user_id", String.valueOf(patient_id));
                params.put("access_token", MySharedPreferences.getMySharedPreferences().getAccessToken());
            } catch (JSONException e) {
                e.printStackTrace();
            }
            Log.e("PDocument_List --->", params.toString());

            JsonParser jsonParser = new JsonParser();
            JsonObject object = (JsonObject) jsonParser.parse(params.toString());

            Call<DocumentListModel> call;
            call = RetrofitRestClient_Encryption.getInstance().document_data_list(object);
            if (call == null) return;

            call.enqueue(new Callback<DocumentListModel>() {
                @Override
                public void onResponse(@NonNull Call<DocumentListModel> call, @NonNull Response<DocumentListModel> response) {
                    hideProgressDialog();
                    DocumentListModel listResponse;
                    if (response.isSuccessful()) {
                        listResponse = response.body();
                        if (Objects.requireNonNull(listResponse).getCode() == 200) {
                            data = listResponse.getData();
                            lstDocument.setLayoutManager(new LinearLayoutManager(DocumentActivity.this));
                            adapter = new DocumentDateAdapter(DocumentActivity.this, data);
                            lstDocument.setAdapter(adapter);
                        } else if (Objects.requireNonNull(listResponse).getCode() == 999) {
                            Toast.makeText(getActivity(), getResources().getString(R.string.unauthorize_attempt), Toast.LENGTH_LONG).show();
                            logout();
                        } else {
                            lstDocument.setVisibility(View.GONE);
                            txtNoData.setText(listResponse.getMessage());
                            txtNoData.setVisibility(View.VISIBLE);
                        }
                    } else {
                        showSnackBar(getActivity(), response.message());
                    }
                }

                @Override
                public void onFailure(@NonNull Call<DocumentListModel> call, @NonNull Throwable t) {
                    hideProgressDialog();
                    getMethodFailure(t);
                }
            });
        } else {
            lstDocument.setVisibility(View.GONE);
            txtNoData.setVisibility(View.VISIBLE);
            txtNoData.setText(getResources().getString(R.string.please_check_your_network));
            txtTryAgain.setVisibility(View.VISIBLE);
        }
    }

    //set validation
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
    @OnClick({R.id.ivBackArrow, R.id.ivRight, R.id.txtTryAgain})
    public void onViewClicked(View view) {
        switch (view.getId()) {
            case R.id.ivBackArrow:
                finish();
                AppUtils.finishFromLeftToRight(this);
                break;
            case R.id.ivRight:
                dialog.show();
                break;

            case R.id.txtTryAgain:
                data.clear();
                documentlistAPI();
        }
    }
}
