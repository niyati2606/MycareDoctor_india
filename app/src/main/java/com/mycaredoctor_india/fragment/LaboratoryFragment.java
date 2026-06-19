package com.mycaredoctor_india.fragment;

import android.accounts.AuthenticatorException;
import android.accounts.NetworkErrorException;
import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatEditText;
import androidx.appcompat.widget.AppCompatSpinner;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.Toast;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mycaredoctor_india.R;
import com.mycaredoctor_india.activity.HospitalDetalisActivity;

import com.mycaredoctor_india.adaptor.CityListAdapter;
import com.mycaredoctor_india.adaptor.LaboratoryDictionaryAdaptore;

import com.mycaredoctor_india.adaptor.StateListAdapter;
import com.mycaredoctor_india.model.CityResponse.CityList;
import com.mycaredoctor_india.model.CityResponse.CityResponse;
import com.mycaredoctor_india.model.GeneralResponse;
import com.mycaredoctor_india.model.LaboratoryDictionaryResponse;
import com.mycaredoctor_india.model.StateResponse.StateList;
import com.mycaredoctor_india.model.StateResponse.StateResponse;
import com.mycaredoctor_india.onclick_listener.OnClickvalue;
import com.mycaredoctor_india.retrofit.RetrofitRestClient_Encryption;
import com.mycaredoctor_india.util.AppUtils;
import com.mycaredoctor_india.util.MySharedPreferences;

import org.json.JSONException;
import org.json.JSONObject;

