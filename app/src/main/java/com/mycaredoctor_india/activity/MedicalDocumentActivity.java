package com.mycaredoctor_india.activity;

import android.accounts.AuthenticatorException;
import android.accounts.NetworkErrorException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.ItemTouchHelper;

import android.util.Log;
import android.view.View;
import android.widget.Toast;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mycaredoctor_india.model.GeneralResponse;
import com.mycaredoctor_india.model.MedicalDocumentListResponse.DocumentListResponse;
import com.mycaredoctor_india.R;
import com.mycaredoctor_india.adaptor.MedicalDocumentAdapter;
import com.mycaredoctor_india.dialog.TockenDialog;
import com.mycaredoctor_india.onclick_listener.OnVideoCall;
import com.mycaredoctor_india.retrofit.RetrofitRestClient;
import com.mycaredoctor_india.retrofit.RetrofitRestClient_Encryption;
import com.mycaredoctor_india.util.AppUtils;
import com.mycaredoctor_india.util.MySharedPreferences;
import com.mycaredoctor_india.util.SwipeToDeleteCallback;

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

public class MedicalDocumentActivity extends BaseActivity implements OnVideoCall {

    @BindView(R.id.txt_header_title)
    AppCompatTextView txtHeaderTitle;
    @BindView(R.id.lstDocument)
    RecyclerView lstDocument;
    @BindView(R.id.swipeRefreshLayout)
    SwipeRefreshLayout swipeRefreshLayout;
    public MedicalDocumentAdapter adapter;
    public ArrayList<DocumentListResponse.Datum> list = new ArrayList<>();

