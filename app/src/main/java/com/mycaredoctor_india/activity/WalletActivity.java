package com.mycaredoctor_india.activity;

import android.accounts.AuthenticatorException;
import android.accounts.NetworkErrorException;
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
import com.mycaredoctor_india.model.WalletResponse.Transaction;
import com.mycaredoctor_india.model.WalletResponse.WalletResponse;
import com.mycaredoctor_india.R;
import com.mycaredoctor_india.adaptor.PaymentAdapter;
import com.mycaredoctor_india.dialog.TockenDialog;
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

public class WalletActivity extends BaseActivity {

    @BindView(R.id.txt_header_title)
    AppCompatTextView txtHeaderTitle;
    @BindView(R.id.txt_wallet_balance)
    AppCompatTextView txtWalletBalance;
    @BindView(R.id.lstPayment)
    RecyclerView lstPayment;
    @BindView(R.id.txt_no_data)
    AppCompatTextView txtNoData;
    @BindView(R.id.txtTryAgain)
    AppCompatTextView txtTryAgain;
    /*@BindView(R.id.swipeRefreshLayout)
    SwipeRefreshLayout swipeRefreshLayout;*/
    ArrayList<Transaction> list = new ArrayList<>();
    PaymentAdapter paymentAdapter;

    TockenDialog dialog;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_wallet);
        ButterKnife.bind(this);
        initView();
    }

    private void initView() {
        dialog = new TockenDialog(this);
        txtHeaderTitle.setText(R.string.my_Wallet);

        myWalletAPI();

        /*swipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                txtNoData.setVisibility(View.VISIBLE);
                txtTryAgain.setVisibility(View.VISIBLE);
                list.clear();
                swipeRefreshLayout.setRefreshing(false);
                myWalletAPI();
            }
        });*/
    }


    /*
     * for patient Document List api
     * */
    private void myWalletAPI() {
        if (AppUtils.isConnectedToInternet(getActivity())) {
            showProgressDialog(WalletActivity.this);
            txtNoData.setVisibility(View.GONE);
            txtTryAgain.setVisibility(View.GONE);
            lstPayment.setVisibility(View.VISIBLE);

            JSONObject params = new JSONObject();
            try {
                params.put("user_id", MySharedPreferences.getMySharedPreferences().getDoctorID()).toString();
                params.put("access_token", MySharedPreferences.getMySharedPreferences().getAccessToken());
                params.put("user_device_id",MySharedPreferences.getMySharedPreferences().getDeviceId());
                params.put("role", "Doctor");
            } catch (JSONException e) {
                e.printStackTrace();
            }
            Log.e("Wallet --->", params.toString());

            JsonParser jsonParser = new JsonParser();
            JsonObject object = (JsonObject) jsonParser.parse(params.toString());

            Call<WalletResponse> call;
            call = RetrofitRestClient_Encryption.getInstance().myWallet_Api(object);

            if (call == null) return;

            call.enqueue(new Callback<WalletResponse>() {
                @Override
                public void onResponse(@NonNull Call<WalletResponse> call, @NonNull Response<WalletResponse> response) {
                    try {
                        hideProgressDialog();
                        WalletResponse listResponse;
                        if (response.isSuccessful()) {
                            listResponse = response.body();
                            if (Objects.requireNonNull(listResponse).getCode() == 200) {
                                lstPayment.setVisibility(View.VISIBLE);
                                txtWalletBalance.setText("₹" + listResponse.getBalance());
                                list.addAll(listResponse.getTransaction());
                                lstPayment.setLayoutManager(new LinearLayoutManager(WalletActivity.this));
                                paymentAdapter = new PaymentAdapter(WalletActivity.this, list);
                                lstPayment.setAdapter(paymentAdapter);
                            } else if (Objects.requireNonNull(listResponse).getCode() == 999) {
                                Toast.makeText(getActivity(), getResources().getString(R.string.unauthorize_attempt), Toast.LENGTH_LONG).show();
                                logout();
                            } else {
                                txtWalletBalance.setText("$" + listResponse.getBalance());
                                lstPayment.setVisibility(View.GONE);
                                txtNoData.setText(listResponse.getMessage());
                                txtNoData.setVisibility(View.VISIBLE);
                            }

                        } else {
                            showSnackBar(getActivity(), response.message());
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }

                @Override
                public void onFailure(@NonNull Call<WalletResponse> call, @NonNull Throwable t) {
                    hideProgressDialog();
                    getMethodFailure(t);
                }
            });

        } else {
            lstPayment.setVisibility(View.GONE);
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
                AppUtils.finishFromLeftToRight(this);
                break;
            case R.id.ivRight:
                dialog.show();
                break;
             case R.id.txtTryAgain:
                list.clear();
                myWalletAPI();
                break;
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
}
