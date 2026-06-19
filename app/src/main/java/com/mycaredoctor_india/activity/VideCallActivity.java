package com.mycaredoctor_india.activity;

import android.accounts.AuthenticatorException;
import android.accounts.NetworkErrorException;
import android.content.Context;
import android.content.Intent;
import android.content.res.AssetFileDescriptor;
import android.media.MediaPlayer;
import androidx.annotation.NonNull;
import android.os.Bundle;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.appcompat.widget.AppCompatTextView;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import com.mycaredoctor_india.model.GeneralResponse;
import com.mycaredoctor_india.R;
import com.mycaredoctor_india.retrofit.RetrofitRestClient;
import com.mycaredoctor_india.util.AppUtils;
import com.mycaredoctor_india.util.MySharedPreferences;
import com.mycaredoctor_india.video_calling.activity.MultiPartyActivity;

import java.net.SocketTimeoutException;
import java.util.HashMap;
import java.util.Objects;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class VideCallActivity extends BaseActivity {
    private static final String TAG = "VideCallActivity";
    @BindView(R.id.img_decline)
    AppCompatImageView img_decline;
    @BindView(R.id.img_accept)
    AppCompatImageView img_accept;
    @BindView(R.id.txt_name)
    AppCompatTextView txt_name;
    String amount="",name="", roomname="",conferene_user_id="",appointment_id="",conference_call="";
    int patient_id;
    MediaPlayer mediaPlayer = null;
    String type;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vide_call);
        ButterKnife.bind(this);
        name = getIntent().getStringExtra("NAME");
        roomname = getIntent().getStringExtra("ROOMNAME");
        type = getIntent().getStringExtra("TYPE");
        patient_id = getIntent().getIntExtra("PATIENT_ID", 0);
        conferene_user_id = getIntent().getStringExtra("CONFERENCE_USER_ID");
        amount = getIntent().getStringExtra("AMOUNT");
        //appointment_id = getIntent().getStringExtra("APPOINTMENT_ID");
        conference_call = getIntent().getStringExtra("CONFERENCE_CALL");

        txt_name.setText(name);

        //set ringtone
        if (type.equalsIgnoreCase("videocall")) {
            playSound(this, "ringtone.wav");
        }
        if (type.equalsIgnoreCase("disconnect")) {
            if (mediaPlayer != null) {
                mediaPlayer.release();
            }

            finish();

        }
    }
    private void sendNotification_rejectcall() {
        if (AppUtils.isConnectedToInternet(getActivity())) {
            showProgressDialog(VideCallActivity.this);
            HashMap<String, String> params = new HashMap<>();
            params.put("user_id", String.valueOf(MySharedPreferences.getMySharedPreferences().getDoctorID()));
            params.put("user_device_id", MySharedPreferences.getMySharedPreferences().getDeviceId());
            params.put("access_token", MySharedPreferences.getMySharedPreferences().getAccessToken());
            params.put("participate_id", "" + patient_id);
            params.put("role", "Doctor");

            Call<GeneralResponse> call;
            call = RetrofitRestClient.getInstance().get_RejectNotification(params);
            if (call == null) return;
            call.enqueue(new Callback<GeneralResponse>() {
                @Override
                public void onResponse(@NonNull Call<GeneralResponse> call, @NonNull Response<GeneralResponse> response) {
                    hideProgressDialog();
                    GeneralResponse listResponse;
                    if (response.isSuccessful()) {
                        listResponse = response.body();
                        if (Objects.requireNonNull(listResponse).getCode() == 200) {

                        } else if (Objects.requireNonNull(listResponse).getCode() == 999) {
                            Toast.makeText(getActivity(), getResources().getString(R.string.unauthorize_attempt), Toast.LENGTH_LONG).show();
                            logout();
                        } else {
                            showSnackBar(getActivity(), listResponse.getMessage());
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

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mediaPlayer != null)
            mediaPlayer.release();
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (mediaPlayer != null)
            mediaPlayer.release();
    }

    @OnClick({R.id.img_accept, R.id.img_decline})
    public void onclick(View view) {
        switch (view.getId()) {
            case R.id.img_decline:
                try {
                    if (mediaPlayer != null)
                        mediaPlayer.stop();
                } catch (Exception e) {
                }
                sendNotification_rejectcall();
                finish();
                break;
            case R.id.img_accept:
                try {
                    if (mediaPlayer != null)
                        mediaPlayer.stop();

                } catch (Exception e) {
                }
                startActivity(new Intent(VideCallActivity.this, MultiPartyActivity.class).putExtra("ROOMNAME", roomname).putExtra("PATIENT_ID", patient_id).putExtra("INTENT", "VideCallActivity").putExtra("CONFERENCE_CALL", conference_call).putExtra("AMOUNT", amount).putExtra("CONFERENCE_USER_ID", conferene_user_id));
                AppUtils.startFromRightToLeft(this);
                finish();
                break;
        }
    }

    //play sound
    public void playSound(final Context context, final String fileName) {
        mediaPlayer = new MediaPlayer();
        try {
            AssetFileDescriptor afd = context.getAssets().openFd(fileName);
            mediaPlayer.setDataSource(afd.getFileDescriptor(), afd.getStartOffset(), afd.getLength());
            afd.close();
            mediaPlayer.prepare();
        } catch (final Exception e) {
            e.printStackTrace();
        }
        mediaPlayer.setLooping(true);
        mediaPlayer.start();
    }
}
