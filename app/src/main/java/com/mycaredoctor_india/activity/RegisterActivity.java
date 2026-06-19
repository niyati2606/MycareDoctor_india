package com.mycaredoctor_india.activity;

import android.accounts.AuthenticatorException;
import android.accounts.NetworkErrorException;
import android.content.Intent;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.core.content.ContextCompat;
import androidx.appcompat.widget.AppCompatEditText;
import androidx.appcompat.widget.AppCompatSpinner;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.recyclerview.widget.LinearLayoutManager;
import android.text.Html;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.method.LinkMovementMethod;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.hbb20.CountryCodePicker;
import com.mycaredoctor_india.R;
import com.mycaredoctor_india.adaptor.CityListAdapter;
import com.mycaredoctor_india.adaptor.CountryListAdapter;
import com.mycaredoctor_india.adaptor.HospitalSpinnerAdapter;
import com.mycaredoctor_india.adaptor.SpecialityAdaptor;
import com.mycaredoctor_india.adaptor.StateListAdapter;
import com.mycaredoctor_india.dialog.HospitalSelectionDialog;
import com.mycaredoctor_india.dialog.TermsDialog;
import com.mycaredoctor_india.model.CityResponse.CityList;
import com.mycaredoctor_india.model.CityResponse.CityResponse;
import com.mycaredoctor_india.model.CountryResponse.CountryList;
import com.mycaredoctor_india.model.CountryResponse.CountryResponse;
import com.mycaredoctor_india.model.GeneralResponse;
import com.mycaredoctor_india.model.HospitalResponse.HospitalList;
import com.mycaredoctor_india.model.HospitalResponse.HospitalResponse;
import com.mycaredoctor_india.model.SpecialityResponse;
import com.mycaredoctor_india.model.StateResponse.StateList;
import com.mycaredoctor_india.model.StateResponse.StateResponse;
import com.mycaredoctor_india.model.TermsResponse;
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


public class RegisterActivity extends BaseActivity {
    @BindView(R.id.iv_check)
    ImageView iv_check;
    boolean clicked = false;
    @BindView(R.id.et_name)
    EditText etName;
    @BindView(R.id.et_email)
    EditText etEmail;
    @BindView(R.id.et_mobile)
    EditText etMobile;
    @BindView(R.id.et_password)
    EditText etPassword;
    @BindView(R.id.et_con_pass)
    EditText etConPass;
    @BindView(R.id.txt_aggree)
    TextView txtAggree;
    @BindView(R.id.txt_terms)
    TextView txtTerms;
    @BindView(R.id.txt_and)
    TextView txtAnd;
    @BindView(R.id.txt_privacy)
    TextView txtPrivacy;
    @BindView(R.id.btn_redister)
    Button btnRedister;
    @BindView(R.id.txt_login)
    TextView txtLogin;
    TermsDialog termsDialog;
    @BindView(R.id.btn_hospital)
    AppCompatTextView btnHospital;
    @BindView(R.id.btn_individual)
    AppCompatTextView btnIndividual;
    @BindView(R.id.et_clinic_name)
    EditText etClinicName;
    @BindView(R.id.spnCountry)
    AppCompatSpinner spnCountry;
    @BindView(R.id.spnState)
    AppCompatSpinner spnState;
    @BindView(R.id.spnCity)
    AppCompatSpinner spnCity;
    @BindView(R.id.sp_expertise)
    AppCompatSpinner sp_expertise;
    boolean isselected = false;

    public ArrayList<CountryList> countryList = new ArrayList<>();
    public ArrayList<StateList> stateList = new ArrayList<>();
    public ArrayList<CityList> cityList = new ArrayList<>();
    public ArrayList<SpecialityResponse.Datum> speciality_lit = new ArrayList<>();
    ArrayList<HospitalList> hospitalLists = new ArrayList<>();

    public ArrayList<Integer> selectedList = new ArrayList<>();

    public static String isSelect = "Individual";
    public static String isAgree = "UnSelected";

    public String strCountryID = "", strCountryName = "", strStateID = "", strStateName = "", strCityID = "", strCityName = "", str_expertiseID = "", str_expertiseName = "";

