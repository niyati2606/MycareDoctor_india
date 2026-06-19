package com.mycaredoctor_india.activity;

import android.accounts.AuthenticatorException;
import android.accounts.NetworkErrorException;
import android.content.Intent;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.appcompat.widget.AppCompatTextView;

import android.util.Log;
import android.view.View;
import android.widget.RelativeLayout;
import android.widget.Toast;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mycaredoctor_india.model.PrescriptionDetailResponse.PrescriptionDetailResponse;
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

public class PrescriptionDetailsActivity extends BaseActivity {

    @BindView(R.id.txt_drug_name)
    AppCompatTextView txtDrugName;
    @BindView(R.id.txt_assign_date)
    AppCompatTextView txtAssignDate;
    @BindView(R.id.txt_expiry_date)
    AppCompatTextView txtExpiryDate;
    @BindView(R.id.txt_dosage)
    AppCompatTextView txtDosage;
    @BindView(R.id.txt_instruction)
    AppCompatTextView txtInstruction;
    @BindView(R.id.txt_notes)
    AppCompatTextView txtNotes;
    @BindView(R.id.img_add_prescribed_by)
    AppCompatImageView imgAddPrescribedBy;
    @BindView(R.id.txt_pre_name)
    AppCompatTextView txtPreName;
    @BindView(R.id.txt_pre_speciality)
    AppCompatTextView txtPreSpeciality;
    @BindView(R.id.txt_pre_contact)
    AppCompatTextView txtPreContact;
    @BindView(R.id.rly_prescribed_By)
    RelativeLayout rlyPrescribedBy;
    @BindView(R.id.img_add_pharmacy_information)
    AppCompatImageView imgAddPharmacyInformation;
    @BindView(R.id.txt_info_name)
    AppCompatTextView txtInfoName;
    @BindView(R.id.txt_info_address)
    AppCompatTextView txtInfoAddress;
    @BindView(R.id.txt_info_contact)
    AppCompatTextView txtInfoContact;
    @BindView(R.id.rly_pharmacy_information)
    RelativeLayout rlyPharmacyInformation;
    @BindView(R.id.txt_header_title)
    AppCompatTextView txtHeaderTitle;
    boolean preAddclicked = false;
    boolean infoAddclicked = false;
    int prescription_id;
    TockenDialog dialog;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_prescription_details);
        ButterKnife.bind(this);
        initView();
        PrescriptionDetails_Api();
    }

    //initialize
    private void initView() {
        txtHeaderTitle.setText(R.string.prescription_Details);
        dialog = new TockenDialog(this);

        rlyPrescribedBy.setVisibility(View.GONE);
        rlyPharmacyInformation.setVisibility(View.GONE);

        Intent intent = getIntent();
        prescription_id =  intent.getIntExtra("ID",0);
    }

    //set details
    private void setDetails(PrescriptionDetailResponse.Data data) {
        txtDrugName.setText(data.getPrescription().getDrugName());
        txtAssignDate.setText(data.getPrescription().getStartDate());
        txtExpiryDate.setText(data.getPrescription().getExpiredDate());
        txtDosage.setText(data.getPrescription().getDosage());
        txtInstruction.setText(data.getPrescription().getInstruction());
        txtNotes.setText(data.getPrescription().getPhysicianNotes());

        txtPreName.setText(MySharedPreferences.getMySharedPreferences().getDoctorName());
        txtPreSpeciality.setText(MySharedPreferences.getMySharedPreferences().getExpertise());
        txtPreContact.setText(MySharedPreferences.getMySharedPreferences().getMobile_No());

        txtInfoName.setText(data.getPharmacyinfo().getName());
        txtInfoContact.setText(data.getPharmacyinfo().getPhone());
        txtInfoAddress.setText(data.getPharmacyinfo().getAddress());

    }

    //click
    @OnClick({R.id.ivBackArrow, R.id.ivRight, R.id.img_add_prescribed_by, R.id.rly_prescribed_By, R.id.img_add_pharmacy_information, R.id.rly_pharmacy_information})
    public void onViewClicked(View view) {
        switch (view.getId()) {
            case R.id.ivBackArrow:
                finish();
                AppUtils.finishFromLeftToRight(this);
                break;
            case R.id.ivRight:
                dialog.show();
                break;
            case R.id.img_add_prescribed_by:
                if (preAddclicked) {
                    preAddclicked = false;
                    rlyPrescribedBy.setVisibility(View.VISIBLE);
                } else {
                    preAddclicked = true;
                    rlyPrescribedBy.setVisibility(View.GONE);
                }
                break;
            case R.id.rly_prescribed_By:
                break;
            case R.id.img_add_pharmacy_information:
                if (infoAddclicked) {
                    infoAddclicked = false;
                    rlyPharmacyInformation.setVisibility(View.VISIBLE);
                } else {
                    infoAddclicked = true;
                    rlyPharmacyInformation.setVisibility(View.GONE);
                }
                break;
            case R.id.rly_pharmacy_information:
                break;
        }
    }

    /*
     * for prescription List api
     * */
    private void PrescriptionDetails_Api() {
        if (AppUtils.isConnectedToInternet(getActivity())) {
            showProgressDialog(PrescriptionDetailsActivity.this);
            JSONObject params = new JSONObject();
            try {
                params.put("user_id", String.valueOf(prescription_id));
                params.put("user_device_id", MySharedPreferences.getMySharedPreferences().getDeviceId());
                params.put("access_token", MySharedPreferences.getMySharedPreferences().getAccessToken());
                params.put("id", String.valueOf(prescription_id));

            } catch (JSONException e) {
                e.printStackTrace();
            }
            Log.e("PrescriptionDetails--->", params.toString());

            JsonParser jsonParser = new JsonParser();
            JsonObject object = (JsonObject) jsonParser.parse(params.toString());

            Call<PrescriptionDetailResponse> call;
            call = RetrofitRestClient_Encryption.getInstance().prescriptionDetail_Api(object);
            if (call == null) return;

            call.enqueue(new Callback<PrescriptionDetailResponse>() {
                @Override
                public void onResponse(@NonNull Call<PrescriptionDetailResponse> call, @NonNull Response<PrescriptionDetailResponse> response) {
                    hideProgressDialog();
                    PrescriptionDetailResponse detailResponse;
                    if (response.isSuccessful()) {
                        detailResponse = response.body();
                        if (Objects.requireNonNull(detailResponse).getCode() == 200) {

                            setDetails(detailResponse.getData());

                        }

                        else if (Objects.requireNonNull(detailResponse).getCode() == 999) {
                            Toast.makeText(getActivity(), getResources().getString(R.string.unauthorize_attempt), Toast.LENGTH_LONG).show();
                            logout();
                        }else {
                          //  showSnackBar(getActivity(), detailResponse.getMessage());
                        }

                    } else {
                        showSnackBar(getActivity(), response.message());
                    }
                }

                @Override
                public void onFailure(@NonNull Call<PrescriptionDetailResponse> call, @NonNull Throwable t) {
                    hideProgressDialog();
                   getMethodFailure(t);
                }
            });

        } else {
            showSnackBar(getActivity(), getString(R.string.please_check_your_network));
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
