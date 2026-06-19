package com.mycaredoctor_india.activity;

import android.accounts.AuthenticatorException;
import android.accounts.NetworkErrorException;
import android.content.Intent;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import androidx.appcompat.widget.AppCompatEditText;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.text.TextUtils;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.TextView;
import android.widget.Toast;

import com.mycaredoctor_india.model.LanguageResponse.Datum;
import com.mycaredoctor_india.model.LanguageResponse.LanguageList;
import com.mycaredoctor_india.R;
import com.mycaredoctor_india.adaptor.SelectLanguageAdapter;
import com.mycaredoctor_india.onclick_listener.OnRadioBtnSelect;
import com.mycaredoctor_india.retrofit.RetrofitRestClient;
import com.mycaredoctor_india.util.AppUtils;
import com.mycaredoctor_india.util.MySharedPreferences;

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

public class ChangeLanguageActivity extends BaseActivity implements OnRadioBtnSelect {

    @BindView(R.id.txt_header_title)
    AppCompatTextView txtHeaderTitle;
    @BindView(R.id.ivRight)
    AppCompatImageView ivRight;
    @BindView(R.id.searchview)
    AppCompatEditText searchview;
    @BindView(R.id.swipeRefreshLayout)
    SwipeRefreshLayout swipeRefreshLayout;
    public SelectLanguageAdapter adapter;
    public ArrayList<Datum> list = new ArrayList<>();
    @BindView(R.id.lstLanguage)
    RecyclerView lstLanguage;
    String selectLanguage, getInt;
    @BindView(R.id.txt_no_data)
    AppCompatTextView txtNoData;
    @BindView(R.id.txtTryAgain)
    AppCompatTextView txtTryAgain;
    @BindView(R.id.img_search)
    AppCompatImageView imgSearch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_change_language);
        ButterKnife.bind(this);
        initView();
    }

    private void initView() {
        Intent intent = getIntent();
        getInt = intent.getStringExtra("LANGUAGE");
        txtNoData.setVisibility(View.GONE);
        txtTryAgain.setVisibility(View.GONE);
        txtHeaderTitle.setText(R.string.select_language);
        if (getInt.equals("LOGIN")) {
            ivRight.setVisibility(View.GONE);
        }
        imgSearch.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (TextUtils.isEmpty(Objects.requireNonNull(searchview.getText()).toString())) {
                    searchview.requestFocus();
                    showSnackBar(ChangeLanguageActivity.this, "Please write language name first!");
                } else {
                    AppUtils.hideSoftKeyboard(ChangeLanguageActivity.this);
                    list.clear();
                    searchLanguageAPI();
                }
            }
        });
        searchview.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                    AppUtils.hideSoftKeyboard(ChangeLanguageActivity.this);
                    list.clear();
                    searchLanguageAPI();
                    return true;
                }
                return false;
            }
        });

        languagelistAPI();

        swipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                txtNoData.setVisibility(View.GONE);
                txtTryAgain.setVisibility(View.GONE);
                searchview.setText("");
                list.clear();
                swipeRefreshLayout.setRefreshing(false);
                languagelistAPI();

            }
        });

    }

    /*
     * for search language api
     * */
    private void searchLanguageAPI() {
        if (AppUtils.isConnectedToInternet(getActivity())) {
            showProgressDialog(ChangeLanguageActivity.this);
            txtNoData.setVisibility(View.GONE);
            txtTryAgain.setVisibility(View.GONE);
            HashMap<String, String> params = new HashMap<>();
            params.put("user_device_id", MySharedPreferences.getMySharedPreferences().getDeviceId());
            params.put("language_search", AppUtils.getText(searchview));
            Call<LanguageList> call;
            call = RetrofitRestClient.getInstance().getLanguage_List_Api(params);
            if (call == null) return;
            call.enqueue(new Callback<LanguageList>() {
                @Override
                public void onResponse(@NonNull Call<LanguageList> call, @NonNull Response<LanguageList> response) {
                    hideProgressDialog();
                    LanguageList languageList;
                    if (response.isSuccessful()) {
                        languageList = response.body();
                        if (Objects.requireNonNull(languageList).getCode() == 200) {
                            lstLanguage.setVisibility(View.VISIBLE);
                            lstLanguage.setLayoutManager(new LinearLayoutManager(ChangeLanguageActivity.this));
                            list.addAll(languageList.getData());
                            adapter = new SelectLanguageAdapter(ChangeLanguageActivity.this, list, ChangeLanguageActivity.this);
                            lstLanguage.setAdapter(adapter);
                        } else if (Objects.requireNonNull(languageList).getCode() == 999) {
                            Toast.makeText(getActivity(), getResources().getString(R.string.unauthorize_attempt), Toast.LENGTH_LONG).show();
                            logout();
                        } else {
                            lstLanguage.setVisibility(View.GONE);
                            txtNoData.setVisibility(View.VISIBLE);
                            txtNoData.setText(languageList.getMessage());
                        }

                    } else {
                        showSnackBar(getActivity(), response.message());
                    }
                }

                @Override
                public void onFailure(@NonNull Call<LanguageList> call, @NonNull Throwable t) {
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

    /*
     * for language List api
     * */
    private void languagelistAPI() {
        if (AppUtils.isConnectedToInternet(getActivity())) {
            showProgressDialog(ChangeLanguageActivity.this);
            txtNoData.setVisibility(View.GONE);
            txtTryAgain.setVisibility(View.GONE);
            HashMap<String, String> params = new HashMap<>();
            params.put("user_device_id", MySharedPreferences.getMySharedPreferences().getDeviceId());
            Call<LanguageList> call;
            call = RetrofitRestClient.getInstance().getLanguage_List_Api(params);
            if (call == null) return;
            call.enqueue(new Callback<LanguageList>() {
                @Override
                public void onResponse(@NonNull Call<LanguageList> call, @NonNull Response<LanguageList> response) {
                    hideProgressDialog();
                    LanguageList languageList;
                    if (response.isSuccessful()) {
                        languageList = response.body();
                        if (Objects.requireNonNull(languageList).getCode() == 200) {
                            lstLanguage.setVisibility(View.VISIBLE);
                            lstLanguage.setLayoutManager(new LinearLayoutManager(ChangeLanguageActivity.this));
                            list.addAll(languageList.getData());
                            adapter = new SelectLanguageAdapter(ChangeLanguageActivity.this, list, ChangeLanguageActivity.this);
                            lstLanguage.setAdapter(adapter);
                        } else if (Objects.requireNonNull(languageList).getCode() == 999) {
                            Toast.makeText(getActivity(), getResources().getString(R.string.unauthorize_attempt), Toast.LENGTH_LONG).show();
                            logout();
                        } else {
                            lstLanguage.setVisibility(View.GONE);
                            txtNoData.setText(languageList.getMessage());
                            txtNoData.setVisibility(View.VISIBLE);
                        }
                    } else {
                        showSnackBar(getActivity(), response.message());
                    }
                }

                @Override
                public void onFailure(@NonNull Call<LanguageList> call, @NonNull Throwable t) {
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

    //run time validation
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
    @OnClick({R.id.ivBackArrow, R.id.ivRight, R.id.btn_submit})
    public void onViewClicked(View view) {
        switch (view.getId()) {
            case R.id.ivBackArrow:
                finish();
                AppUtils.finishFromLeftToRight(this);
                break;
            case R.id.ivRight:
                break;
            case R.id.btn_submit:
                MySharedPreferences.getMySharedPreferences().setLanguage(selectLanguage);
                AppUtils.finishFromLeftToRight(this);
                finish();
                break;
        }
    }

    @Override
    public void onClick_Radio(int pos) {
        list.get(pos).getId();
        selectLanguage = list.get(pos).getLanguageName();

    }

    //try again for reload after get connection
    @OnClick(R.id.txtTryAgain)
    public void onViewClicked() {
        list.clear();
        languagelistAPI();
    }
}
