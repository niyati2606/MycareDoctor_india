package com.mycaredoctor_india.activity;

import android.accounts.AuthenticatorException;
import android.accounts.NetworkErrorException;
import android.graphics.Color;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatTextView;
import android.text.Html;
import android.text.Spanned;
import android.text.method.LinkMovementMethod;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mycaredoctor_india.model.TermsResponse;
import com.mycaredoctor_india.R;
import com.mycaredoctor_india.dialog.TockenDialog;
import com.mycaredoctor_india.retrofit.RetrofitRestClient;
import com.mycaredoctor_india.retrofit.RetrofitRestClient_Encryption;
import com.mycaredoctor_india.util.AppUtils;
import com.mycaredoctor_india.util.MySharedPreferences;

import org.json.JSONException;
import org.json.JSONObject;

import java.net.SocketTimeoutException;
import java.util.HashMap;
import java.util.Objects;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TermsConditionsActivity extends BaseActivity {

    @BindView(R.id.txt_header_title)
    AppCompatTextView txtHeaderTitle;
    @BindView(R.id.txt_terms)
    AppCompatTextView txtTerms;

    TockenDialog dialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_terms_conditions);
        ButterKnife.bind(this);
        dialog = new TockenDialog(this);
        termsApi();
    }

    //terms api
    private void termsApi() {
        if (AppUtils.isConnectedToInternet(getActivity())) {
            showProgressDialog(TermsConditionsActivity.this);
            JSONObject params=new JSONObject();
            try {
                params.put("slug", "terms-and-conditions_doctor");
                params.put("user_device_id", MySharedPreferences.getMySharedPreferences().getDeviceId());
            } catch (JSONException e) {
                e.printStackTrace();
            }
            Log.e("Terms--->",params.toString());
            JsonParser jsonParser = new JsonParser();
            JsonObject object = (JsonObject) jsonParser.parse(params.toString());

            Call<TermsResponse> call;
            call = RetrofitRestClient_Encryption.getInstance().getTermsApi(object);

            if (call == null) return;

            call.enqueue(new Callback<TermsResponse>() {
                @Override
                public void onResponse(@NonNull Call<TermsResponse> call, @NonNull Response<TermsResponse> response) {
                    hideProgressDialog();
                    TermsResponse termsResponse;
                    if (response.isSuccessful()) {
                        termsResponse = response.body();
                        if (Objects.requireNonNull(termsResponse).getCode() == 200) {
                            try {
                                txtHeaderTitle.setText(termsResponse.getData().getTitle());
                                Spanned result;
                                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.N) {
                                    result = Html.fromHtml(termsResponse.getData().getContent(), Html.FROM_HTML_MODE_LEGACY);
                                } else {
                                    result = Html.fromHtml(termsResponse.getData().getContent());
                                }
                                txtTerms.setText(result);
                                txtTerms.setMovementMethod(LinkMovementMethod.getInstance());
                                txtTerms.setLinkTextColor(Color.BLUE);


                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        } else if (Objects.requireNonNull(termsResponse).getCode() == 999) {
                            Toast.makeText(getActivity(), getResources().getString(R.string.unauthorize_attempt), Toast.LENGTH_LONG).show();
                            logout();
                        } else {
                            showSnackBar(getActivity(), termsResponse.getMessage());
                        }

                    } else {
                        showSnackBar(getActivity(), response.message());
                    }
                }

                @Override
                public void onFailure(@NonNull Call<TermsResponse> call, @NonNull Throwable t) {
                    hideProgressDialog();
                    getMethodFailure(t);
                }
            });

        } else {
            showSnackBar(getActivity(), getString(R.string.please_check_your_network));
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
}
