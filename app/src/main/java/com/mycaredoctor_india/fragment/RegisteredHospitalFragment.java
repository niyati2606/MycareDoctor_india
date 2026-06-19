package com.mycaredoctor_india.fragment;

import android.accounts.AuthenticatorException;
import android.accounts.NetworkErrorException;
import android.content.Intent;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.AppCompatEditText;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.text.TextUtils;
import android.util.Log;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mycaredoctor_india.R;
import com.mycaredoctor_india.activity.HospitalDetalisActivity;
import com.mycaredoctor_india.adaptor.AllHospitalAdapter;
import com.mycaredoctor_india.adaptor.MyHospitalAdapter;
import com.mycaredoctor_india.dialog.TockenDialog;
import com.mycaredoctor_india.model.MyHospitalResponse.MyHospitalList;
import com.mycaredoctor_india.model.MyHospitalResponse.MyHospitalResponse;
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
import butterknife.Unbinder;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RegisteredHospitalFragment extends BaseFragment {
    @BindView(R.id.edt_searchview)
    AppCompatEditText edtSearchview;
    @BindView(R.id.lstHospital)
    RecyclerView lstHospital;
    @BindView(R.id.swipeRefreshLayout)
    SwipeRefreshLayout swipeRefreshLayout;
    public MyHospitalAdapter adapter;
    public ArrayList<MyHospitalList> list = new ArrayList<>();
    TockenDialog dialog;
    @BindView(R.id.txt_no_data)
    AppCompatTextView txtNoData;
    @BindView(R.id.txtTryAgain)
    AppCompatTextView txtTryAgain;
    @BindView(R.id.main_progress)
    ProgressBar mainProgress;
    @BindView(R.id.img_search)
    AppCompatImageView imgSearch;
    private Unbinder unbinder;
    @BindView(R.id.btn_submit)
    AppCompatButton btn_submit;
    @BindView(R.id.layout_search)
    LinearLayout layout_search;



    //generate view
    @Override
    public View onCreateFragmentView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_registered_hospital, container, false);
        unbinder = ButterKnife.bind(this, view);
        searchHospitalAPI();
        btn_submit.setVisibility(View.GONE);
        edtSearchview.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                    AppUtils.hideSoftKeyboard(getActivity());
                    list.clear();
                    AppUtils.hideSoftKeyboard(getActivity());
                    searchHospitalAPI();
                    return true;
                }
                return false;
            }
        });
        imgSearch.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (TextUtils.isEmpty(Objects.requireNonNull(edtSearchview.getText()).toString())) {
                    edtSearchview.requestFocus();
                    showSnackBar(getActivity(), "Please write hospital name first!!");
                } else {
                    AppUtils.hideSoftKeyboard(getActivity());
                    list.clear();
                    AppUtils.hideSoftKeyboard(getActivity());
                    searchHospitalAPI();
                }
            }
        });
        swipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                txtNoData.setVisibility(View.GONE);
                txtTryAgain.setVisibility(View.GONE);
                edtSearchview.setText("");
                list.clear();
                swipeRefreshLayout.setRefreshing(false);
                searchHospitalAPI();
            }
        });
        return view;
    }


    /* for search ic_hospital.png List api*/
    private void searchHospitalAPI() {
        if (AppUtils.isConnectedToInternet(getActivity())) {
            mainProgress.setVisibility(View.VISIBLE);
            txtNoData.setVisibility(View.GONE);
            txtTryAgain.setVisibility(View.GONE);
            lstHospital.setVisibility(View.VISIBLE);
            JSONObject params = new JSONObject();
            try {
                params.put("access_token", String.valueOf(MySharedPreferences.getMySharedPreferences().getAccessToken()));
                params.put("user_device_id", MySharedPreferences.getMySharedPreferences().getDeviceId());
                params.put("name", AppUtils.getText(edtSearchview));
                params.put("city_id", ""+MySharedPreferences.getMySharedPreferences().getCityId());
                params.put("state_id", ""+MySharedPreferences.getMySharedPreferences().getStateId());
                params.put("user_id", String.valueOf(MySharedPreferences.getMySharedPreferences().getDoctorID()));
            } catch (JSONException e) {
                e.printStackTrace();
            }
            Log.e("RegisterdHospital --->", params.toString());

            JsonParser jsonParser = new JsonParser();
            JsonObject object = (JsonObject) jsonParser.parse(params.toString());

            Call<MyHospitalResponse> call;
            call = RetrofitRestClient_Encryption.getInstance().registerHospital(object);
            if (call == null) return;

            call.enqueue(new Callback<MyHospitalResponse>() {
                @Override
                public void onResponse(@NonNull Call<MyHospitalResponse> call, @NonNull Response<MyHospitalResponse> response) {
                    mainProgress.setVisibility(View.GONE);
                    MyHospitalResponse listResponse;
                    if (response.isSuccessful()) {
                        listResponse = response.body();
                        if (Objects.requireNonNull(listResponse).getCode() == 200) {
                            list.addAll(listResponse.getData());
                            lstHospital.setVisibility(View.VISIBLE);
                            layout_search.setVisibility(View.VISIBLE);
                            lstHospital.setLayoutManager(new LinearLayoutManager(getActivity()));
                            adapter = new MyHospitalAdapter(getActivity(), list);
                            lstHospital.setAdapter(adapter);
                            adapter.setOnItemClickLister((view, position) -> {
                                Intent i = new Intent(getActivity(), HospitalDetalisActivity.class);
                                try {
                                    i.putExtra("fragment","Hospital");
                                    i.putExtra("MOBILE", listResponse.getData().get(position).getContactPersonNo().toString());
                                    i.putExtra("EMAIL", listResponse.getData().get(position).getHospitalEmail().toString());
                                    i.putExtra("Name", listResponse.getData().get(position).getHospitalName().toString());
                                    i.putExtra("Country", listResponse.getData().get(position).getCountryId());
                                    i.putExtra("State", listResponse.getData().get(position).getStateId());
                                    i.putExtra("City", listResponse.getData().get(position).getCityId());
                                    i.putExtra("IMAGE", listResponse.getData().get(position).getHospitalImage());
                                    i.putExtra("Address",listResponse.getData().get(position).getHospitalAddress());
                                    startActivity(i);
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                            });
                        } else if (Objects.requireNonNull(listResponse).getCode() == 999) {
                            Toast.makeText(getActivity(), getResources().getString(R.string.unauthorize_attempt), Toast.LENGTH_LONG).show();
                            logout();
                        } else {
                            txtNoData.setText(getActivity().getResources().getString(R.string.data_Not_Found));
                            txtNoData.setVisibility(View.VISIBLE);
                            lstHospital.setVisibility(View.GONE);
                        }

                    } else {
                        showSnackBar(getActivity(), response.message());
                    }
                }

                @Override
                public void onFailure(@NonNull Call<MyHospitalResponse> call, @NonNull Throwable t) {
                    mainProgress.setVisibility(View.GONE);
                    getMethodFailure(t);
                }
            });

        } else {
            mainProgress.setVisibility(View.GONE);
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

}