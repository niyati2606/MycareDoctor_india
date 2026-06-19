package com.mycaredoctor_india.activity;

import android.accounts.AuthenticatorException;
import android.accounts.NetworkErrorException;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.Toast;

import com.mycaredoctor_india.R;
import com.mycaredoctor_india.adaptor.VideoListAdaptor;
import com.mycaredoctor_india.dialog.TockenDialog;
import com.mycaredoctor_india.model.VideoListResponse;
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

public class VideoListActivity extends BaseActivity {
    ArrayList<VideoListResponse.Datum> list = new ArrayList<>();
    @BindView(R.id.rec_videolist)
    RecyclerView recVideolist;
    VideoListAdaptor videoListAdaptor;
    @BindView(R.id.txt_no_data)
    AppCompatTextView txtNoData;
    @BindView(R.id.txtTryAgain)
    AppCompatTextView txtTryAgain;
    @BindView(R.id.ivBackArrow)
    AppCompatImageView ivBackArrow;
    @BindView(R.id.txt_header_title)
    AppCompatTextView txtHeaderTitle;
    @BindView(R.id.ivRight)
    AppCompatImageView ivRight;
    @BindView(R.id.rl_header)
    LinearLayout rlHeader;
    TockenDialog dialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_video_list);
        ButterKnife.bind(this);
        initview();

    }

    /*
     * initialize the view
     * */
    private void initview() {
        dialog = new TockenDialog(this);
        txtHeaderTitle.setText(getString(R.string.videocalls));
        videolistApi();
    }

    /*
     * for video call list api
     * */
    private void videolistApi() {

        if (AppUtils.isConnectedToInternet(this)) {
            showProgressDialog(getActivity());
            HashMap<String, String> params = new HashMap<>();
            params.put("user_id", "" + MySharedPreferences.getMySharedPreferences().getDoctorID());
            params.put("access_token", MySharedPreferences.getMySharedPreferences().getAccessToken());
            params.put("user_device_id", MySharedPreferences.getMySharedPreferences().getDeviceId());
            Call<VideoListResponse> call;
            call = RetrofitRestClient.getInstance().getVideoList(params);

            if (call == null) return;
            call.enqueue(new Callback<VideoListResponse>() {
                @Override
                public void onResponse(@NonNull Call<VideoListResponse> call, @NonNull Response<VideoListResponse> response) {
                    hideProgressDialog();
                    VideoListResponse videoListResponse;
                    if (response.isSuccessful()) {
                        videoListResponse = response.body();
                        if (Objects.requireNonNull(videoListResponse).getCode() == 200) {
                            list.addAll(videoListResponse.getData());
                            recVideolist.setLayoutManager(new LinearLayoutManager(VideoListActivity.this));
                            videoListAdaptor = new VideoListAdaptor(VideoListActivity.this, list);
                            recVideolist.setAdapter(videoListAdaptor);
                        } else if (Objects.requireNonNull(videoListResponse).getCode() == 999) {
                            Toast.makeText(getActivity(), getResources().getString(R.string.unauthorize_attempt), Toast.LENGTH_LONG).show();
                            logout();
                        } else {
                            recVideolist.setVisibility(View.GONE);
                            txtNoData.setText(videoListResponse.getMessage());
                            txtNoData.setVisibility(View.VISIBLE);
                        }
                    } else {
                        showSnackBar(getActivity(), response.message());
                    }
                }

                @Override
                public void onFailure(@NonNull Call<VideoListResponse> call, @NonNull Throwable t) {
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
     * validation for connection
     * */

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
     * click
     * */
    @OnClick({R.id.ivBackArrow, R.id.ivRight, R.id.txtTryAgain})
    public void onViewClicked(View view) {
        switch (view.getId()) {
            case R.id.ivBackArrow:
                finish();
                break;
            case R.id.ivRight:
                dialog.show();
                break;
            case R.id.txtTryAgain:
                videolistApi();
                break;
        }
    }
}