    TockenDialog dialog;
    int patient_id, doctor_id, document_id;
    @BindView(R.id.txt_no_data)
    AppCompatTextView txtNoData;
    @BindView(R.id.txtTryAgain)
    AppCompatTextView txtTryAgain;
    String hospitalid;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_medical_document);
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
        patient_id = intent.getIntExtra("PATIENT_ID", 0);
        doctor_id = intent.getIntExtra("DOCTOR_ID", 0);
        hospitalid = String.valueOf(intent.getStringExtra("HOSPITLID"));

        documentlistAPI();
        swipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                txtNoData.setVisibility(View.GONE);
                txtTryAgain.setVisibility(View.GONE);
                list.clear();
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
            showProgressDialog(MedicalDocumentActivity.this);
            txtNoData.setVisibility(View.GONE);
            txtTryAgain.setVisibility(View.GONE);
            lstDocument.setVisibility(View.VISIBLE);
            JSONObject params = new JSONObject();
            try {
                if (hospitalid!=null) {
                    if (hospitalid.length()>0)
                        params.put("hospital_id", hospitalid);
                }
                params.put("user_id", String.valueOf(doctor_id));
                params.put("patient_user_id", String.valueOf(patient_id));
                params.put("user_device_id", MySharedPreferences.getMySharedPreferences().getDeviceId());
                params.put("access_token", MySharedPreferences.getMySharedPreferences().getAccessToken());
            } catch (JSONException e) {
                e.printStackTrace();
            }
            Log.e("MedicalDocument --->", params.toString());

            JsonParser jsonParser = new JsonParser();
            JsonObject object = (JsonObject) jsonParser.parse(params.toString());

            Call<DocumentListResponse> call;
            call = RetrofitRestClient_Encryption.getInstance().medical_documentList_Api(object);
            if (call == null) return;

            call.enqueue(new Callback<DocumentListResponse>() {
                @Override
                public void onResponse(@NonNull Call<DocumentListResponse> call, @NonNull Response<DocumentListResponse> response) {
                    hideProgressDialog();
                    DocumentListResponse listResponse;
                    if (response.isSuccessful()) {
                        listResponse = response.body();
                        if (Objects.requireNonNull(listResponse).getCode() == 200) {
                            list.addAll(listResponse.getData());
                            lstDocument.setLayoutManager(new LinearLayoutManager(MedicalDocumentActivity.this));
                            adapter = new MedicalDocumentAdapter(MedicalDocumentActivity.this, list, MedicalDocumentActivity.this);
                            lstDocument.setAdapter(adapter);
                            if (MySharedPreferences.getMySharedPreferences().getDoctorID() == doctor_id) {
                                enableSwipeToDeleteAndUndo();
                            }

                            adapter.setOnItemClickLister(new MedicalDocumentAdapter.OnItemClickLister() {
                                @Override
                                public void itemClicked(View view, int position) {
                                    String type = list.get(position).getFilepath().substring(list.get(position).getFilepath().length() - 3);
                                    if (type.equalsIgnoreCase("pdf")) {
                                        Intent intent = new Intent();
                                        intent.setDataAndType(Uri.parse(list.get(position).getFilepath()), "application/pdf");
                                        Intent chooserIntent = Intent.createChooser(intent, "Open Report");
                                        startActivity(chooserIntent);

                                    } else {
                                        Intent intent = new Intent(getActivity(), FullImageActivity.class);
                                        intent.putExtra("URL", list.get(position).getFilepath());
                                        startActivity(intent);
                                    }
                                }
                            });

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
                public void onFailure(@NonNull Call<DocumentListResponse> call, @NonNull Throwable t) {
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

    /*
     * for patient Document List api
     * */
    private void deleteDocumentAPI() {
        if (AppUtils.isConnectedToInternet(getActivity())) {
            txtNoData.setVisibility(View.GONE);
            txtTryAgain.setVisibility(View.GONE);
            lstDocument.setVisibility(View.VISIBLE);
            JSONObject params = new JSONObject();
            try {
                params.put("user_id", String.valueOf(MySharedPreferences.getMySharedPreferences().getDoctorID()));
                params.put("patient_user_id", String.valueOf(patient_id));
                params.put("user_device_id", MySharedPreferences.getMySharedPreferences().getDeviceId());
                params.put("access_token", MySharedPreferences.getMySharedPreferences().getAccessToken());
                params.put("id", String.valueOf(document_id));

            } catch (JSONException e) {
                e.printStackTrace();
            }
            Log.e("Deleted Document --->", params.toString());

            JsonParser jsonParser = new JsonParser();
            JsonObject object = (JsonObject) jsonParser.parse(params.toString());

            Call<GeneralResponse> call;
            call = RetrofitRestClient_Encryption.getInstance().medicalDocumentDelete_Api(object);
            if (call == null) return;

            call.enqueue(new Callback<GeneralResponse>() {
                @Override
                public void onResponse(@NonNull Call<GeneralResponse> call, @NonNull Response<GeneralResponse> response) {
                    GeneralResponse generalResponse;
                    if (response.isSuccessful()) {
                        generalResponse = response.body();
                        if (Objects.requireNonNull(generalResponse).getCode() == 200) {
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

    private void enableSwipeToDeleteAndUndo() {
        SwipeToDeleteCallback swipeToDeleteCallback = new SwipeToDeleteCallback(this) {
            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int i) {

                final int position = viewHolder.getAdapterPosition();

                adapter.removeItem(position);


            }
        };

        ItemTouchHelper itemTouchhelper = new ItemTouchHelper(swipeToDeleteCallback);
        itemTouchhelper.attachToRecyclerView(lstDocument);
    }

    //click
    @OnClick({R.id.ivBackArrow, R.id.ivRight})
    public void onViewClicked(View view) {
        switch (view.getId()) {
            case R.id.ivBackArrow:
                finish();
                AppUtils.finishFromLeftToRight(this);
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
        documentlistAPI();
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

    //delete document
    @Override
    public void onClick_VideoCall(int pos) {
        document_id = list.get(pos).getId();
        list.remove(pos);
        adapter.notifyDataSetChanged();
        deleteDocumentAPI();
    }
}