    @BindView(R.id.llClinic_name)
    LinearLayout llClinicName;
    @BindView(R.id.llHospital)
    LinearLayout llHospital;
    @BindView(R.id.txt_select_hospital)
    AppCompatTextView txtSelectHospital;
    @BindView(R.id.et_degree)
    AppCompatEditText et_degree;
    @BindView(R.id.et_consultanfee)
    AppCompatEditText et_consultanfee;
    @BindView(R.id.et_reportfee)
    AppCompatEditText et_reportfee;


    HospitalSelectionDialog hospitalSelectionDialog;

    String selected_country_code = "+91", selected_country_code_name = "IN";
    @BindView(R.id.countrypicker)
    CountryCodePicker countrypicker;
    @BindView(R.id.et_clinic_address)
    AppCompatEditText et_clinic_address;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);
        ButterKnife.bind(this);
        initView();

        countrypicker.setOnCountryChangeListener(new CountryCodePicker.OnCountryChangeListener() {
            @Override
            public void onCountrySelected() {
                selected_country_code = countrypicker.getSelectedCountryCodeWithPlus();
                selected_country_code_name = countrypicker.getSelectedCountryNameCode();
            }
        });

    }

    private void initView() {
        termsDialog = new TermsDialog(this);
        termsDialog.setCancelable(false);
        countrypicker.setCcpClickable(false);
        llHospital.setVisibility(View.GONE);
        llClinicName.setVisibility(View.VISIBLE);

        hospitalSelectionDialog = new HospitalSelectionDialog(this);

     //   countryApi();
       stateApi();
     //   speiality();

        sp_expertise.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position > 0) {
                    SpecialityResponse.Datum list = speciality_lit.get(position - 1);
                    str_expertiseID = String.valueOf(list.getId());
                    str_expertiseName = list.getDrExpertise();
                    //    stateApi();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
        spnCountry.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position > 0) {
                    CountryList list = countryList.get(position - 1);
                    strCountryID = String.valueOf(list.getId());
                    strCountryName = list.getName();
                    stateApi();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });


        spnState.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position > 0) {
                    StateList list = stateList.get(position - 1);
                    strStateID = String.valueOf(list.getId());
                    MySharedPreferences.getMySharedPreferences().setStateId(strStateID);
                    strStateName = list.getName();
                    cityApi();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

        spnCity.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position > 0) {
                    CityList list = cityList.get(position - 1);
                    strCityID = String.valueOf(list.getId());
                    MySharedPreferences.getMySharedPreferences().setCityId(strCityID);
                    strCityName = list.getName();
                    if (isSelect.equalsIgnoreCase("Hospital")) {
                        txtSelectHospital.setText(getResources().getString(R.string.select_Hospital));
                        hospitalApi();
                    }
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });
        sp_expertise.setAdapter(new SpecialityAdaptor(getActivity(), speciality_lit));
        spnState.setAdapter(new StateListAdapter(getActivity(), stateList));
        spnCity.setAdapter(new CityListAdapter(getActivity(), cityList));

    }

    @RequiresApi(api = Build.VERSION_CODES.M)
    @OnClick({R.id.iv_check, R.id.btn_redister, R.id.txt_login, R.id.txt_terms, R.id.btn_hospital, R.id.btn_individual,
            R.id.txt_privacy, R.id.txt_select_hospital})
    public void onViewClicked(View view) {
        switch (view.getId()) {
            case R.id.btn_hospital:
                isSelect = "Hospital";
                btnHospital.setBackground(ContextCompat.getDrawable(getActivity(), R.drawable.btn_left_side_rounded_corner_blue));
                btnIndividual.setBackground(ContextCompat.getDrawable(getActivity(), R.drawable.btn_right_side_rounded_corner_transparent));
                btnHospital.setTextColor(getColor(R.color.white));
                btnIndividual.setTextColor(getColor(R.color.colorPrimary));
                llHospital.setVisibility(View.VISIBLE);
                llClinicName.setVisibility(View.GONE);
                break;

            case R.id.btn_individual:
                isSelect = "Individual";
                btnHospital.setBackground(ContextCompat.getDrawable(getActivity(), R.drawable.btn_left_side_rounded_corner_transparent));
                btnIndividual.setBackground(ContextCompat.getDrawable(getActivity(), R.drawable.btn_right_side_rounded_corner_blue));
                btnHospital.setTextColor(getColor(R.color.colorPrimary));
                btnIndividual.setTextColor(getColor(R.color.white));
                llHospital.setVisibility(View.GONE);
                llClinicName.setVisibility(View.VISIBLE);
                break;

            case R.id.iv_check:
                if (clicked) {
                    clicked = false;
                    iv_check.setImageResource(R.drawable.right);
                    isAgree = "Selected";
                } else {
                    clicked = true;
                    iv_check.setImageResource(R.drawable.reminder);
                    isAgree = "UnSelected";
                }

                break;

            case R.id.btn_redister:
                if (signUpValidation()) {

                    if (individualSignUpValidation()) {
                        sendOTP();
                    }
                }
                break;
            case R.id.txt_login:
                Intent logIntent = new Intent(RegisterActivity.this, LoginActivity.class);
                startActivity(logIntent);
                AppUtils.finishFromLeftToRight(RegisterActivity.this);
                break;

            case R.id.txt_terms:
                termsApi("terms-and-conditions_doctor");
                break;

            case R.id.txt_privacy:
                termsApi("privacy_policy_doctor");
                break;

            case R.id.txt_select_hospital:
                if (spnCity.getSelectedItemPosition() < 1) {

                } else {
                    showHospitalDialog();
                }
                break;

        }
    }

    private static String removeLastChar(String str) {
        return str.substring(0, str.length() - 1);
    }

    private void showHospitalDialog() {
        hospitalSelectionDialog.show();
        hospitalSelectionDialog.btnSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ArrayList<Integer> list = new ArrayList<>();
                for (int i = 0; i < hospitalLists.size(); i++) {
                    if (hospitalLists.get(i).isSelected() == true) {
                        isselected = true;
                        list.add(Integer.valueOf(hospitalLists.get(i).getId()));
                    }
                }

                if (list.size() != 0) {
                    StringBuilder sb = new StringBuilder();
                    for (int i = 0; i < hospitalLists.size(); i++) {
                        if (hospitalLists.get(i).isSelected()) {
                            //  txtSelectHospital.setText(hospitalLists.get(i).getHospitalName());
                            sb.append(hospitalLists.get(i).getHospitalName());
                            sb.append(",");
                        }
                    }

                    String showslectedHName = String.valueOf(sb);
                    txtSelectHospital.setTextColor(getResources().getColor(R.color.black));
                    txtSelectHospital.setText(removeLastChar(showslectedHName));
                    hospitalSelectionDialog.dismiss();
                } else {
                    /***check validation***/
                    AppUtils.showAlertDialog(getActivity(), getResources().getString(R.string.please_select_hospital));
                }
            }
        });


        hospitalSelectionDialog.btnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                hospitalSelectionDialog.dismiss();
            }
        });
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

    /*
     * for Country Api
     * */
    private void countryApi() {
        if (AppUtils.isConnectedToInternet(getActivity())) {
            showProgressDialog(RegisterActivity.this);
            JSONObject params=new JSONObject();
            try {
                params.put("user_device_id", MySharedPreferences.getMySharedPreferences().getDeviceId());
            } catch (JSONException e) {
                e.printStackTrace();
            }
            JsonParser jsonParser = new JsonParser();
            JsonObject object = (JsonObject) jsonParser.parse(params.toString());

            Call<CountryResponse> call;
            call = RetrofitRestClient_Encryption.getInstance().getCountry_Api(object);
            if (call == null) return;
            call.enqueue(new Callback<CountryResponse>() {
                @Override
                public void onResponse(@NonNull Call<CountryResponse> call, @NonNull Response<CountryResponse> response) {
                    hideProgressDialog();
                    CountryResponse countryResponse;
                    if (response.isSuccessful()) {
                        countryResponse = response.body();
                        if (Objects.requireNonNull(countryResponse).getCode() == 200) {
                            countryList.clear();
                            countryList.addAll(countryResponse.getData());
                            spnCountry.setAdapter(new CountryListAdapter(getActivity(), countryResponse.getData()));

                        } else if (Objects.requireNonNull(countryResponse).getCode() == 999) {
                            Toast.makeText(getActivity(), getResources().getString(R.string.unauthorize_attempt), Toast.LENGTH_LONG).show();
                            logout();
                        }
                    } else {
                        showSnackBar(getActivity(), response.message());
                    }
                }

                @Override
                public void onFailure(@NonNull Call<CountryResponse> call, @NonNull Throwable t) {
                    hideProgressDialog();
                    getMethodFailure(t);
                }
            });

        } else {
            showSnackBar(getActivity(), getString(R.string.please_check_your_network));
        }
    }

    //expertise
    private void speiality() {
        if (AppUtils.isConnectedToInternet(getActivity())) {
            showProgressDialog(RegisterActivity.this);
            JSONObject params=new JSONObject();
            try {
                params.put("user_device_id", MySharedPreferences.getMySharedPreferences().getDeviceId());
                params.put("access_token", MySharedPreferences.getMySharedPreferences().getAccessToken());
            } catch (JSONException e) {
                e.printStackTrace();
            }
            JsonParser jsonParser = new JsonParser();
            JsonObject object = (JsonObject) jsonParser.parse(params.toString());

            Call<SpecialityResponse> call;
            call = RetrofitRestClient_Encryption.getInstance().getSpeciality(object);

            if (call == null) return;

            call.enqueue(new Callback<SpecialityResponse>() {
                @Override
                public void onResponse(@NonNull Call<SpecialityResponse> call, @NonNull Response<SpecialityResponse> response) {
                    hideProgressDialog();
                    SpecialityResponse stateResponse;
                    if (response.isSuccessful()) {
                        stateResponse = response.body();
                        if (Objects.requireNonNull(stateResponse).getCode() == 200) {
                            speciality_lit.addAll(stateResponse.getData());
                            sp_expertise.setAdapter(new SpecialityAdaptor(getActivity(), stateResponse.getData()));

                        } else if (Objects.requireNonNull(stateResponse).getCode() == 999) {
                            Toast.makeText(getActivity(), getResources().getString(R.string.unauthorize_attempt), Toast.LENGTH_LONG).show();
                            logout();
                        }
                    } else {
                        showSnackBar(getActivity(), response.message());
                    }
                }

                @Override
                public void onFailure(@NonNull Call<SpecialityResponse> call, @NonNull Throwable t) {
                    hideProgressDialog();
                    getMethodFailure(t);
                }
            });

        } else {
            showSnackBar(getActivity(), getString(R.string.please_check_your_network));
        }
    }

    /* for state api */
    private void stateApi() {
        if (AppUtils.isConnectedToInternet(getActivity())) {
            showProgressDialog(RegisterActivity.this);
          //  HashMap<String, String> params = new HashMap<>();
            JSONObject params=new JSONObject();
            try {
                params.put("user_device_id", MySharedPreferences.getMySharedPreferences().getDeviceId());
                params.put("country_id", "1");
            } catch (JSONException e) {
                e.printStackTrace();
            }
            JsonParser jsonParser = new JsonParser();
            JsonObject object = (JsonObject) jsonParser.parse(params.toString());

            Call<StateResponse> call;
            call = RetrofitRestClient_Encryption.getInstance().getState_Api(object);

            if (call == null) return;

            call.enqueue(new Callback<StateResponse>() {
                @Override
                public void onResponse(@NonNull Call<StateResponse> call, @NonNull Response<StateResponse> response) {
                    hideProgressDialog();
                    StateResponse stateResponse;
                    if (response.isSuccessful()) {
                        stateResponse = response.body();
                        if (Objects.requireNonNull(stateResponse).getCode() == 200) {
                            stateList.clear();
                            stateList.addAll(stateResponse.getData());
                            spnState.setAdapter(new StateListAdapter(getActivity(), stateResponse.getData()));
                            speiality();
                        } else if (Objects.requireNonNull(stateResponse).getCode() == 999) {
                            Toast.makeText(getActivity(), getResources().getString(R.string.unauthorize_attempt), Toast.LENGTH_LONG).show();
                            logout();
                        }
                    } else {
                        showSnackBar(getActivity(), response.message());
                    }
                }

                @Override
                public void onFailure(@NonNull Call<StateResponse> call, @NonNull Throwable t) {
                    hideProgressDialog();
                    getMethodFailure(t);
                }
            });

        } else {
            showSnackBar(getActivity(), getString(R.string.please_check_your_network));
        }
    }

    /* for city api */
    private void cityApi() {
        if (AppUtils.isConnectedToInternet(getActivity())) {
            showProgressDialog(RegisterActivity.this);
            JSONObject params=new JSONObject();
            try {
                params.put("state_id", strStateID);
                params.put("country_id", "1");
                params.put("user_device_id", MySharedPreferences.getMySharedPreferences().getDeviceId());
            } catch (JSONException e) {
                e.printStackTrace();
            }
            JsonParser jsonParser = new JsonParser();
            JsonObject object = (JsonObject) jsonParser.parse(params.toString());

            Call<CityResponse> call;
            call = RetrofitRestClient_Encryption.getInstance().getCity_Api(object);

            if (call == null) return;

            call.enqueue(new Callback<CityResponse>() {
                @Override
                public void onResponse(@NonNull Call<CityResponse> call, @NonNull Response<CityResponse> response) {
                    hideProgressDialog();
                    CityResponse cityResponse;
                    if (response.isSuccessful()) {
                        cityResponse = response.body();
                        if (Objects.requireNonNull(cityResponse).getCode() == 200) {
                            cityList.clear();
                            cityList.addAll(cityResponse.getData());
                            spnCity.setAdapter(new CityListAdapter(getActivity(), cityResponse.getData()));

                        } else if (Objects.requireNonNull(cityResponse).getCode() == 999) {
                            Toast.makeText(getActivity(), getResources().getString(R.string.unauthorize_attempt), Toast.LENGTH_LONG).show();
                            logout();
                        }
                    } else {
                        showSnackBar(getActivity(), response.message());
                    }
                }

                @Override
                public void onFailure(@NonNull Call<CityResponse> call, @NonNull Throwable t) {
                    hideProgressDialog();
                    getMethodFailure(t);
                }
            });

        } else {
            showSnackBar(getActivity(), getString(R.string.please_check_your_network));
        }
    }

    /*
     * for ic_hospital.png List api
     * */
    private void hospitalApi() {
        if (AppUtils.isConnectedToInternet(getActivity())) {
            HashMap<String, String> params = new HashMap<>();
            params.put("user_device_id", MySharedPreferences.getMySharedPreferences().getDeviceId());
            params.put("city_id", strCityID);
            params.put("state_id", strStateID);
            Call<HospitalResponse> call;
            call = RetrofitRestClient.getInstance().getHospital_Api(params);
            if (call == null) return;
            call.enqueue(new Callback<HospitalResponse>() {
                @Override
                public void onResponse(@NonNull Call<HospitalResponse> call, @NonNull Response<HospitalResponse> response) {
                    HospitalResponse hospitalResponse;
                    hospitalSelectionDialog.lstHospital.setVisibility(View.VISIBLE);
                    hospitalSelectionDialog.txtNoData.setVisibility(View.GONE);
                    if (response.isSuccessful()) {
                        hospitalLists.clear();
                        hospitalResponse = response.body();
                        if (Objects.requireNonNull(hospitalResponse).getCode() == 200) {
                            hospitalLists.addAll(hospitalResponse.getData());
                            hospitalSelectionDialog.lstHospital.setLayoutManager(new LinearLayoutManager(RegisterActivity.this));
                            hospitalSelectionDialog.lstHospital.setAdapter(new HospitalSpinnerAdapter(RegisterActivity.this, hospitalLists/*, RegisterActivity.this*/));

                        } else if (Objects.requireNonNull(hospitalResponse).getCode() == 999) {
                            Toast.makeText(getActivity(), getResources().getString(R.string.unauthorize_attempt), Toast.LENGTH_LONG).show();
                            logout();
                        } else {
                            hospitalSelectionDialog.lstHospital.setVisibility(View.GONE);
                            hospitalSelectionDialog.txtNoData.setText(hospitalResponse.getMessage());
                            hospitalSelectionDialog.txtNoData.setVisibility(View.VISIBLE);
                        }

                    } else {
                        showSnackBar(getActivity(), response.message());
                    }
                }

                @Override
                public void onFailure(@NonNull Call<HospitalResponse> call, @NonNull Throwable t) {
                    getMethodFailure(t);
                }
            });

        } else {
            showSnackBar(getActivity(), getString(R.string.please_check_your_network));
        }
    }

    /*
     * for Terms and Conditions & Privacy Policy Api
     * */
    private void termsApi(String slug) {
        if (AppUtils.isConnectedToInternet(getActivity())) {
            showProgressDialog(RegisterActivity.this);
            JSONObject params=new JSONObject();
            try {
                params.put("slug", slug);
                params.put("user_device_id", MySharedPreferences.getMySharedPreferences().getDeviceId());
            } catch (JSONException e) {
                e.printStackTrace();
            }
            Log.e("Privacy_Policy--->",params.toString());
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
                                termsDialog.txtTitle.setText(termsResponse.getData().getTitle());
                                Spanned result;
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                                    result = Html.fromHtml(termsResponse.getData().getContent(), Html.FROM_HTML_MODE_LEGACY);
                                } else {
                                    result = Html.fromHtml(termsResponse.getData().getContent());
                                }
                                termsDialog.txtTerms.setText(result);
                                termsDialog.txtTerms.setMovementMethod(LinkMovementMethod.getInstance());
                                termsDialog.txtTerms.setLinkTextColor(Color.BLUE);
                                termsDialog.show();
                                /*termsDialog.btnOk.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View v) {
                                        clicked = false;
                                        iv_check.setImageResource(R.drawable.right);
                                        isAgree = "Selected";
                                        termsDialog.dismiss();
                                    }
                                });
*/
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

    //send otp
    private void sendOTP() {
        if (AppUtils.isConnectedToInternet(getActivity())) {
            showProgressDialog(RegisterActivity.this);
            JSONObject params=new JSONObject();
            try {
                params.put("mobile_no", selected_country_code + AppUtils.getText(etMobile));
                params.put("role", "Doctor");
                params.put("email", AppUtils.getText(etEmail));
            } catch (JSONException e) {
                e.printStackTrace();
            }
            Log.e("Sign--->",params.toString());
            JsonParser jsonParser = new JsonParser();
            JsonObject object = (JsonObject) jsonParser.parse(params.toString());

            Call<GeneralResponse> call;
            call = RetrofitRestClient_Encryption.getInstance().getOtpSendApi(object);
            if (call == null) return;

            call.enqueue(new Callback<GeneralResponse>() {
                @Override
                public void onResponse(@NonNull Call<GeneralResponse> call, @NonNull Response<GeneralResponse> response) {
                    hideProgressDialog();
                    GeneralResponse generalResponse;
                    if (response.isSuccessful()) {
                        generalResponse = response.body();
                        if (Objects.requireNonNull(generalResponse).getCode() == 200) {
                            Toast.makeText(RegisterActivity.this, generalResponse.getMessage(), Toast.LENGTH_SHORT).show();

                            for (int i = 0; i < hospitalLists.size(); i++) {
                                if (hospitalLists.get(i).isSelected() == true) {
                                    selectedList.add(Integer.valueOf(hospitalLists.get(i).getId()));
                                }
                            }
                            Bundle b = new Bundle();
                            b.putSerializable("HOSPITAL_LIST", (Serializable) selectedList);
                            Intent intent = new Intent(RegisterActivity.this, VerifyActivity.class);
                            intent.putExtra("INTENT", "SIGNUP");
                            if (selectedList.size() == 0)
                                intent.putExtra("ROLE", "Individual");
                            else
                                intent.putExtra("ROLE", isSelect);
                            intent.putExtra("NAME", AppUtils.getText(etName));
                            intent.putExtra("ADDRESS", AppUtils.getText(et_clinic_address));
                            intent.putExtra("EMAIL", AppUtils.getText(etEmail));
                            intent.putExtra("PHONENUM", AppUtils.getText(etMobile));
                            intent.putExtra("EXPERTISE", str_expertiseID);
                            intent.putExtra("COUNTRY", "1");
                            intent.putExtra("STATE", strStateID);
                            intent.putExtra("CITY", strCityID);
                            intent.putExtra("DEGREE", AppUtils.getText(et_degree));
                            intent.putExtra("CONSULTANT_FEE", AppUtils.getText(et_consultanfee));
                            intent.putExtra("REPORT_FEE", AppUtils.getText(et_reportfee));
                            intent.putExtra("PASSWORD", AppUtils.getText(etPassword));
                            intent.putExtra("CONFIRMPASSWORD", AppUtils.getText(etConPass));
                            intent.putExtra("CLINICNAME", AppUtils.getText(etClinicName));
                            intent.putExtra("COUNTRY_CODE", selected_country_code);
                            intent.putExtra("COUNTRY_NAME", selected_country_code_name);
                            intent.putExtras(b);
                            startActivity(intent);
                            AppUtils.startFromRightToLeft(RegisterActivity.this);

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

    //validation
    private boolean individualSignUpValidation() {
        if (TextUtils.isEmpty(AppUtils.getText(etPassword))) {
            showSnackBar(getActivity(), getString(R.string.please_enter_password));
            return false;
        } else if (etPassword.length() < 8) {
            showSnackBar(getActivity(), getString(R.string.password_max));
            return false;
        } else if (TextUtils.isEmpty(AppUtils.getText(etConPass))) {
            showSnackBar(getActivity(), getString(R.string.please_enter_confirm_password));
            return false;
        } else if (!AppUtils.getText(etPassword).matches(AppUtils.getText(etConPass))) {
            showSnackBar(this, getString(R.string.password_not_Same));
            return false;
        } else if (isAgree.equals("UnSelected")) {
            showSnackBar(this, getString(R.string.please_agree_terms));
            return false;
        } else {
            return true;
        }
    }

    //validation
    private boolean hospitalSignUpValidation() {
        if (TextUtils.isEmpty(AppUtils.getText(etPassword))) {
            showSnackBar(getActivity(), getString(R.string.please_enter_password));
            return false;
        } else if (TextUtils.isEmpty(AppUtils.getText(etConPass))) {
            showSnackBar(getActivity(), getString(R.string.please_enter_confirm_password));
            return false;
        } else if (!(AppUtils.getText(etPassword).equals(AppUtils.getText(etConPass)))) {
            showSnackBar(this, getString(R.string.password_not_Same));
            return false;
        } else if (isAgree.equals("UnSelected")) {
            showSnackBar(this, getString(R.string.please_agree_terms));
            return false;
        } else {
            return true;
        }
    }


    /***check validation***/
    private boolean signUpValidation() {
        if (TextUtils.isEmpty(AppUtils.getText(etName))) {
            showSnackBar(getActivity(), getString(R.string.please_enter_name));
            return false;
        } else if (TextUtils.isEmpty(AppUtils.getText(etEmail))) {
            showSnackBar(getActivity(), getString(R.string.please_enter_email_id));
            return false;
        } else if (!AppUtils.isEmailValid(AppUtils.getText(etEmail))) {
            showSnackBar(getActivity(), getString(R.string.please_enter_valid_email));
            return false;
        } else if (TextUtils.isEmpty(AppUtils.getText(etMobile))) {
            showSnackBar(getActivity(), getString(R.string.please_enter_mobile));
            return false;
        } else if (etMobile.length() < 10) {
            showSnackBar(getActivity(), getString(R.string.please_enter_mobile_max));
            return false;
        } else if (sp_expertise.getSelectedItemPosition() < 1) {
            showSnackBar(getActivity(), getString(R.string.please_enter_expertise));
            return false;
        } else if (TextUtils.isEmpty(AppUtils.getText(et_degree))) {
            showSnackBar(getActivity(), getString(R.string.please_enter_degree));
            return false;
        } else if (TextUtils.isEmpty(AppUtils.getText(et_consultanfee))) {
            showSnackBar(getActivity(), getString(R.string.please_enter_consultant_fee));
            return false;
        } else if (spnState.getSelectedItemPosition() < 1) {
            showSnackBar(getActivity(), getString(R.string.please_enter_state));
            return false;
        } else if (spnCity.getSelectedItemPosition() < 1) {
            showSnackBar(getActivity(), getString(R.string.please_enter_city));
            return false;
        }else if (TextUtils.isEmpty(AppUtils.getText(etClinicName))) {
            showSnackBar(getActivity(), getString(R.string.please_enter_clinicName));
            return false;
        }
        else if (TextUtils.isEmpty(AppUtils.getText(et_clinic_address))) {
            showSnackBar(getActivity(), getString(R.string.please_enter_clinicaddress));
            return false;
        }
        else {
            return true;
        }

    }

    //back pressed
    @Override
    public void onBackPressed() {
        super.onBackPressed();
        Intent i = new Intent(this, LoginActivity.class);
        startActivity(i);
        finish();
        AppUtils.finishFromLeftToRight(getActivity());
    }

}