import java.net.SocketTimeoutException;
import java.util.ArrayList;
import java.util.Objects;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;
import butterknife.Unbinder;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LaboratoryFragment extends BaseFragment implements OnClickvalue {
    private Unbinder unbinder;
    @BindView(R.id.txt_no_data)
    AppCompatTextView txtNoData;
    @BindView(R.id.txtTryAgain)
    AppCompatTextView txtTryAgain;
    private LaboratoryDictionaryAdaptore adapter;
    @BindView(R.id.rv_my_patients)
    RecyclerView rv_my_patients;
    ArrayList<LaboratoryDictionaryResponse.Datum> list = new ArrayList<>();
    @BindView(R.id.spnState)
    AppCompatSpinner spnState;
    @BindView(R.id.spnCity)
    AppCompatSpinner spnCity;
    @BindView(R.id.et_search)
    AppCompatEditText et_search;
    public ArrayList<StateList> stateList = new ArrayList<>();
    public ArrayList<CityList> cityList = new ArrayList<>();
    String strStateID = "", strStateName = "", strCityID = "", strCityName = "",strhospitalid = "";
    private static int PAGE_START = 1;
    private int currentPage = PAGE_START;
    boolean sflag = false, cflag = false;
    CityListAdapter cityListAdapter;
    StateListAdapter stateListAdapter;

    @Override
    public View onCreateFragmentView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.patientfragment, container, false);
        unbinder = ButterKnife.bind(this, view);
        initview();
        return view;
    }

    private void initview() {
        laboratorylist(strStateID, strCityID);
        spnState.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position > 0) {
                    try {
                        sflag = true;
                        StateList list = stateList.get(position - 1);
                        strStateID = String.valueOf(list.getId());
                        strStateName = list.getName();
                        cityApi("1", strStateID);
                        laboratorylist(strStateID, "");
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
                        cflag = true;
                        CityList list = cityList.get(position - 1);
                        strCityID = String.valueOf(list.getId());
                        strCityName = list.getName();
                        laboratorylist(strStateID, strCityID);
                    } catch (Exception e) {
                    }

                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

        stateApi("" + 1);
        spnState.setAdapter(new StateListAdapter(getActivity(), stateList));
        spnCity.setAdapter(new CityListAdapter(getActivity(), cityList));

    }

    @OnClick({R.id.btn_submit, R.id.btn_reset})
    public void onViewClicked(View view) {
        switch (view.getId()) {
            case R.id.btn_submit:
                if (AppUtils.getText(et_search).length() > 0)
                {
                    list.clear();
                    if (sflag == true && cflag == true)
                        laboratorylist(strStateID ,strCityID);
                    else if (sflag == true)
                        laboratorylist( strStateID, "");
                    else
                        laboratorylist( "", "");
                }
                    //laboratorylist(strStateID, strCityID);
                else
                    showSnackBar(getActivity(), getString(R.string.pleaseenter_text));
                break;
            case R.id.btn_reset:
                et_search.setText("");
                sflag = false;
                cflag = false;
                cityList.clear();
                spnState.setAdapter(new StateListAdapter(getActivity(), stateList));
                spnCity.setAdapter(new CityListAdapter(getActivity(), cityList));
                laboratorylist("", "");
                break;
        }
    }

    /* for state api */
    private void stateApi(String strCountryID) {
        if (AppUtils.isConnectedToInternet(getActivity())) {
            //         showProgressDialog(getActivity());
            JSONObject params = new JSONObject();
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
                    //   hideProgressDialog();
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
                                //                         cityApi("1", strStateID);
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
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
                    //     hideProgressDialog();
                    getMethodFailure(t);
                }
            });

        } else {
            showSnackBar(getActivity(), getString(R.string.please_check_your_network));
        }
    }


    /* for city api */
    private void cityApi(String CountryID, String stateid) {
        if (AppUtils.isConnectedToInternet(getActivity())) {
            //   showProgressDialog(getActivity());

            JSONObject params = new JSONObject();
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
                    //         hideProgressDialog();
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
                                //getSelectionCity(cityList, strCityID);
                            } catch (Exception e) {
                                e.printStackTrace();
                            }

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
                    //       hideProgressDialog();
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

    /*
     * for patient List api
     * */
    private void laboratorylist(String stateid, String cityid) {
        if (AppUtils.isConnectedToInternet(getActivity())) {
            txtNoData.setVisibility(View.GONE);
            txtTryAgain.setVisibility(View.GONE);
            showProgressDialog(getActivity());
            JSONObject params = new JSONObject();
            try {

                params.put("access_token", String.valueOf(MySharedPreferences.getMySharedPreferences().getAccessToken()));
                params.put("user_device_id", MySharedPreferences.getMySharedPreferences().getDeviceId());
                params.put("city_id", cityid);
                params.put("state_id", stateid);
                params.put("user_id", String.valueOf(MySharedPreferences.getMySharedPreferences().getDoctorID()));
                params.put("laboratories_search", AppUtils.getText(et_search));
            } catch (JSONException e) {
                e.printStackTrace();
            }
            Log.e("laboratories --->", params.toString());

            JsonParser jsonParser = new JsonParser();
            JsonObject object = (JsonObject) jsonParser.parse(params.toString());

            Call<LaboratoryDictionaryResponse> call;
            call = RetrofitRestClient_Encryption.getInstance().Laboratory_dictionary(object);
            if (call == null) return;
            call.enqueue(new Callback<LaboratoryDictionaryResponse>() {
                @Override
                public void onResponse(@NonNull Call<LaboratoryDictionaryResponse> call, @NonNull Response<LaboratoryDictionaryResponse> response) {
                    hideProgressDialog();
                    LaboratoryDictionaryResponse listResponse;
                    if (response.isSuccessful()) {
                        listResponse = response.body();
                        if (Objects.requireNonNull(listResponse).getCode() == 200) {
                            list.clear();
                            list.addAll(listResponse.getData());
                            rv_my_patients.setVisibility(View.VISIBLE);
                            rv_my_patients.setLayoutManager(new LinearLayoutManager(getActivity()));
                            adapter = new LaboratoryDictionaryAdaptore(getActivity(), list, LaboratoryFragment.this);
                            rv_my_patients.setAdapter(adapter);
                            adapter.setOnItemClickLister((view, position) -> {
                                Intent i = new Intent(getActivity(), HospitalDetalisActivity.class);
                                try {
                                    i.putExtra("fragment", "Laboratory");
                                    i.putExtra("MOBILE", listResponse.getData().get(position).getLabContactPerNo());
                                    i.putExtra("EMAIL", listResponse.getData().get(position).getLabEmail());
                                    i.putExtra("Name", listResponse.getData().get(position).getLaboratoriesName());
                                    i.putExtra("Country", listResponse.getData().get(position).getCountryId());
                                    i.putExtra("State", listResponse.getData().get(position).getStateId());
                                    i.putExtra("City", listResponse.getData().get(position).getCityId());
                                    i.putExtra("Address", listResponse.getData().get(position).getLaboratoriesAddress());
                                    i.putExtra("IMAGE", listResponse.getData().get(position).getImage());
                                    startActivity(i);
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                            });
                        } else if (Objects.requireNonNull(listResponse).getCode() == 999) {
                            Toast.makeText(getActivity(), getResources().getString(R.string.unauthorize_attempt), Toast.LENGTH_LONG).show();
                            logout();
                        } else {
                            txtNoData.setText(getResources().getString(R.string.data_Not_Found));
                            txtNoData.setVisibility(View.VISIBLE);
                            rv_my_patients.setVisibility(View.GONE);
                        }

                    } else {
                        showSnackBar(getActivity(), response.message());
                    }
                }

                @Override
                public void onFailure(@NonNull Call<LaboratoryDictionaryResponse> call, @NonNull Throwable t) {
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

    private void sendApi(int pos, String s) {
        if (AppUtils.isConnectedToInternet(getActivity())) {
            showProgressDialog(getActivity());
            JSONObject params = new JSONObject();
            try {
                params.put("user_id", String.valueOf(MySharedPreferences.getMySharedPreferences().getDoctorID()));
                params.put("user_device_id", MySharedPreferences.getMySharedPreferences().getDeviceId());
                params.put("access_token", MySharedPreferences.getMySharedPreferences().getAccessToken());
                params.put("laboratory_id", list.get(pos).getLaboratoriesId());
                params.put("flag", s);
            } catch (JSONException e) {
                e.printStackTrace();
            }
            Log.e("laboratory --->", params.toString());

            JsonParser jsonParser = new JsonParser();
            JsonObject object = (JsonObject) jsonParser.parse(params.toString());

            Call<GeneralResponse> call;
            call = RetrofitRestClient_Encryption.getInstance().add_laboratory(object);
            if (call == null) return;
            call.enqueue(new Callback<GeneralResponse>() {
                @Override
                public void onResponse(@NonNull Call<GeneralResponse> call, @NonNull Response<GeneralResponse> response) {
                    hideProgressDialog();
                    GeneralResponse generalResponse;
                    if (response.isSuccessful()) {
                        generalResponse = response.body();
                        if (Objects.requireNonNull(generalResponse).getCode() == 200) {
                            Toast.makeText(getActivity(), generalResponse.getMessage(), Toast.LENGTH_LONG).show();
                            laboratorylist(strStateID, strCityID);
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
            txtNoData.setVisibility(View.VISIBLE);
            txtNoData.setText(getResources().getString(R.string.please_check_your_network));
            txtTryAgain.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public void onclick(int pos, String s) {
        sendApi(pos, s);
    }
}

