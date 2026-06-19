package com.mycaredoctor_india.activity;

import android.accounts.AuthenticatorException;
import android.accounts.NetworkErrorException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatTextView;

import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mycaredoctor_india.model.ContactUsResponse;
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

public class ContactUsActivity extends BaseActivity {

    @BindView(R.id.txt_header_title)
    AppCompatTextView txtHeaderTitle;
    @BindView(R.id.txt_mobile)
    TextView txtMobile;
    @BindView(R.id.txt_name)
    TextView txtName;
    @BindView(R.id.txt_email)
    TextView txtEmail;
    @BindView(R.id.txt_address)
    TextView txtAddress;
    @BindView(R.id.btn_contact)
    Button btnContact;
    TockenDialog dialog;
    String phone_num,email;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_contact_us);
        ButterKnife.bind(this);
        initView();
    }

    //initialize
    private void initView() {
        dialog = new TockenDialog(this);
        txtHeaderTitle.setText(R.string.contact_Us);
        counctUsApi();
    }

    //api
    private void counctUsApi() {
        if (AppUtils.isConnectedToInternet(getActivity())) {
            showProgressDialog(ContactUsActivity.this);
            JSONObject params=new JSONObject();
            try {
                params.put("user_device_id", MySharedPreferences.getMySharedPreferences().getDeviceId());
                params.put("access_token", MySharedPreferences.getMySharedPreferences().getAccessToken());
            } catch (JSONException e) {
                e.printStackTrace();
            }
            Log.e("contact--->",params.toString());
            JsonParser jsonParser = new JsonParser();
            JsonObject object = (JsonObject) jsonParser.parse(params.toString());

            Call<ContactUsResponse> call;
            call = RetrofitRestClient_Encryption.getInstance().contactUs_Api(object);
            if (call == null) return;
            call.enqueue(new Callback<ContactUsResponse>() {
                @Override
                public void onResponse(@NonNull Call<ContactUsResponse> call, @NonNull Response<ContactUsResponse> response) {
                    hideProgressDialog();
                    ContactUsResponse contactUsResponse;
                    if (response.isSuccessful()) {
                        contactUsResponse = response.body();
                        if (Objects.requireNonNull(contactUsResponse).getCode() == 200) {
                            setData(contactUsResponse.getData());
                        } else if (Objects.requireNonNull(contactUsResponse).getCode() == 999) {
                            Toast.makeText(getActivity(), getResources().getString(R.string.unauthorize_attempt), Toast.LENGTH_LONG).show();
                            logout();
                        }
                    } else {
                        showSnackBar(getActivity(), response.message());
                    }
                }

                @Override
                public void onFailure(@NonNull Call<ContactUsResponse> call, @NonNull Throwable t) {
                    hideProgressDialog();
                    getMethodFailure(t);
                }
            });

        } else {
            showSnackBar(getActivity(), getString(R.string.please_check_your_network));
        }
    }

    //set data
    private void setData(ContactUsResponse.Data data) {
        txtName.setText(data.getName());
        txtEmail.setText(data.getEmail());
        phone_num = data.getPhone();
        email = data.getEmail();
        txtMobile.setText(phone_num);
        txtEmail.setText(email);
        txtAddress.setText(data.getAddress());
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
    @OnClick({R.id.ivBackArrow, R.id.ivRight, R.id.btn_contact,R.id.txt_mobile,R.id.txt_email})
    public void onViewClicked(View view) {
        switch (view.getId()) {
            case R.id.ivBackArrow:
                finish();
                AppUtils.finishFromLeftToRight(this);
                break;
            case R.id.ivRight:
                dialog.show();
                break;
            case R.id.btn_contact:
                Intent intent = new Intent(Intent.ACTION_DIAL);
                intent.setData(Uri.parse("tel:" + phone_num));
                startActivity(intent);
                break;
           case R.id.txt_mobile:
                Intent intent1 = new Intent(Intent.ACTION_DIAL);
                intent1.setData(Uri.parse("tel:" + phone_num));
                startActivity(intent1);
                break;
            case R.id.txt_email:
                Intent i = new Intent(Intent.ACTION_SENDTO);
                i.setData(Uri.parse("mailto:"));
                i.putExtra(Intent.EXTRA_EMAIL, new String[]{email});
                i.putExtra(Intent.EXTRA_TEXT, "");
                try {
                    startActivity(Intent.createChooser(i, ContactUsActivity.this.getString(R.string.txtWriteMailDialogTitle)));
                } catch (android.content.ActivityNotFoundException ex) {
                }
                break;

        }
    }
}
