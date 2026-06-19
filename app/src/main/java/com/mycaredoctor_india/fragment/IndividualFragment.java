package com.mycaredoctor_india.fragment;

import android.accounts.AuthenticatorException;
import android.accounts.NetworkErrorException;
import android.content.Intent;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatRadioButton;
import androidx.appcompat.widget.AppCompatTextView;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mycaredoctor_india.R;
import com.mycaredoctor_india.activity.DashBoardActivity;
import com.mycaredoctor_india.model.SelectHospitalResponse;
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
import butterknife.Unbinder;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class IndividualFragment extends BaseFragment {
    private Unbinder unbinder;
    @BindView(R.id.txt_hospital_name)
    AppCompatTextView txt_name;
    @BindView(R.id.txt_address)
    AppCompatTextView txt_address;
    @BindView(R.id.rb_hospital)
    AppCompatRadioButton rb_hospital;

    @Override
    public View onCreateFragmentView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_individual, container, false);
        unbinder = ButterKnife.bind(this, view);
        txt_name.setText(MySharedPreferences.getMySharedPreferences().getClinicName());
        txt_address.setText(MySharedPreferences.getMySharedPreferences().getAddress());
        if (MySharedPreferences.getMySharedPreferences().getAccositedType().equalsIgnoreCase("Individual")) {
            rb_hospital.setChecked(true);
        }
        return view;
    }

    @OnClick({R.id.btn_submit})
    public void onViewClicked(View view) {

        if(rb_hospital.isChecked()){
            selecthospital();
        }else {
            showSnackBar(getActivity(), getResources().getString(R.string.please_select_clinic));
        }


    }

    private void selecthospital() {
        if (AppUtils.isConnectedToInternet(getActivity())) {
            showProgressDialog(getActivity());
            JSONObject params = new JSONObject();
            try {
                params.put("access_token", String.valueOf(MySharedPreferences.getMySharedPreferences().getAccessToken()));
                params.put("user_device_id", MySharedPreferences.getMySharedPreferences().getDeviceId());
                params.put("user_id", String.valueOf(MySharedPreferences.getMySharedPreferences().getDoctorID()));
                params.put("lang", "en");
            } catch (JSONException e) {
                e.printStackTrace();
            }
            Log.e("selecthospital --->", params.toString());

            JsonParser jsonParser = new JsonParser();
            JsonObject object = (JsonObject) jsonParser.parse(params.toString());

            Call<SelectHospitalResponse> call;
            call = RetrofitRestClient_Encryption.getInstance().selectHospital_clinic(object);
            if (call == null) return;

            call.enqueue(new Callback<SelectHospitalResponse>() {
                @Override
                public void onResponse(@NonNull Call<SelectHospitalResponse> call, @NonNull Response<SelectHospitalResponse> response) {
                    hideProgressDialog();
                    SelectHospitalResponse selectHospitalResponse;
                    if (response.isSuccessful()) {
                        selectHospitalResponse = response.body();
                        if (Objects.requireNonNull(selectHospitalResponse).getCode() == 200) {
                            Toast.makeText(getActivity(), selectHospitalResponse.getMessage(), Toast.LENGTH_LONG).show();
                            MySharedPreferences.getMySharedPreferences().setHospitalId(selectHospitalResponse.getHospitalId());
                            MySharedPreferences.getMySharedPreferences().setAccositedType(selectHospitalResponse.getHospitalType());
                            Intent intent = new Intent(getActivity(), DashBoardActivity.class);
                            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                            startActivity(intent);
                            getActivity().finish();

                        } else if (Objects.requireNonNull(selectHospitalResponse).getCode() == 999) {
                            Toast.makeText(getActivity(), getResources().getString(R.string.unauthorize_attempt), Toast.LENGTH_LONG).show();
                            logout();
                        }
                    } else {
                        showSnackBar(getActivity(), response.message());
                    }
                }

                @Override
                public void onFailure(@NonNull Call<SelectHospitalResponse> call, @NonNull Throwable t) {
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

}
