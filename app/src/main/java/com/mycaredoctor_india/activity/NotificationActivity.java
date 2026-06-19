package com.mycaredoctor_india.activity;

import android.accounts.AuthenticatorException;
import android.accounts.NetworkErrorException;
import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.ItemTouchHelper;

import android.util.Log;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mycaredoctor_india.model.GeneralResponse;
import com.mycaredoctor_india.model.NotificationListResponse.NotificationList;
import com.mycaredoctor_india.R;
import com.mycaredoctor_india.adaptor.NotificationAdapter;
import com.mycaredoctor_india.dialog.TockenDialog;
import com.mycaredoctor_india.onclick_listener.OnVideoCall;
import com.mycaredoctor_india.pagination.EndlessRecyclerOnScrollListener;
import com.mycaredoctor_india.retrofit.RetrofitRestClient;
import com.mycaredoctor_india.retrofit.RetrofitRestClient_Encryption;
import com.mycaredoctor_india.util.AppUtils;
import com.mycaredoctor_india.util.MySharedPreferences;
import com.mycaredoctor_india.util.SwipeToDeleteCallback;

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

public class NotificationActivity extends BaseActivity implements OnVideoCall {

    @BindView(R.id.txt_header_title)
    AppCompatTextView txtHeaderTitle;
    @BindView(R.id.lstNotification)
    RecyclerView lstNotification;
    @BindView(R.id.swipeRefreshLayout)
    SwipeRefreshLayout swipeRefreshLayout;
    public boolean flag = false;
    TockenDialog dialog;
    ArrayList<NotificationList.Datum> list = new ArrayList<>();
    NotificationAdapter adapter;
    @BindView(R.id.txt_no_data)
    AppCompatTextView txtNoData;
    @BindView(R.id.txtTryAgain)
    AppCompatTextView txtTryAgain;
    @BindView(R.id.main_progress)
    ProgressBar mainProgress;
    private int TOTAL_PAGES;
    private static final int PAGE_START = 1;
    private int currentPage = PAGE_START;
    int notification_id;
    LinearLayoutManager linearLayoutManager;
    private EndlessRecyclerOnScrollListener endlessRecyclerOnScrollListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notification);
        ButterKnife.bind(this);
        initView();
    }

    private void initView() {
        txtHeaderTitle.setText(R.string.notifications);
        dialog = new TockenDialog(this);
        txtNoData.setVisibility(View.GONE);
        txtTryAgain.setVisibility(View.GONE);
        list.clear();
        setRecyclerView();
        NotificationlistAPI(currentPage);

        swipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                txtNoData.setVisibility(View.GONE);
                txtTryAgain.setVisibility(View.GONE);
                list.clear();
                setRecyclerView();
                swipeRefreshLayout.setRefreshing(false);
                NotificationlistAPI(currentPage);

            }
        });
    }

    //Setting recycler view
    private void setRecyclerView() {
        lstNotification.setHasFixedSize(true);
        adapter = new NotificationAdapter(getActivity(), list, this);
        linearLayoutManager = new LinearLayoutManager(getActivity(), LinearLayoutManager.VERTICAL, false);
        lstNotification.setLayoutManager(linearLayoutManager);//Linear Items
        lstNotification.setItemAnimator(new DefaultItemAnimator());
        lstNotification.setAdapter(adapter);
        endlessRecyclerOnScrollListener = new EndlessRecyclerOnScrollListener(linearLayoutManager) {
            @Override
            public void onLoadMore(int current_page) {
                NotificationlistAPI(current_page);
            }
        };
        lstNotification.addOnScrollListener(endlessRecyclerOnScrollListener);

    }

    private void enableSwipeToDeleteAndUndo() {
        SwipeToDeleteCallback swipeToDeleteCallback = new SwipeToDeleteCallback(this) {
            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int i) {
                final int position = viewHolder.getAdapterPosition();
                adapter.removeItem(position);
            }
        };

        ItemTouchHelper itemTouchhelper = new ItemTouchHelper(swipeToDeleteCallback);
        itemTouchhelper.attachToRecyclerView(lstNotification);
    }

    /*
     * for Notification List api
     * */
    private void NotificationlistAPI(final int page) {
        if (AppUtils.isConnectedToInternet(getActivity())) {
            if (page == 1) {
                mainProgress.setVisibility(View.VISIBLE);
            }

            txtNoData.setVisibility(View.GONE);
            txtTryAgain.setVisibility(View.GONE);
            lstNotification.setVisibility(View.VISIBLE);
            JSONObject params = new JSONObject();
            try {
                params.put("user_id", String.valueOf(MySharedPreferences.getMySharedPreferences().getDoctorID()));
                params.put("role", "Doctor");
                params.put("user_device_id", MySharedPreferences.getMySharedPreferences().getDeviceId());
                params.put("page", String.valueOf(page));
                params.put("access_token", MySharedPreferences.getMySharedPreferences().getAccessToken());
            } catch (JSONException e) {
                e.printStackTrace();
            }
            Log.e("Notification List--->", params.toString());
            JsonParser jsonParser = new JsonParser();
            JsonObject object = (JsonObject) jsonParser.parse(params.toString());

            Call<NotificationList> call;
            call = RetrofitRestClient_Encryption.getInstance().notificationList_Api(object);

            if (call == null) return;

            call.enqueue(new Callback<NotificationList>() {
                @Override
                public void onResponse(@NonNull Call<NotificationList> call, @NonNull Response<NotificationList> response) {
                    try {
                        NotificationList listResponse;
                        mainProgress.setVisibility(View.GONE);
                        if (response.isSuccessful()) {
                            listResponse = response.body();
                            if (Objects.requireNonNull(listResponse).getCode() == 200) {
                                lstNotification.setVisibility(View.VISIBLE);
                                TOTAL_PAGES = listResponse.getTotalpage();
                                adapter.getList().addAll(listResponse.getData());
                                adapter.notifyDataSetChanged();
                                enableSwipeToDeleteAndUndo();
                                adapter.setOnItemClickLister(new NotificationAdapter.OnItemClickLister() {
                                    @Override
                                    public void itemClicked(View view, int position) {
                                        isRead(position);
                                    }
                                });

                            } else if (Objects.requireNonNull(listResponse).getCode() == 999) {
                                Toast.makeText(getActivity(), getResources().getString(R.string.unauthorize_attempt), Toast.LENGTH_LONG).show();
                                logout();
                            } else if (Objects.requireNonNull(listResponse).getCode() == 301) {
                                if (page > TOTAL_PAGES && TOTAL_PAGES != 0) {
                                    txtNoData.setVisibility(View.GONE);
                                }
                                endlessRecyclerOnScrollListener.previousState();
                                adapter.showLoadMore(false);

                            } else {
                                txtNoData.setVisibility(View.VISIBLE);
                                txtNoData.setText(getResources().getString(R.string.data_Not_Found));
                                if (page > TOTAL_PAGES && TOTAL_PAGES != 0) {
                                    txtNoData.setVisibility(View.GONE);
                                }
                                endlessRecyclerOnScrollListener.previousState();
                                adapter.showLoadMore(false);

                            }

                        } else {
                            showSnackBar(getActivity(), response.message());
                            endlessRecyclerOnScrollListener.previousState();
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }

                @Override
                public void onFailure(@NonNull Call<NotificationList> call, @NonNull Throwable t) {
                    adapter.showLoadMore(false);
                    endlessRecyclerOnScrollListener.previousState();
                    mainProgress.setVisibility(View.GONE);
                    getMethodFailure(t);

                }
            });

        } else {
            mainProgress.setVisibility(View.GONE);
            adapter.showLoadMore(false);
            endlessRecyclerOnScrollListener.previousState();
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

    private void isRead(int position) {
        try {
            if (AppUtils.isConnectedToInternet(this)) {
                JSONObject params = new JSONObject();
                try {
                    params.put("id", "" + list.get(position).getId());
                    params.put("user_device_id", MySharedPreferences.getMySharedPreferences().getDeviceId());
                    params.put("access_token", MySharedPreferences.getMySharedPreferences().getAccessToken());
                } catch (JSONException e) {
                    e.printStackTrace();
                }
                Log.e("Notification Read --->", params.toString());

                JsonParser jsonParser = new JsonParser();
                JsonObject object = (JsonObject) jsonParser.parse(params.toString());

                Call<GeneralResponse> call;
                call = RetrofitRestClient_Encryption.getInstance().getRead(object);
                if (call == null) return;
                call.enqueue(new Callback<GeneralResponse>() {
                    @Override
                    public void onResponse(@NonNull Call<GeneralResponse> call, @NonNull Response<GeneralResponse> response) {
                        mainProgress.setVisibility(View.GONE);
                        GeneralResponse generalResponse;
                        if (response.isSuccessful()) {
                            generalResponse = response.body();
                            if (Objects.requireNonNull(generalResponse).getCode() == 200) {
                            } else if (Objects.requireNonNull(generalResponse).getCode() == 999) {
                                Toast.makeText(getActivity(), getResources().getString(R.string.unauthorize_attempt), Toast.LENGTH_LONG).show();
                                logout();
                            }
                            if (list.get(position).getNotificaitonType().equals("Connected")) {
                                if (flag == false) {
                                    flag = true;
                                    Intent intent = new Intent(NotificationActivity.this, MyPatientsActivity.class);
                                    startActivity(intent);
                                    finish();
                                }
                            } else if (list.get(position).getNotificaitonType().equals("Appointment") || list.get(position).getNotificaitonType().equals("videocall")) {
                                if (flag == false) {
                                    flag = true;
                                    Intent intent = new Intent(NotificationActivity.this, ScheduleListActivity.class);
                                    startActivity(intent);
                                    finish();
                                }
                            } else {
                                list.clear();
                                setRecyclerView();
                                NotificationlistAPI(currentPage);

                            }

                        } else {
                            showSnackBar(getActivity(), response.message());

                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<GeneralResponse> call, @NonNull Throwable t) {
                        mainProgress.setVisibility(View.GONE);
                        getMethodFailure(t);
                    }
                });

            } else {
                mainProgress.setVisibility(View.GONE);
                txtNoData.setText(getResources().getString(R.string.please_check_your_network));
            }
        } catch (Exception e) {
        }

    }

    //clcik
    @OnClick({R.id.ivBackArrow, R.id.ivRight})
    public void onViewClicked(View view) {
        switch (view.getId()) {
            case R.id.ivBackArrow:
                finish();
                AppUtils.finishFromLeftToRight(NotificationActivity.this);
                break;
            case R.id.ivRight:
                dialog.show();
                break;
        }
    }

    //try again
    @OnClick(R.id.txtTryAgain)
    public void onViewClicked() {
        list.clear();
        setRecyclerView();
        NotificationlistAPI(currentPage);
    }

    @Override
    public void onClick_VideoCall(int pos) {
        notification_id = list.get(pos).getId();
        list.remove(pos);
        adapter.notifyDataSetChanged();
        deleteNotificationApi();
    }

    //delete notification api
    private void deleteNotificationApi() {
        if (AppUtils.isConnectedToInternet(getActivity())) {
            JSONObject params = new JSONObject();
            try {
                params.put("user_id", String.valueOf(MySharedPreferences.getMySharedPreferences().getDoctorID()));
                params.put("role", "Doctor");
                params.put("user_device_id", MySharedPreferences.getMySharedPreferences().getDeviceId());
                params.put("id", String.valueOf(notification_id));
                params.put("access_token", MySharedPreferences.getMySharedPreferences().getAccessToken());

            } catch (JSONException e) {
                e.printStackTrace();
            }
            Log.e("Notification Delete--->", params.toString());

            JsonParser jsonParser = new JsonParser();
            JsonObject object = (JsonObject) jsonParser.parse(params.toString());

            Call<GeneralResponse> call;
            call = RetrofitRestClient_Encryption.getInstance().notification_Delete_Api(object);
            if (call == null) return;
            call.enqueue(new Callback<GeneralResponse>() {
                @Override
                public void onResponse(@NonNull Call<GeneralResponse> call, @NonNull Response<GeneralResponse> response) {
                    GeneralResponse generalResponse;
                    if (response.isSuccessful()) {
                        generalResponse = response.body();
                        if (Objects.requireNonNull(generalResponse).getCode() == 200) {
                            showSnackBar(getActivity(), generalResponse.getMessage());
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
                    getMethodFailure(t);
                }
            });

        } else {
            showSnackBar(getActivity(), getString(R.string.please_check_your_network));
        }
    }

}
