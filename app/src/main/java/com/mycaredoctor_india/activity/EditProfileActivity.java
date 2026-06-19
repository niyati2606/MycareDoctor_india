    package com.mycaredoctor_india.activity;


import android.Manifest;
import android.accounts.AuthenticatorException;
import android.accounts.NetworkErrorException;
import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import androidx.annotation.NonNull;
import com.google.android.material.textfield.TextInputLayout;
import androidx.appcompat.widget.AppCompatEditText;
import androidx.appcompat.widget.AppCompatSpinner;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.recyclerview.widget.LinearLayoutManager;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Base64;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.AdapterView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TimePicker;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.iid.FirebaseInstanceId;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.hbb20.CountryCodePicker;
import com.mikhaellopez.circularimageview.CircularImageView;
import com.mycaredoctor_india.R;
import com.mycaredoctor_india.adaptor.CityListAdapter;
import com.mycaredoctor_india.adaptor.CountryListAdapter;
import com.mycaredoctor_india.adaptor.HospitalEditProfileAdapter;
import com.mycaredoctor_india.adaptor.SpecialityAdaptor;
import com.mycaredoctor_india.adaptor.StateListAdapter;
import com.mycaredoctor_india.chat.FireBaseConstant;
import com.mycaredoctor_india.dialog.HospitalSelectionDialog;
import com.mycaredoctor_india.dialog.TockenDialog;
import com.mycaredoctor_india.model.CityResponse.CityList;
import com.mycaredoctor_india.model.CityResponse.CityResponse;
import com.mycaredoctor_india.model.CountryResponse.CountryList;
import com.mycaredoctor_india.model.CountryResponse.CountryResponse;
import com.mycaredoctor_india.model.GeneralResponse;
import com.mycaredoctor_india.model.HospitalResponse.HospitalList;
import com.mycaredoctor_india.model.HospitalResponse.HospitalResponse;
import com.mycaredoctor_india.model.ProfileHospitalResponse;
import com.mycaredoctor_india.model.ProfileIndividual_Response;
import com.mycaredoctor_india.model.ProfileResponse;
import com.mycaredoctor_india.model.SpecialityResponse;
import com.mycaredoctor_india.model.StateResponse.StateList;
import com.mycaredoctor_india.model.StateResponse.StateResponse;
import com.mycaredoctor_india.model.UpdateProfileResponse;
import com.mycaredoctor_india.model.UserDetail;
import com.mycaredoctor_india.retrofit.RetrofitRestClient;
import com.mycaredoctor_india.retrofit.RetrofitRestClient_Encryption;
import com.mycaredoctor_india.util.AppUtils;
import com.mycaredoctor_india.util.CameraPhoto;
import com.mycaredoctor_india.util.ImageCompression;
import com.mycaredoctor_india.util.MySharedPreferences;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.Serializable;
import java.net.SocketTimeoutException;
import java.sql.Time;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import pub.devrel.easypermissions.AfterPermissionGranted;
import pub.devrel.easypermissions.EasyPermissions;
import pub.devrel.easypermissions.PermissionRequest;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class EditProfileActivity extends BaseActivity {

    private static final String TAG = "EditProfileActivity";
    @BindView(R.id.txt_header_title)
    AppCompatTextView txtHeaderTitle;
    @BindView(R.id.et_degree)
    AppCompatEditText et_degree;
    @BindView(R.id.edtName)
    AppCompatEditText edtName;
    @BindView(R.id.tv_contact)
    AppCompatTextView tvContact;
    @BindView(R.id.txtEmail)
    AppCompatTextView txtEmail;
    @BindView(R.id.edtEmail)
    AppCompatEditText edtEmail;
    @BindView(R.id.txtMobile)
    AppCompatTextView txtMobile;
    @BindView(R.id.edtMobile)
    AppCompatEditText edtMobile;
    @BindView(R.id.llMobile)
    LinearLayout llMobile;
    @BindView(R.id.txt_address)
    AppCompatTextView txtAddress;
    @BindView(R.id.btnSubmit)
    AppCompatTextView btnSubmit;
    @BindView(R.id.edtAddress)
    AppCompatEditText edtAddress;
    @BindView(R.id.txtCounter)
    AppCompatTextView txtCounter;
    @BindView(R.id.txtEndCounter)
    AppCompatTextView txtEndCounter;
    TockenDialog dialog;
    @BindView(R.id.et_morning_start_time)
    AppCompatEditText etMorningStartTime;
    @BindView(R.id.et_evening_start_time)
    AppCompatEditText etEveningStartTime;
    @BindView(R.id.et_morning_end_time)
    AppCompatEditText etMorningEndTime;
    @BindView(R.id.et_evening_end_time)
    AppCompatEditText etEveningEndTime;
    @BindView(R.id.spnCountry)
    AppCompatSpinner spnCountry;
    @BindView(R.id.spnState)
    AppCompatSpinner spnState;
    @BindView(R.id.spnCity)
    AppCompatSpinner spnCity;
    @BindView(R.id.profile_image)
    CircularImageView profileImage;
    @BindView(R.id.edtclinic_name)
    AppCompatEditText edtclinicName;
    @BindView(R.id.et_experience)
    AppCompatEditText et_experience;
    @BindView(R.id.et_consultantfee)
    AppCompatEditText et_consultantfee;
    @BindView(R.id.et_videocalling)
    AppCompatEditText et_videocalling;
    @BindView(R.id.et_reportfee)
    AppCompatEditText et_reportfee;
    @BindView(R.id.main_progress)
    ProgressBar mainProgress;
    @BindView(R.id.llHospital)
    LinearLayout llHospital;
    @BindView(R.id.llTime)
    RelativeLayout llTime;
    @BindView(R.id.llclinic_name)
    TextInputLayout llClinicName;
    @BindView(R.id.ll_clinic)
    LinearLayout ll_clinic;
    @BindView(R.id.rel_bank_details)
    RelativeLayout rel_bank_details;
    Time startTime, strMrgStartTime, strMrgEndTime, strEveSatrtTime, strEveEndTime;
    @BindView(R.id.txt_select_hospital)
    AppCompatTextView txtSelectHospital;
    @BindView(R.id.et_note)
    AppCompatEditText et_note;
    @BindView(R.id.et_branchname)
    AppCompatEditText et_branchname;
    @BindView(R.id.et_account_numb)
    AppCompatEditText et_account_numb;
    @BindView(R.id.et_ifsc_code)
    AppCompatEditText et_ifsc_code;
    @BindView(R.id.et_bank_name)
    AppCompatEditText et_bank_name;
    @BindView(R.id.countrypicker)
    CountryCodePicker countrypicker;
    @BindView(R.id.sp_expertise)
    AppCompatSpinner sp_expertise;
    private CameraPhoto cameraPhoto;
    private String userChoosenTask, picturePath = "";
    private int PICK_CAMERA_REQUEST = 2;
    private int PICK_IMAGE_REQUEST = 1;
    private static final int RC_CAMERA_PERM = 123;
    private static final int RC_WRITE_STORAGE_PERM = 124;
    private static final int RC_READ_STORAGE_PERM = 125;
    public ArrayList<CountryList> countryList = new ArrayList<>();
    public ArrayList<StateList> stateList = new ArrayList<>();
    public ArrayList<CityList> cityList = new ArrayList<>();
    CountryListAdapter countryListAdapter;
    StateListAdapter stateListAdapter;
    CityListAdapter cityListAdapter;
    DatabaseReference reference;
    public String strCountryID = "", strCountryName = "", strStateID = "", strStateName = "", strCityID = "", strCityName = "", getStateID = "", getCityID = "";
    HospitalSelectionDialog hospitalSelectionDialog;
    ProfileResponse profileResponse;
    ArrayList<HospitalList> hospitalLists = new ArrayList<>();
    List<ProfileHospitalResponse> selectedHospitalList = new ArrayList<>();
    List<ProfileIndividual_Response.Data> selectedindividualList = new ArrayList<>();
    public ArrayList<Integer> selectedList = new ArrayList<>();
    boolean progress = false;

    String encodedImage;
    String selected_country_code = "+91", selected_country_code_name = "IN", str_expertiseID = ""/*, str_expertiseName = ""*/;
    public ArrayList<SpecialityResponse.Datum> speciality_lit = new ArrayList<>();


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);
        ButterKnife.bind(this);
        initView();

        edtName.requestFocus();
        edtName.setSelection(edtName.getText().length());
        //hospitalApi();
        countrypicker.setOnCountryChangeListener(new CountryCodePicker.OnCountryChangeListener() {
            @Override
            public void onCountrySelected() {
                selected_country_code = countrypicker.getSelectedCountryCodeWithPlus();
            }
        });

        //scrolling address
        edtAddress.setOnTouchListener(new View.OnTouchListener() {

            public boolean onTouch(View v, MotionEvent event) {
                if (edtAddress.hasFocus()) {
                    v.getParent().requestDisallowInterceptTouchEvent(true);
                    switch (event.getAction() & MotionEvent.ACTION_MASK){
                        case MotionEvent.ACTION_SCROLL:
                            v.getParent().requestDisallowInterceptTouchEvent(false);
                            return true;
                    }
                }
                return false;
            }
        });
    }

    //initializez
    private void initView() {
        dialog = new TockenDialog(this);
        reference = FirebaseDatabase.getInstance().getReference();
        txtHeaderTitle.setText(R.string.edit_Profile);
        txtCounter.setText("0");
        hospitalSelectionDialog = new HospitalSelectionDialog(this);

        edtAddress.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                int length = edtAddress.length();
                String convert = String.valueOf(length);
                txtCounter.setText(convert);
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
        llClinicName.setVisibility(View.VISIBLE);
        llHospital.setVisibility(View.GONE);
        rel_bank_details.setVisibility(View.VISIBLE);

        getProfile_IndividualApi();

        sp_expertise.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position > 0) {
                    SpecialityResponse.Datum list = speciality_lit.get(position - 1);
                    str_expertiseID = String.valueOf(list.getId());
                    //str_expertiseName = list.getDrExpertise();
                    //    stateApi();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        //country spinner
        spnCountry.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position > 0) {
                    CountryList list = countryList.get(position - 1);
                    strCountryID = String.valueOf(list.getId());
                    strCountryName = list.getName();
                    stateApi(strCountryID);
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
                    try {
                        StateList list = stateList.get(position - 1);
                        strStateID = String.valueOf(list.getId());
                        strStateName = list.getName();
                        cityApi("1", strStateID);
                        //   hospitalApi();
                    } catch (Exception e) {
                    }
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
                    try {
                        CityList list = cityList.get(position - 1);
                        strCityID = String.valueOf(list.getId());
                        strCityName = list.getName();

                        if (MySharedPreferences.getMySharedPreferences().getAccositedType().equalsIgnoreCase("Hospital")) {


                            if (getCityID.equals(strCityID)) {

                            } else {
                                txtSelectHospital.setText(getResources().getString(R.string.select_Hospital));
//                                  hospitalApi();
                            }
                        }

                    } catch (Exception e) {
                    }

                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });
        sp_expertise.setAdapter(new SpecialityAdaptor(getActivity(),speciality_lit));
    }

    //expertise
    private void speiality() {
        if (AppUtils.isConnectedToInternet(getActivity())) {
            mainProgress.setVisibility(View.VISIBLE);
            JSONObject params=new JSONObject();
            try {
                params.put("user_device_id", MySharedPreferences.getMySharedPreferences().getDeviceId());
                params.put("access_token", MySharedPreferences.getMySharedPreferences().getAccessToken());
            } catch (JSONException e) {
                e.printStackTrace();
            }
            Log.e("Speciality_EP--->",params.toString());
            JsonParser jsonParser = new JsonParser();
            JsonObject object = (JsonObject) jsonParser.parse(params.toString());
            Call<SpecialityResponse> call;
            call = RetrofitRestClient_Encryption.getInstance().getSpeciality(object);

            if (call == null) return;

            call.enqueue(new Callback<SpecialityResponse>() {
                @Override
                public void onResponse(@NonNull Call<SpecialityResponse> call, @NonNull Response<SpecialityResponse> response) {
                    mainProgress.setVisibility(View.GONE);
                    SpecialityResponse stateResponse;
                    if (response.isSuccessful()) {
                        stateResponse = response.body();
                        if (Objects.requireNonNull(stateResponse).getCode() == 200) {
                            speciality_lit.addAll(stateResponse.getData());
                            sp_expertise.setAdapter(new SpecialityAdaptor(getActivity(), stateResponse.getData()));
                            //getSelectionspecialist(speciality_lit,str_expertiseName);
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
                    mainProgress.setVisibility(View.GONE);
                    getMethodFailure(t);
                }
            });

        } else {
            showSnackBar(getActivity(), getString(R.string.please_check_your_network));
        }
    }


    //individual login get profile
    private void getProfile_IndividualApi() {
        if (AppUtils.isConnectedToInternet(getActivity())) {
            progress = true;
            mainProgress.setVisibility(View.VISIBLE);
            JSONObject params = new JSONObject();
            try {
                params.put("user_id", String.valueOf(MySharedPreferences.getMySharedPreferences().getDoctorID()));
                params.put("access_token", MySharedPreferences.getMySharedPreferences().getAccessToken());
                params.put("user_device_id", MySharedPreferences.getMySharedPreferences().getDeviceId());
                params.put("role", "Doctor");
                params.put("accosited_type", "Individual");
            } catch (JSONException e) {
                e.printStackTrace();
            }
            Log.e("EditProfile --->", params.toString());

            JsonParser jsonParser = new JsonParser();
            JsonObject object = (JsonObject) jsonParser.parse(params.toString());

            Call<ProfileIndividual_Response> call;
            call = RetrofitRestClient_Encryption.getInstance().getProfile_individual(object);
            if (call == null) return;

            call.enqueue(new Callback<ProfileIndividual_Response>() {
                @Override
                public void onResponse(@NonNull Call<ProfileIndividual_Response> call, @NonNull Response<ProfileIndividual_Response> response) {
                    if (response.isSuccessful()) {
                        ProfileIndividual_Response profileIndividual_response = response.body();
                        if (Objects.requireNonNull(profileIndividual_response).getCode() == 200) {
                            setUserDataIndividual(profileIndividual_response.getData());
                            DashBoardActivity.initView(DashBoardActivity.profileImage);
                            //  countryApi();
                            stateApi("1");
                        } else if (Objects.requireNonNull(profileIndividual_response).getCode() == 999) {
                            Toast.makeText(getActivity(), getResources().getString(R.string.unauthorize_attempt), Toast.LENGTH_LONG).show();
                            logout();
                        }

                    } else {
                        mainProgress.setVisibility(View.GONE);
                        showSnackBar(getActivity(), response.message());
                    }
                }

                @Override
                public void onFailure(@NonNull Call<ProfileIndividual_Response> call, @NonNull Throwable t) {
                    mainProgress.setVisibility(View.GONE);
                    getMethodFailure(t);
                }
            });

        } else {
            showSnackBar(getActivity(), getString(R.string.please_check_your_network));
        }
    }

    //set data in individual doctor profile
    private void setUserDataIndividual(ProfileIndividual_Response.Data data) {
        edtName.setText(data.getName());
        edtEmail.setText(data.getEmail());
        edtMobile.setText(data.getPhone());
        edtAddress.setText(data.getAddress());
        strCountryID = data.getCountryId();
        strStateID = data.getStateId();
        strCityID = data.getCityId();
        getStateID = data.getStateId();
        getCityID = data.getCityId();
        et_bank_name.setText(data.getBank_name());
        et_branchname.setText(data.getBranch_name());
        et_ifsc_code.setText(data.getIfs_code());
        et_note.setText(data.getNote());
        et_account_numb.setText(data.getAc_number());
        edtclinicName.setText(data.getClinicName());
        etMorningStartTime.setText(data.getMorningStartTime());
        etMorningEndTime.setText(data.getMorningEndTime());
        etEveningStartTime.setText(data.getEveningStartTime());
        etEveningEndTime.setText(data.getEveningEndTime());
        et_consultantfee.setText(data.getConsultantFee());
        et_experience.setText(data.getExperiance());
        et_degree.setText(data.getExpertiseType());
        et_videocalling.setText(data.getVideoFee());
        et_reportfee.setText(data.getReportFee());
        Glide.with(EditProfileActivity.this)
                .load(data.getImage())
                .into(profileImage);
        String startTimeMrg = data.getMorningStartTime();
        String EndTimeMrg = data.getMorningEndTime();
        String startTimeEve = data.getEveningStartTime();
        String endTimeEve = data.getEveningEndTime();
        try {
            strMrgStartTime = Time.valueOf(startTimeMrg);
            strMrgEndTime = Time.valueOf(EndTimeMrg);
            strEveSatrtTime = Time.valueOf(startTimeEve);
            strEveEndTime = Time.valueOf(endTimeEve);
        } catch (Exception e) {

            e.printStackTrace();
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < selectedHospitalList.size(); i++) {
            sb.append(selectedHospitalList.get(i).getHospitalName());
            sb.append(",");
        }
        if (MySharedPreferences.getMySharedPreferences().getAccositedType().equalsIgnoreCase("Hospital")) {
            if (selectedHospitalList != null) {
                try {
                    String showslectedHName = String.valueOf(sb);
                    txtSelectHospital.setTextColor(getResources().getColor(R.color.black));
                    txtSelectHospital.setText(removeLastChar(showslectedHName));
                } catch (Exception e) {
                }

            } else
                txtSelectHospital.setText(getResources().getString(R.string.select_Hospital));

        }
        MySharedPreferences mySharedPreferences = MySharedPreferences.getMySharedPreferences();
        mySharedPreferences.setDoctorID(data.getId());
        mySharedPreferences.setDoctorName(data.getName());
        mySharedPreferences.setEmail(data.getEmail());
        mySharedPreferences.setMobile_No(data.getPhone());
        mySharedPreferences.setCity(data.getCity());
        mySharedPreferences.setState(data.getState());
        mySharedPreferences.setCountry(data.getCountry());
        mySharedPreferences.setAddress(data.getAddress());
        mySharedPreferences.setUserProfilePic(data.getImage());
        mySharedPreferences.setMyCareID(data.getMyCareId());
        mySharedPreferences.setClinicName(data.getClinicName());
    }

    //get profile data
    private void getProfileApi() {
        if (AppUtils.isConnectedToInternet(getActivity())) {
            progress = true;
            mainProgress.setVisibility(View.VISIBLE);
            /*HashMap<String, String> params = new HashMap<>();
            params.put("user_id", String.valueOf(MySharedPreferences.getMySharedPreferences().getDoctorID()));
            params.put("access_token", MySharedPreferences.getMySharedPreferences().getAccessToken());
            params.put("user_device_id", MySharedPreferences.getMySharedPreferences().getDeviceId());
            params.put("role", "Doctor");
            params.put("accosited_type", MySharedPreferences.getMySharedPreferences().getAccositedType());
            Call<ProfileResponse> call;
            call = RetrofitRestClient.getInstance().getProfile(params);
            if (call == null) return;
*/
            JSONObject params = new JSONObject();
            try {
                params.put("user_id",MySharedPreferences.getMySharedPreferences().getDoctorID()).toString();
                params.put("access_token", MySharedPreferences.getMySharedPreferences().getAccessToken());
                params.put("user_device_id", MySharedPreferences.getMySharedPreferences().getDeviceId());
                params.put("role", "Doctor");
                params.put("accosited_type",MySharedPreferences.getMySharedPreferences().getAccositedType());
            } catch (JSONException e) {
                e.printStackTrace();
            }
            Log.e("Profile --->", params.toString());

            JsonParser jsonParser = new JsonParser();
            JsonObject object = (JsonObject) jsonParser.parse(params.toString());

            Call<ProfileResponse> call;
            call = RetrofitRestClient_Encryption.getInstance().getProfile(object);
            if (call == null) return;

            call.enqueue(new Callback<ProfileResponse>() {
                @Override
                public void onResponse(@NonNull Call<ProfileResponse> call, @NonNull Response<ProfileResponse> response) {
                    if (response.isSuccessful()) {
                        profileResponse = response.body();
                        if (Objects.requireNonNull(profileResponse).getCode() == 200) {
                            selected_country_code = profileResponse.getData().getCountry_code();
                            selected_country_code_name = profileResponse.getData().getCountry_code_name();
                            selectedHospitalList = profileResponse.getData().getHospital();
                            for (int i = 0; i < selectedHospitalList.size(); i++) {
                                selectedList.add(Integer.valueOf(selectedHospitalList.get(i).getId()));
                            }
                            setUserData(profileResponse.getData());
                            DashBoardActivity.initView(DashBoardActivity.profileImage);
                            countryApi();
                        } else if (Objects.requireNonNull(profileResponse).getCode() == 999) {
                            Toast.makeText(getActivity(), getResources().getString(R.string.unauthorize_attempt), Toast.LENGTH_LONG).show();
                            logout();
                        }
                    } else {
                        mainProgress.setVisibility(View.GONE);
                        showSnackBar(getActivity(), response.message());
                    }
                }

                @Override
                public void onFailure(@NonNull Call<ProfileResponse> call, @NonNull Throwable t) {
                    mainProgress.setVisibility(View.GONE);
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

    /*
     * for Country Api
     * */
    private void countryApi() {
        if (AppUtils.isConnectedToInternet(getActivity())) {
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
                    CountryResponse countryResponse;
                    if (response.isSuccessful()) {
                        countryResponse = response.body();
                        if (Objects.requireNonNull(countryResponse).getCode() == 200) {
                            try {
                                countryList.addAll(countryResponse.getData());
                                countryListAdapter = new CountryListAdapter(getActivity(), countryResponse.getData());
                                spnCountry.setAdapter(countryListAdapter);

                                //   spnCountry.setSelection(Integer.parseInt(strCountryID));
                                getSelectioncountry(countryList, strCountryID);  //for set first time data

                                stateApi(strCountryID);
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        } else if (Objects.requireNonNull(countryResponse).getCode() == 999) {
                            Toast.makeText(getActivity(), getResources().getString(R.string.unauthorize_attempt), Toast.LENGTH_LONG).show();
                            logout();
                        }

                    } else {
                        mainProgress.setVisibility(View.GONE);
                        showSnackBar(getActivity(), response.message());
                    }
                }

                @Override
                public void onFailure(@NonNull Call<CountryResponse> call, @NonNull Throwable t) {
                    mainProgress.setVisibility(View.GONE);
                    getMethodFailure(t);
                }
            });

        } else {
            showSnackBar(getActivity(), getString(R.string.please_check_your_network));
        }
    }

    //used for selection of country
    private void getSelectioncountry(ArrayList<CountryList> countryList, String strCountryID) {
        for (int i = 0; i < countryList.size(); i++) {
            String countryid = String.valueOf(countryList.get(i).getId());
            if (countryid.equals(strCountryID)) {
                spnCountry.setSelection(i + 1);
                break;
            }
        }
    }

    private void getSelectionspecialist(ArrayList<SpecialityResponse.Datum> speciality_lit, String str_expertiseName) {
        for (int i = 0; i < speciality_lit.size(); i++) {
            String spcialityname = speciality_lit.get(i).getDrExpertise();
            if (spcialityname.equals(str_expertiseName)) {
                sp_expertise.setSelection(i + 1);
                break;
            }
        }
    }

    /* for state api */
    private void stateApi(String strCountryID) {
        if (AppUtils.isConnectedToInternet(getActivity())) {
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
                    StateResponse stateResponse;
                    if (response.isSuccessful()) {
                        stateResponse = response.body();
                        if (Objects.requireNonNull(stateResponse).getCode() == 200) {
                            try {
                                stateList.clear();
                                stateList.addAll(stateResponse.getData());
                                stateListAdapter = new StateListAdapter(getActivity(), stateResponse.getData());
                                spnState.setAdapter(stateListAdapter);
                                getSelectionstate(stateList, strStateID);  //for set first time data
                                cityApi("1", strStateID);
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        } else if (Objects.requireNonNull(stateResponse).getCode() == 999) {
                            Toast.makeText(getActivity(), getResources().getString(R.string.unauthorize_attempt), Toast.LENGTH_LONG).show();
                            logout();
                        }

                    } else {
                        mainProgress.setVisibility(View.GONE);
                        showSnackBar(getActivity(), response.message());
                    }
                }

                @Override
                public void onFailure(@NonNull Call<StateResponse> call, @NonNull Throwable t) {
                    mainProgress.setVisibility(View.GONE);
                    getMethodFailure(t);
                }
            });

        } else {
            showSnackBar(getActivity(), getString(R.string.please_check_your_network));
        }
    }

    /* it is used for select state spinner*/
    private void getSelectionstate(ArrayList<StateList> stateList, String strStateID) {
        for (int i = 0; i < stateList.size(); i++) {
            String stateid = String.valueOf(stateList.get(i).getId());
            if (stateid.equals(strStateID)) {
                spnState.setSelection(i + 1);
                break;
            }
        }
    }


    /* for city api */
    private void cityApi(String CountryID, String stateid) {
        if (AppUtils.isConnectedToInternet(getActivity())) {
            JSONObject params=new JSONObject();
            try {
                params.put("state_id", stateid);
                params.put("country_id", CountryID);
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
                    mainProgress.setVisibility(View.GONE);
                    progress = false;
                    CityResponse cityResponse;

                    if (response.isSuccessful()) {
                        cityResponse = response.body();
                        if (Objects.requireNonNull(cityResponse).getCode() == 200) {
                            try {
                                cityList.clear();
                                cityList.addAll(cityResponse.getData());
                                cityListAdapter = new CityListAdapter(getActivity(), cityResponse.getData());
                                spnCity.setAdapter(cityListAdapter);
                                // hospitalApi();
                                getSelectionCity(cityList, strCityID);
                                speiality();//for set first time data
                            } catch (Exception e) {
                                e.printStackTrace();
                            }

                        } else if (Objects.requireNonNull(cityResponse).getCode() == 999) {
                            Toast.makeText(getActivity(), getResources().getString(R.string.unauthorize_attempt), Toast.LENGTH_LONG).show();
                            logout();
                        }

                    } else {
                        mainProgress.setVisibility(View.GONE);
                        progress = false;
                        showSnackBar(getActivity(), response.message());
                    }

                }

                @Override
                public void onFailure(@NonNull Call<CityResponse> call, @NonNull Throwable t) {
                    mainProgress.setVisibility(View.GONE);
                    progress = false;
                    getMethodFailure(t);
                }
            });

        } else {
            showSnackBar(getActivity(), getString(R.string.please_check_your_network));
        }
    }

    private void getSelectionCity(ArrayList<CityList> cityList, String strCityID) {
        for (int i = 0; i < cityList.size(); i++) {
            String city = String.valueOf(cityList.get(i).getId());
            if (city.equals(strCityID)) {
                spnCity.setSelection(i + 1);
                break;
            }
        }
    }

    //ic_hospital.png list api
    private void hospitalApi() {
        if (AppUtils.isConnectedToInternet(getActivity())) {
            HashMap<String, String> params = new HashMap<>();
            params.put("user_device_id", MySharedPreferences.getMySharedPreferences().getDeviceId());
            params.put("city_id", "1");
            params.put("state_id", strStateID);
            Call<HospitalResponse> call;
            call = RetrofitRestClient.getInstance().getHospital_Api(params);
            if (call == null) return;
            call.enqueue(new Callback<HospitalResponse>() {
                @Override
                public void onResponse(@NonNull Call<HospitalResponse> call, @NonNull Response<HospitalResponse> response) {
                    hideProgressDialog();
                    HospitalResponse hospitalResponse;
                    hospitalSelectionDialog.lstHospital.setVisibility(View.VISIBLE);
                    hospitalSelectionDialog.txtNoData.setVisibility(View.GONE);
                    if (response.isSuccessful()) {
                        hospitalLists.clear();
                        hospitalResponse = response.body();
                        if (Objects.requireNonNull(hospitalResponse).getCode() == 200) {
                            hospitalLists.addAll(hospitalResponse.getData());
                            hospitalSelectionDialog.lstHospital.setLayoutManager(new LinearLayoutManager(EditProfileActivity.this));
                            hospitalSelectionDialog.lstHospital.setAdapter(new HospitalEditProfileAdapter(EditProfileActivity.this, hospitalLists, selectedHospitalList));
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
                    hideProgressDialog();
                    getMethodFailure(t);
                }
            });

        } else {
            showSnackBar(getActivity(), getString(R.string.please_check_your_network));
        }
    }

    //set user data
    private void setUserData(ProfileResponse.Data data) {
        edtName.setText(data.getName());
        edtName.setSelection(edtName.getText().length());
        edtEmail.setText(data.getEmail());
        edtMobile.setText(data.getPhone());
        edtAddress.setText(data.getAddress());
        strCountryID = data.getCountryId();
        strStateID = data.getStateId();
        strCityID = data.getCityId();
        getStateID = data.getStateId();
        getCityID = data.getCityId();
        edtclinicName.setText(data.getClinicName());
        et_experience.setText(data.getExperiance());
        et_consultantfee.setText(data.getConsultantFee());
        et_degree.setText(data.getExpertiseType());
        et_reportfee.setText(data.getReportFee());
        countrypicker.setCountryForPhoneCode(Integer.parseInt(selected_country_code));
        Glide.with(EditProfileActivity.this)
                .load(data.getImage())
                .into(profileImage);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < selectedHospitalList.size(); i++) {
            sb.append(selectedHospitalList.get(i).getHospitalName());
            sb.append(",");
        }
        if (MySharedPreferences.getMySharedPreferences().getAccositedType().equalsIgnoreCase("Hospital")) {
            if (selectedHospitalList != null) {
                try {
                    String showslectedHName = String.valueOf(sb);
                    txtSelectHospital.setTextColor(getResources().getColor(R.color.black));
                    txtSelectHospital.setText(removeLastChar(showslectedHName));
                } catch (Exception e) {
                }

            } else
                txtSelectHospital.setText(getResources().getString(R.string.select_Hospital));

        }

        //sharedpreference
        MySharedPreferences mySharedPreferences = MySharedPreferences.getMySharedPreferences();
        mySharedPreferences.setDoctorID(data.getId());
        mySharedPreferences.setDoctorName(data.getName());
        mySharedPreferences.setEmail(data.getEmail());
        mySharedPreferences.setMobile_No(data.getPhone());
        mySharedPreferences.setCity(data.getCity());
        mySharedPreferences.setState(data.getState());
        mySharedPreferences.setCountry(data.getCountry());
        mySharedPreferences.setAddress(data.getAddress());
        mySharedPreferences.setUserProfilePic(data.getImage());
        mySharedPreferences.setMyCareID(data.getMyCareId());
        mySharedPreferences.setClinicName(data.getClinicName());
    }


    @OnClick({R.id.ivBackArrow, R.id.ivRight, R.id.btnSubmit, R.id.et_morning_start_time, R.id.et_evening_start_time,
            R.id.et_morning_end_time, R.id.et_evening_end_time, R.id.img_edit, R.id.txt_select_hospital})
    public void onViewClicked(View view) {
        switch (view.getId()) {
            case R.id.ivBackArrow:
                finish();
                AppUtils.finishFromLeftToRight(this);
                break;
            case R.id.ivRight:
                dialog.show();
                break;
            case R.id.btnSubmit:

                if (MySharedPreferences.getMySharedPreferences().getAccositedType().equalsIgnoreCase("Hospital")) {

                    if (editProfileHospitalValidation()) {
                        if (!MySharedPreferences.getMySharedPreferences().getMobile_No().equals(AppUtils.getText(edtMobile))) {
                            sendOTP();

                        } else {
                            updateProfileApi();
                        }
                    }

                } else if (MySharedPreferences.getMySharedPreferences().getAccositedType().equalsIgnoreCase("Individual")) {

                    if (editProfileIndividualValidation()) {
                        if (!MySharedPreferences.getMySharedPreferences().getMobile_No().equals(AppUtils.getText(edtMobile))) {
                            sendOTP();

                        } else {

                            updateProfileApi();
                        }
                    }
                } else {

                }
                break;

            case R.id.et_morning_start_time:
                selectTime(etMorningStartTime);
                break;
            case R.id.et_evening_start_time:
                selectTime(etEveningStartTime);
                break;
            case R.id.et_morning_end_time:
                selectTime(etMorningEndTime);
                break;
            case R.id.et_evening_end_time:
                selectTime(etEveningEndTime);
                break;

            case R.id.img_edit:
                selectImage();
                break;
            case R.id.txt_select_hospital:
                if (spnCity.getSelectedItemPosition() < 1) {

                } else {
                    showHospitalDialog();
                }
                break;
        }
    }

    ArrayList<Integer> list = new ArrayList<>();

    //show dialog
    private void showHospitalDialog() {
        hospitalSelectionDialog.show();

        hospitalSelectionDialog.btnSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                ProfileHospitalResponse profileHospitalResponse;
                for (int i = 0; i < hospitalLists.size(); i++) {
                    selectedHospitalList.clear();
                    if (hospitalLists.get(i).isSelected()) {
                        profileHospitalResponse = new ProfileHospitalResponse();
                        profileHospitalResponse.setId(hospitalLists.get(i).getId());
                        profileHospitalResponse.setHospitalName(hospitalLists.get(i).getHospitalName());
                        profileHospitalResponse.setSelected(true);
                        list.add(Integer.valueOf(hospitalLists.get(i).getId()));
                        selectedHospitalList.add(profileHospitalResponse);
                    }

                }

                if (list.size() != 0) {
                    StringBuilder sb = new StringBuilder();
                    selectedList.clear();
                    for (int i = 0; i < hospitalLists.size(); i++) {
                        if (hospitalLists.get(i).isSelected()) {
                            //  txtSelectHospital.setText(hospitalLists.get(i).getHospitalName());
                            sb.append(hospitalLists.get(i).getHospitalName());
                            sb.append(",");
                            selectedList.add(Integer.valueOf(hospitalLists.get(i).getId()));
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

    private static String removeLastChar(String str) {
        return str.substring(0, str.length() - 1);
    }

    private void sendOTP() {
        for (int i = 0; i < hospitalLists.size(); i++) {
            if (hospitalLists.get(i).isSelected() == true) {
                selectedList.add(Integer.valueOf(hospitalLists.get(i).getId()));
            }

        }

        if (AppUtils.isConnectedToInternet(getActivity())) {
            showProgressDialog(EditProfileActivity.this);
            JSONObject params=new JSONObject();
            try {
                params.put("mobile_no", "+91" + AppUtils.getText(edtMobile));
                params.put("role", "Doctor");
                params.put("email", "");
            } catch (JSONException e) {
                e.printStackTrace();
            }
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
                            Toast.makeText(EditProfileActivity.this, generalResponse.getMessage(), Toast.LENGTH_SHORT).show();

                            Bundle b = new Bundle();
                            b.putSerializable("HOSPITAL_LIST", (Serializable) selectedList);

                            Intent intent = new Intent(EditProfileActivity.this, VerifyActivity.class);
                            intent.putExtra("INTENT", "EDITPROFILR");
                            intent.putExtra("PHONENUM", AppUtils.getText(edtMobile));
                            intent.putExtra("NAME", AppUtils.getText(edtName));
                            intent.putExtra("COUNTRY_CODE", selected_country_code);
                            intent.putExtra("EMAIL", AppUtils.getText(edtEmail));
                            intent.putExtra("EXPERTISE", MySharedPreferences.getMySharedPreferences().getExpertise());
                            intent.putExtra("experiance", AppUtils.getText(et_experience));
                            intent.putExtra("COUNTRY", strCountryID);
                            intent.putExtra("STATE", strStateID);
                            intent.putExtra("CITY", strCityID);
                            intent.putExtra("CONSULTANT_FEE", AppUtils.getText(et_consultantfee));
                            intent.putExtra("ADDRESS", AppUtils.getText(edtAddress));
                            intent.putExtra("CLINICNAME", AppUtils.getText(edtclinicName));
                            intent.putExtra("MOR_STARTTIME", AppUtils.getText(etMorningStartTime));
                            intent.putExtra("MOR_ENDTIME", AppUtils.getText(etMorningEndTime));
                            intent.putExtra("EVE_STARTTIME", AppUtils.getText(etEveningStartTime));
                            intent.putExtra("EVE_ENDTIME", AppUtils.getText(etEveningEndTime));
                            intent.putExtra("PROFILE_PIC", picturePath);
                            intent.putExtra("DEGREE", AppUtils.getText(et_degree));
                            intent.putExtra("COUNTRY_NAME", selected_country_code_name);
                            intent.putExtra("bank_name", AppUtils.getText(et_bank_name));
                            intent.putExtra("branch_name", AppUtils.getText(et_branchname));
                            intent.putExtra("ac_number", AppUtils.getText(et_account_numb));
                            intent.putExtra("ifs_code", AppUtils.getText(et_ifsc_code));
                            intent.putExtra("note", AppUtils.getText(et_note));
                            intent.putExtras(b);
                            startActivity(intent);
                            AppUtils.startFromRightToLeft(EditProfileActivity.this);
                            finish();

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


    private void selectTime(final AppCompatEditText editText) {

        Calendar mrnStartTime = Calendar.getInstance();
        int hour = mrnStartTime.get(Calendar.HOUR_OF_DAY);
        int minute = mrnStartTime.get(Calendar.MINUTE);
        TimePickerDialog mTimePicker;
        mTimePicker = new TimePickerDialog(getActivity(), new TimePickerDialog.OnTimeSetListener() {
            @SuppressLint("SetTextI18n")
            @Override
            public void onTimeSet(TimePicker timePicker, int selectedHour, int selectedMinute) {
                Time time = new Time(selectedHour, selectedMinute, 0);

                //format takes in a Date, and Time is a sublcass of Date
                @SuppressLint("SimpleDateFormat")
                SimpleDateFormat simpleDateFormat = new SimpleDateFormat("HH:mm:ss");
                startTime = Time.valueOf(simpleDateFormat.format(time));

                if (editText == etMorningStartTime) {
                    strMrgStartTime = Time.valueOf(simpleDateFormat.format(time));
                }
                if (editText == etMorningEndTime) {
                    strMrgEndTime = Time.valueOf(simpleDateFormat.format(time));
                }
                if (editText == etEveningStartTime) {
                    strEveSatrtTime = Time.valueOf(simpleDateFormat.format(time));
                }
                if (editText == etEveningEndTime) {
                    strEveEndTime = Time.valueOf(simpleDateFormat.format(time));
                }
                @SuppressLint("SimpleDateFormat")
                SimpleDateFormat simpleDateFormat1 = new SimpleDateFormat("HH:mm:ss");
                //format takes in a Date, and Time is a sublcass of Date
                String s = simpleDateFormat1.format(time);
                editText.setText(s);
            }
        }, hour, minute, false);//Yes 24 hour time
        mTimePicker.setButton(DatePickerDialog.BUTTON_POSITIVE, getString(R.string.ok), mTimePicker);
        mTimePicker.setButton(DatePickerDialog.BUTTON_NEGATIVE, getString(R.string.cancel), mTimePicker);
        mTimePicker.show();

    }

    /*
     *Update Profile api
     * */
    private void updateProfileApi() {
        Gson gson = new GsonBuilder().create();
        JsonArray myCustomArray = gson.toJsonTree(selectedList).getAsJsonArray();

        if (AppUtils.isConnectedToInternet(getActivity())) {
            mainProgress.setVisibility(View.VISIBLE);
            JSONObject params = new JSONObject();
            try {
                params.put("user_id", String.valueOf(MySharedPreferences.getMySharedPreferences().getDoctorID()));
                params.put("name", AppUtils.getText(edtName));
                params.put("phone", AppUtils.getText(edtMobile));
                params.put("email", AppUtils.getText(edtEmail));
                params.put("my_care_id", MySharedPreferences.getMySharedPreferences().getMyCareID());
                params.put("city", strCityID);
                params.put("country", strCountryID);
                params.put("state", strStateID);
                params.put("consultant_fee", AppUtils.getText(et_consultantfee));
                params.put("experiance", AppUtils.getText(et_experience));
                params.put("language", "English");
                params.put("address", AppUtils.getText(edtAddress));
                params.put("video_fee", "");
                params.put("report_fee", AppUtils.getText(et_reportfee));
                params.put("role", "Doctor");
                params.put("clinic_name", AppUtils.getText(edtclinicName));
                params.put("expertise", MySharedPreferences.getMySharedPreferences().getExpertise());
                params.put("user_device_id", MySharedPreferences.getMySharedPreferences().getDeviceId());
                params.put("access_token", MySharedPreferences.getMySharedPreferences().getAccessToken());
                params.put("accosited_type", "Individual");
                params.put("hospital_id", String.valueOf(myCustomArray));
                params.put("expertise_type", AppUtils.getText(et_degree));
                params.put("country_code", selected_country_code);
                params.put("country_code_name", selected_country_code_name);
                params.put("bank_name", AppUtils.getText(et_bank_name));
                params.put("branch_name", AppUtils.getText(et_branchname));
                params.put("ac_number", AppUtils.getText(et_account_numb));
                params.put("ifs_code", AppUtils.getText(et_ifsc_code));
                params.put("note", AppUtils.getText(et_note));
                if (picturePath.length()>0) {
                    Bitmap bm = BitmapFactory.decodeFile(picturePath);
                    ByteArrayOutputStream baos = new ByteArrayOutputStream();
                    bm.compress(Bitmap.CompressFormat.JPEG, 100, baos); // bm is the bitmap object
                    byte[] b = baos.toByteArray();
                    encodedImage = Base64.encodeToString(b, Base64.DEFAULT);
                    params.put("profile_photo",""+ encodedImage);
                }
            } catch (JSONException e) {
                e.printStackTrace();
            }
            Log.e("Update Profile --->", params.toString());

            JsonParser jsonParser = new JsonParser();
            JsonObject object = (JsonObject) jsonParser.parse(params.toString());

            /*MultipartBody.Part partbody1 = null;
            if (picturePath.length() > 0) {
                File file = new File(picturePath);
                RequestBody reqFile1 = RequestBody.create(MediaType.parse("image/*"), file);
                partbody1 = MultipartBody.Part.createFormData("profile_photo", file.getName(), reqFile1);
            }
*/

            Call<UpdateProfileResponse> call;
            call = RetrofitRestClient_Encryption.getInstance().getUpDateProfile(object);
            if (call == null) return;

            call.enqueue(new Callback<UpdateProfileResponse>() {
                @Override
                public void onResponse(@NonNull Call<UpdateProfileResponse> call, @NonNull Response<UpdateProfileResponse> response) {
                    mainProgress.setVisibility(View.GONE);
                    UpdateProfileResponse updateProfileResponse;
                    if (response.isSuccessful()) {
                        updateProfileResponse = response.body();
                        if (Objects.requireNonNull(updateProfileResponse).getCode() == 200) {
                            Toast.makeText(EditProfileActivity.this, updateProfileResponse.getMessage(), Toast.LENGTH_SHORT).show();
                            UserDetail userDetail = new UserDetail(String.valueOf(updateProfileResponse.getData().getId()), updateProfileResponse.getData().getName(), updateProfileResponse.getData().getEmail(), updateProfileResponse.getData().getPhone(), updateProfileResponse.getData().getImage(), FirebaseInstanceId.getInstance().getToken(), "online", "android");
                            reference.child(FireBaseConstant.USERTABLE).child("DR" + String.valueOf(updateProfileResponse.getData().getId())).setValue(userDetail);
                            setUpdateUserData(updateProfileResponse.getData());
                            DashBoardActivity.initView(DashBoardActivity.profileImage);
                            finish();
                            AppUtils.finishFromLeftToRight(EditProfileActivity.this);

                        } else if (Objects.requireNonNull(updateProfileResponse).getCode() == 999) {
                            Toast.makeText(getActivity(), getResources().getString(R.string.unauthorize_attempt), Toast.LENGTH_LONG).show();
                            logout();
                        } else {
                            showSnackBar(getActivity(), updateProfileResponse.getMessage());
                        }

                    } else {
                        showSnackBar(getActivity(), response.message());
                    }
                }

                @Override
                public void onFailure(@NonNull Call<UpdateProfileResponse> call, @NonNull Throwable t) {
                    mainProgress.setVisibility(View.GONE);
                    getMethodFailure(t);
                }
            });

        } else {
            showSnackBar(getActivity(), getString(R.string.please_check_your_network));
        }

    }

    private void setUpdateUserData(UpdateProfileResponse.Data data) {
        MySharedPreferences mySharedPreferences = MySharedPreferences.getMySharedPreferences();
        mySharedPreferences.setDoctorID(data.getId());
        mySharedPreferences.setDoctorName(data.getName());
        mySharedPreferences.setEmail(data.getEmail());
        mySharedPreferences.setMobile_No(data.getPhone());
        mySharedPreferences.setCity(data.getCity());
        mySharedPreferences.setCityId(data.getCityId());
        mySharedPreferences.setStateId(data.getStateId());
        mySharedPreferences.setState(data.getState());
        mySharedPreferences.setClinicName(data.getDr_clinic_name());
        mySharedPreferences.setExpertiseType(data.getExpertise_type());
        mySharedPreferences.setCountry(data.getCountry());
        mySharedPreferences.setAddress(data.getAddress());
        mySharedPreferences.setUserProfilePic(data.getImage());
        mySharedPreferences.setMyCareID(data.getMyCareId());

    }

    /***check validation***/
    private boolean editProfileIndividualValidation() {
        if (TextUtils.isEmpty(AppUtils.getText(edtName))) {
            showSnackBar(getActivity(), getString(R.string.please_enter_name));
            return false;
        } else if (TextUtils.isEmpty(AppUtils.getText(edtEmail))) {
            showSnackBar(getActivity(), getString(R.string.please_enter_email_and_phone));
            return false;
        } else if (!AppUtils.isEmailValid(AppUtils.getText(edtEmail))) {
            showSnackBar(getActivity(), getString(R.string.please_enter_valid_email));
            return false;
        } else if (TextUtils.isEmpty(AppUtils.getText(edtMobile))) {
            showSnackBar(getActivity(), getString(R.string.please_enter_mobile));
            return false;
        } else if (edtMobile.length() < 10) {
            showSnackBar(getActivity(), getString(R.string.please_enter_mobile_max));
            return false;
        } else {
            return true;
        }
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        finish();
    }

    /***check validation***/
    private boolean editProfileHospitalValidation() {
        if (TextUtils.isEmpty(AppUtils.getText(edtName))) {
            showSnackBar(getActivity(), getString(R.string.please_enter_name));
            return false;
        } else if (TextUtils.isEmpty(AppUtils.getText(edtEmail))) {
            showSnackBar(getActivity(), getString(R.string.please_enter_email_and_phone));
            return false;
        } else if (!AppUtils.isEmailValid(AppUtils.getText(edtEmail))) {
            showSnackBar(getActivity(), getString(R.string.please_enter_valid_email));
            return false;
        } else if (TextUtils.isEmpty(AppUtils.getText(edtMobile))) {
            showSnackBar(getActivity(), getString(R.string.please_enter_mobile));
            return false;
        } else if (edtMobile.length() < 10) {
            showSnackBar(getActivity(), getString(R.string.please_enter_mobile_max));
            return false;
        } else if (spnState.getSelectedItemPosition() < 1) {
            showSnackBar(getActivity(), getString(R.string.please_enter_state));
            return false;
        } else if (spnCity.getSelectedItemPosition() < 1) {
            showSnackBar(getActivity(), getString(R.string.please_enter_city));
            return false;
        } /*else if (TextUtils.isEmpty(AppUtils.getText(edtAddress))) {
            showSnackBar(getActivity(),getString(R.string.please_enter_address));
            return false;
        }*//* else if (TextUtils.isEmpty(AppUtils.getText(et_degree))) {
            showSnackBar(getActivity(),getString(R.string.please_enter_degree));
            return false;
        }*/ else {
            return true;
        }
    }

    //select image for camera
    private void selectImage() {
        final CharSequence[] items = {getString(R.string.take_photo), getString(R.string.choose_library), getString(R.string.cancel)};
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(getString(R.string.add_photo));
        builder.setItems(items, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int item) {
                if (items[item].equals(getString(R.string.take_photo))) {

                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        userChoosenTask = "Take Photo";

                        callWrite();
                    } else {
                        CaptureImage();
                    }
                } else if (items[item].equals(getString(R.string.choose_library))) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        userChoosenTask = "Choose from Library";
                        //  checkWritePermission();
                        callWrite();
                    } else {
                        PickGalleryImage();
                    }
                } else if (items[item].equals(getString(R.string.cancel))) {
                    dialog.dismiss();
                }
            }
        });
        builder.show();
    }


    @AfterPermissionGranted(RC_WRITE_STORAGE_PERM)
    private void callWrite() {
        if (EasyPermissions.hasPermissions(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)) {
            progress = false;
            // Have permission, do the thing!
            callRead();
        } else {
            // Request one permission
            EasyPermissions.requestPermissions(
                    new PermissionRequest.Builder(this, RC_WRITE_STORAGE_PERM, Manifest.permission.WRITE_EXTERNAL_STORAGE)
                            .setRationale(R.string.rationale_call)
                            .setPositiveButtonText(getString(R.string.ok))
                            .setNegativeButtonText(getString(R.string.cancel))
                            .build());
        }
    }

    @AfterPermissionGranted(RC_CAMERA_PERM)
    private void callCamera() {
        if (EasyPermissions.hasPermissions(this, Manifest.permission.CAMERA)) {
            // Have permission, do the thing!

            switch (userChoosenTask) {
                case "Take Photo":
                    CaptureImage();
                    break;
            }
        } else {
            // Request one permission
            EasyPermissions.requestPermissions(
                    new PermissionRequest.Builder(this, RC_CAMERA_PERM, Manifest.permission.CAMERA)
                            .setRationale(R.string.rationale_call)
                            .setPositiveButtonText(getString(R.string.ok))
                            .setNegativeButtonText(getString(R.string.cancel))
                            .build());
        }
    }

    @Override
    public void onResume() {
        super.onResume();

    }

    /**
     * capture image from camera
     */
    private void CaptureImage() {
        cameraPhoto = new CameraPhoto(getActivity());
        try {
            startActivityForResult(cameraPhoto.takePhotoIntent(), PICK_CAMERA_REQUEST);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    @AfterPermissionGranted(RC_READ_STORAGE_PERM)
    private void callRead() {
        if (EasyPermissions.hasPermissions(this, Manifest.permission.READ_EXTERNAL_STORAGE)) {
            // Have permission, do the thing!
            switch (userChoosenTask) {
                case "Take Photo":
                    callCamera();
                    break;
                case "Choose from Library":
                    PickGalleryImage();
                    break;
            }
        } else {
            // Request one permission
            EasyPermissions.requestPermissions(
                    new PermissionRequest.Builder(this, RC_READ_STORAGE_PERM, Manifest.permission.READ_EXTERNAL_STORAGE)
                            .setRationale(R.string.rationale_call)
                            .setPositiveButtonText(getString(R.string.ok))
                            .setNegativeButtonText(getString(R.string.cancel))
                            .build());
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        // EasyPermissions handles the request result.
        EasyPermissions.onRequestPermissionsResult(requestCode, permissions, grantResults, this);
    }


    /**
     * pick image from gallery
     */
    private void PickGalleryImage() {
        Intent i = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(i, PICK_IMAGE_REQUEST);
    }


    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_CAMERA_REQUEST && resultCode == RESULT_OK) {
            cameraPhoto.addToGallery();
            picturePath = cameraPhoto.getPhotoPath();
            picturePath = ImageCompression.compressImage(picturePath);
            Glide.with(Objects.requireNonNull(getActivity())).load(picturePath).into(profileImage);
        } else if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            Uri uri = data.getData();
            String[] projection = {MediaStore.Images.Media.DATA};
            Cursor cursor = Objects.requireNonNull(getActivity()).getContentResolver().query(uri, projection, null, null, null);
            Objects.requireNonNull(cursor).moveToFirst();
            int columnIndex = cursor.getColumnIndex(projection[0]);
            picturePath = cursor.getString(columnIndex); // returns null
            cursor.close();
            picturePath = ImageCompression.compressImage(picturePath);
            Glide.with(getActivity()).load(picturePath).into(profileImage);
        }
    }
}

