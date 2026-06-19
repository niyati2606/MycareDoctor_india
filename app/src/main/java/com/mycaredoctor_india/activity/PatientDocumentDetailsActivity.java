package com.mycaredoctor_india.activity;

import android.Manifest;
import android.accounts.AuthenticatorException;
import android.accounts.NetworkErrorException;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.MediaPlayer;
import android.media.MediaRecorder;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.SystemClock;
import android.text.TextUtils;
import android.transition.TransitionManager;
import android.util.Base64;
import android.util.Log;
import android.view.View;
import android.widget.SeekBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mycaredoctor_india.R;
import com.mycaredoctor_india.adaptor.PatientFolderAdapter;
import com.mycaredoctor_india.dialog.AudioNoteDialog;
import com.mycaredoctor_india.dialog.CreateNoteDialog;
import com.mycaredoctor_india.dialog.TockenDialog;
import com.mycaredoctor_india.model.DocumentCountResponse;
import com.mycaredoctor_india.model.GeneralResponse;
import com.mycaredoctor_india.model.PatientFolderListResponse.PatientFolderListResponse;
import com.mycaredoctor_india.retrofit.RetrofitRestClient;
import com.mycaredoctor_india.retrofit.RetrofitRestClient_Encryption;
import com.mycaredoctor_india.util.AppUtils;
import com.mycaredoctor_india.util.MySharedPreferences;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.net.SocketTimeoutException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Objects;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PatientDocumentDetailsActivity extends BaseActivity {

    @BindView(R.id.txt_header_title)
    AppCompatTextView txtHeaderTitle;
    @BindView(R.id.btn_write_note)
    AppCompatTextView btnWriteNote;
    @BindView(R.id.lstFolder)
    RecyclerView lstFolder;
    @BindView(R.id.img_icon)
    AppCompatImageView img_icon;
    @BindView(R.id.txt_history_record)
    AppCompatTextView txtHistoryRecord;
    @BindView(R.id.txt_doctor_notes_record)
    AppCompatTextView txtDoctorNotesRecord;
    @BindView(R.id.txt_no_dataa)
    AppCompatTextView txtNoDataa;
    CreateNoteDialog noteDialog;
    AudioNoteDialog audioNoteDialog;
    TockenDialog dialog;
    String strPatient_name = "";
    String audio_string;
    int patient_id;
    PatientFolderAdapter adapter;
    ArrayList<PatientFolderListResponse.Datum> list = new ArrayList<>();

    private MediaRecorder mRecorder;
    private MediaPlayer mPlayer;
    private String fileName = null, currentTime = "";
    private int lastProgress = 0;
    private Handler mHandler = new Handler();
    private int RECORD_AUDIO_REQUEST_CODE = 123;
    private boolean isPlaying = false;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_patient_document_details);
        ButterKnife.bind(this);

        initView();

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            getPermissionToRecordAudio();
        }
    }

    //initialize
    private void initView() {
        Intent i = getIntent();
        patient_id = i.getIntExtra("PATIENT_ID", 0);
        strPatient_name = i.getStringExtra("PATIENT_NAME");
        dialog = new TockenDialog(this);
        txtHeaderTitle.setText(strPatient_name + "'s" + " " + getResources().getString(R.string.documents));
        noteDialog = new CreateNoteDialog(this);
        audioNoteDialog = new AudioNoteDialog(this);
        documentCountApi();
    }

    //document count list
    private void documentCountApi() {
        if (AppUtils.isConnectedToInternet(getActivity())) {
            showProgressDialog(PatientDocumentDetailsActivity.this);
            JSONObject params = new JSONObject();
            try {
                params.put("user_id", MySharedPreferences.getMySharedPreferences().getDoctorID()).toString();
                params.put("user_device_id", MySharedPreferences.getMySharedPreferences().getDeviceId());
                params.put("access_token", MySharedPreferences.getMySharedPreferences().getAccessToken());
                params.put("patient_user_id", ""+patient_id);
            } catch (JSONException e) {
                e.printStackTrace();
            }
            Log.e("DocumentCount --->", params.toString());

            JsonParser jsonParser = new JsonParser();
            JsonObject object = (JsonObject) jsonParser.parse(params.toString());

            Call<DocumentCountResponse> call;
            call = RetrofitRestClient_Encryption.getInstance().documentCount_Api(object);
            if (call == null) return;

            call.enqueue(new Callback<DocumentCountResponse>() {
                @Override
                public void onResponse(@NonNull Call<DocumentCountResponse> call, @NonNull Response<DocumentCountResponse> response) {
                    DocumentCountResponse countResponse;
                    if (response.isSuccessful()) {
                        countResponse = response.body();
                        if (Objects.requireNonNull(countResponse).getCode() == 200) {

                            txtHistoryRecord.setText(countResponse.getData().getPrescriptionCount() + " " + getResources().getString(R.string.records));
                            txtDoctorNotesRecord.setText(countResponse.getData().getPhysicianCommentCount() + " " + getResources().getString(R.string.records));
                            patientDocumentlistAPI();
                        } else if (Objects.requireNonNull(countResponse).getCode() == 999) {
                            Toast.makeText(getActivity(), getResources().getString(R.string.unauthorize_attempt), Toast.LENGTH_LONG).show();
                            logout();
                        } else {
                            hideProgressDialog();
                        }
                    } else {
                        hideProgressDialog();
                        showSnackBar(getActivity(), response.message());
                    }
                }

                @Override
                public void onFailure(@NonNull Call<DocumentCountResponse> call, @NonNull Throwable t) {
                    hideProgressDialog();
                    getMethodFailure(t);
                }
            });

        } else {
            showSnackBar(getActivity(), getString(R.string.please_check_your_network));
        }
    }

    /*
     * for patient Document List api
     * */
    private void patientDocumentlistAPI() {
        if (AppUtils.isConnectedToInternet(getActivity())) {
            list.clear();
            JSONObject params = new JSONObject();
            try {
                params.put("user_id", String.valueOf(MySharedPreferences.getMySharedPreferences().getDoctorID()));
                params.put("user_device_id", MySharedPreferences.getMySharedPreferences().getDeviceId());
                params.put("patient_user_id", String.valueOf(patient_id));
                params.put("access_token", MySharedPreferences.getMySharedPreferences().getAccessToken());
            } catch (JSONException e) {
                e.printStackTrace();
            }
            Log.e("Document --->", params.toString());

            JsonParser jsonParser = new JsonParser();
            JsonObject object = (JsonObject) jsonParser.parse(params.toString());

            Call<PatientFolderListResponse> call;
            call = RetrofitRestClient_Encryption.getInstance().folder_Document_Api(object);
            if (call == null) return;

            call.enqueue(new Callback<PatientFolderListResponse>() {
                @Override
                public void onResponse(@NonNull Call<PatientFolderListResponse> call, @NonNull Response<PatientFolderListResponse> response) {
                    hideProgressDialog();
                    PatientFolderListResponse listResponse;
                    if (response.isSuccessful()) {
                        listResponse = response.body();
                        if (Objects.requireNonNull(listResponse).getCode() == 200) {

                            list.addAll(listResponse.getData());
                            lstFolder.setLayoutManager(new LinearLayoutManager(PatientDocumentDetailsActivity.this));
                            adapter = new PatientFolderAdapter(PatientDocumentDetailsActivity.this, list);
                            lstFolder.setAdapter(adapter);

                            adapter.setOnItemClickLister(new PatientFolderAdapter.OnItemClickLister() {
                                @Override
                                public void itemClicked(View view, int position) {
                                    startActivity(new Intent(PatientDocumentDetailsActivity.this, DocumentActivity.class)
                                            .putExtra("FOLDER_ID", list.get(position).getId())
                                            .putExtra("PATIENT_ID", patient_id));
                                    AppUtils.startFromRightToLeft(PatientDocumentDetailsActivity.this);
                                }
                            });

                        } else if (Objects.requireNonNull(listResponse).getCode() == 999) {
                            Toast.makeText(getActivity(), getResources().getString(R.string.unauthorize_attempt), Toast.LENGTH_LONG).show();
                            logout();
                        } else {
                            //showSnackBar(getActivity(), listResponse.getMessage());
                            lstFolder.setVisibility(View.GONE);
                            txtNoDataa.setVisibility(View.VISIBLE);
                            txtNoDataa.setText(listResponse.getMessage());
                        }

                    } else {
                        showSnackBar(getActivity(), response.message());
                    }
                }

                @Override
                public void onFailure(@NonNull Call<PatientFolderListResponse> call, @NonNull Throwable t) {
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

    //click
    @OnClick({R.id.ivBackArrow, R.id.ivRight, R.id.img_icon, R.id.btn_write_note, R.id.rl_medical_history, R.id.rl_doctor_notes})
    public void onViewClicked(View view) {
        switch (view.getId()) {
            case R.id.ivBackArrow:
                finish();
                AppUtils.finishFromLeftToRight(PatientDocumentDetailsActivity.this);
                break;
            case R.id.ivRight:
                dialog.show();
                break;
            case R.id.btn_write_note:
                showNoteDialog();
                break;
            case R.id.img_icon:
                selectImage();
                break;
            case R.id.rl_medical_history:
                startActivity(new Intent(PatientDocumentDetailsActivity.this, SelectDoctorActivity.class)
                        .putExtra("PATIENT_ID", patient_id).putExtra("PATIENT_ID", patient_id)
                        .putExtra("SELECT", "MEDICAL"));
                AppUtils.startFromRightToLeft(this);
                break;
            case R.id.rl_doctor_notes:
                startActivity(new Intent(PatientDocumentDetailsActivity.this, SelectDoctorActivity.class)
                        .putExtra("PATIENT_NAME", strPatient_name).putExtra("PATIENT_ID", patient_id)
                        .putExtra("SELECT", "NOTES"));
                AppUtils.startFromRightToLeft(this);
                break;

        }
    }

    //select image for camera
    private void selectImage() {
        final CharSequence[] items = {getString(R.string.writenote), getString(R.string.audionote), getString(R.string.cancel)};
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        //  builder.setTitle(getString(R.string.add_photo));
        builder.setItems(items, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int item) {
                if (items[item].equals(getString(R.string.writenote))) {
                    showNoteDialog();
                } else if (items[item].equals(getString(R.string.audionote))) {
                    showAudioNoteDialog();
                } else if (items[item].equals(getString(R.string.cancel))) {
                    dialog.dismiss();
                }
            }
        });
        builder.show();
    }

    private void showNoteDialog() {
        noteDialog.show();
        noteDialog.edtWriteNote.setText("");
        noteDialog.btnWriteNote.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (writeNotesValidation()) {
                    AppUtils.hideSoftKeyboard(getActivity());
                    addNotesAPI();
                    noteDialog.dismiss();
                }
            }
        });
        noteDialog.btnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AppUtils.hideSoftKeyboard(getActivity());
                noteDialog.dismiss();
            }
        });
    }

    private void showAudioNoteDialog() {
        audioNoteDialog.show();
        audioNoteDialog.imgClose.setOnClickListener(view -> {
            audioNoteDialog.dismiss();
        });
        audioNoteDialog.imageViewRecord.setOnClickListener(view -> {
            prepareforRecording();
            startRecording();
        });
        audioNoteDialog.imageViewPlay.setOnClickListener(view -> {
            if (!isPlaying && fileName != null) {
                isPlaying = true;
                startPlaying();
            } else {
                isPlaying = false;
                stopPlaying();
            }
        });
        audioNoteDialog.imageViewStop.setOnClickListener(view -> {
            prepareforStop();
            stopRecording();
        });
    }

    private void prepareforStop() {
        TransitionManager.beginDelayedTransition(audioNoteDialog.linearLayoutRecorder);
        audioNoteDialog.imageViewRecord.setVisibility(View.VISIBLE);
        audioNoteDialog.imageViewStop.setVisibility(View.GONE);
        audioNoteDialog.linearLayoutPlay.setVisibility(View.GONE);
    }

    private void prepareforRecording() {
        TransitionManager.beginDelayedTransition(audioNoteDialog.linearLayoutRecorder);
        audioNoteDialog.imageViewRecord.setVisibility(View.GONE);
        audioNoteDialog.imageViewStop.setVisibility(View.VISIBLE);
        audioNoteDialog.linearLayoutPlay.setVisibility(View.GONE);
    }

    private void stopPlaying() {
        try {
            mPlayer.release();
        } catch (Exception e) {
            e.printStackTrace();
        }
        mPlayer = null;
        //showing the play button
        audioNoteDialog.imageViewPlay.setImageResource(R.drawable.ic_play);
        audioNoteDialog.chronometer.stop();

    }

    private void startRecording() {
        mRecorder = new MediaRecorder();
        mRecorder.setAudioSource(MediaRecorder.AudioSource.MIC);
        mRecorder.setOutputFormat(MediaRecorder.OutputFormat.THREE_GPP);
        File root = android.os.Environment.getExternalStorageDirectory();
        File file = new File(root.getAbsolutePath() + "/.MycareDoctor/Audios");
        if (!file.exists()) {
            file.mkdirs();
        }

        currentTime = String.valueOf(System.currentTimeMillis());
        fileName = root.getAbsolutePath() + "/.MycareDoctor/Audios/" + String.valueOf(currentTime + ".mp4");
        mRecorder.setOutputFile(fileName);
        mRecorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC);
        mRecorder.setAudioEncodingBitRate(16000);
        mRecorder.setAudioChannels(1);
        mRecorder.setAudioSamplingRate(44100);

        try {
            mRecorder.prepare();
            mRecorder.start();
        } catch (IOException e) {
            e.printStackTrace();
        }
        lastProgress = 0;
        audioNoteDialog.seekBar.setProgress(0);
        stopPlaying();
        // making the imageview a stop button
        //starting the chronometer
        audioNoteDialog.chronometer.setBase(SystemClock.elapsedRealtime());
        audioNoteDialog.chronometer.start();
    }


    private void stopRecording() {
        try {
            mRecorder.stop();
            mRecorder.release();
        } catch (Exception e) {
            e.printStackTrace();
        }
        mRecorder = null;
        //starting the chronometer
        audioNoteDialog.chronometer.stop();
        audioNoteDialog.chronometer.setBase(SystemClock.elapsedRealtime());
        //showing the play button
        Toast.makeText(this, "Recording saved successfully.", Toast.LENGTH_SHORT).show();
        audioNoteDialog.dismiss();
        uploadAudioApi();
    }


    private void startPlaying() {
        mPlayer = new MediaPlayer();
        try {
            mPlayer.setDataSource(fileName);
            mPlayer.prepare();
            mPlayer.start();
        } catch (IOException e) {
        }
        //making the imageview pause button
        audioNoteDialog.imageViewPlay.setImageResource(R.drawable.ic_pause);

        audioNoteDialog.seekBar.setProgress(lastProgress);
        mPlayer.seekTo(lastProgress);
        audioNoteDialog.seekBar.setMax(mPlayer.getDuration());
        seekUpdation();
        audioNoteDialog.chronometer.start();


        mPlayer.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
            @Override
            public void onCompletion(MediaPlayer mp) {
                audioNoteDialog.imageViewPlay.setImageResource(R.drawable.ic_play);
                isPlaying = false;
                audioNoteDialog.chronometer.stop();
            }
        });

        audioNoteDialog.seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (mPlayer != null && fromUser) {
                    mPlayer.seekTo(progress);
                    audioNoteDialog.chronometer.setBase(SystemClock.elapsedRealtime() - mPlayer.getCurrentPosition());
                    lastProgress = progress;
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {

            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {

            }
        });
    }

    Runnable runnable = new Runnable() {
        @Override
        public void run() {
            seekUpdation();
        }
    };

    private void seekUpdation() {
        if (mPlayer != null) {
            int mCurrentPosition = mPlayer.getCurrentPosition();
            audioNoteDialog.seekBar.setProgress(mCurrentPosition);
            lastProgress = mCurrentPosition;
        }

        mHandler.postDelayed(runnable, 100);
    }


    /*
     * for write Notes api
     * */
    private void addNotesAPI() {
        if (AppUtils.isConnectedToInternet(getActivity())) {
            showProgressDialog(PatientDocumentDetailsActivity.this);
            JSONObject params = new JSONObject();
            try {
                if (MySharedPreferences.getMySharedPreferences().getAccositedType().equalsIgnoreCase("Hospital")) {
                    params.put("hospital_id", String.valueOf(MySharedPreferences.getMySharedPreferences().getHospitalId()));
                }
                params.put("patient_user_id", String.valueOf(patient_id));
                params.put("dr_user_id", String.valueOf(MySharedPreferences.getMySharedPreferences().getDoctorID()));
                params.put("title", "test");
                params.put("comment", noteDialog.edtWriteNote.getText().toString());
                params.put("access_token", MySharedPreferences.getMySharedPreferences().getAccessToken());
                params.put("user_device_id", MySharedPreferences.getMySharedPreferences().getDeviceId());
            } catch (JSONException e) {
                e.printStackTrace();
            }
            Log.e("Notes --->", params.toString());

            JsonParser jsonParser = new JsonParser();
            JsonObject object = (JsonObject) jsonParser.parse(params.toString());

            Call<GeneralResponse> call;
            call = RetrofitRestClient_Encryption.getInstance().addNote(object);
            if (call == null) return;

            call.enqueue(new Callback<GeneralResponse>() {
                @Override
                public void onResponse(@NonNull Call<GeneralResponse> call, @NonNull Response<GeneralResponse> response) {
                    hideProgressDialog();
                    GeneralResponse generalResponse;
                    if (response.isSuccessful()) {
                        generalResponse = response.body();
                        if (Objects.requireNonNull(generalResponse).getCode() == 200) {
                            documentCountApi();
                            Toast.makeText(PatientDocumentDetailsActivity.this, generalResponse.getMessage(), Toast.LENGTH_SHORT).show();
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
            showSnackBar(getActivity(), getString(R.string.no_internet));
        }
    }

    /***check validation***/
    private boolean writeNotesValidation() {
        if (TextUtils.isEmpty(AppUtils.getText(noteDialog.edtWriteNote))) {
            AppUtils.showToast(getActivity(), getResources().getString(R.string.please_enter_note));
            return false;
        } else {
            return true;
        }
    }

    @RequiresApi(api = Build.VERSION_CODES.M)
    public void getPermissionToRecordAudio() {
        // 1) Use the support library version ContextCompat.checkSelfPermission(...) to avoid
        // checking the build version since Context.checkSelfPermission(...) is only available
        // in Marshmallow
        // 2) Always check for permission (even if permission has already been granted)
        // since the user can revoke permissions at any time through Settings
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED
                || ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED
                || ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {

            // The permission is NOT already granted.
            // Check if the user has been asked about this permission already and denied
            // it. If so, we want to give more explanation about why the permission is needed.
            // Fire off an async request to actually get the permission
            // This will show the standard permission request dialog UI
            requestPermissions(new String[]{Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.RECORD_AUDIO, Manifest.permission.WRITE_EXTERNAL_STORAGE},
                    RECORD_AUDIO_REQUEST_CODE);

        }
    }

    // Callback with the request from calling requestPermissions(...)
    @RequiresApi(api = Build.VERSION_CODES.M)
    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String permissions[],
                                           @NonNull int[] grantResults) {
        // Make sure it's our original READ_CONTACTS request
        if (requestCode == RECORD_AUDIO_REQUEST_CODE) {
            if (grantResults.length == 3 &&
                    grantResults[0] == PackageManager.PERMISSION_GRANTED
                    && grantResults[1] == PackageManager.PERMISSION_GRANTED
                    && grantResults[2] == PackageManager.PERMISSION_GRANTED) {
                //Toast.makeText(this, "Record Audio permission granted", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "You must give permissions to use this app. App is exiting.", Toast.LENGTH_SHORT).show();
                finishAffinity();
            }
        }
    }


    /**
     * uploadapi
     **/
    private void uploadAudioApi() {
        if (AppUtils.isConnectedToInternet(getActivity())) {
            byte[] audioBytes;
            try {
                // Just to check file size.. Its is correct i-e; Not Zero
                File audioFile = new File(fileName);
                long fileSize = audioFile.length();

                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                FileInputStream fis = new FileInputStream(new File(fileName));
                byte[] buf = new byte[1024];
                int n;
                while (-1 != (n = fis.read(buf)))
                    baos.write(buf, 0, n);
                audioBytes = baos.toByteArray();
                // Here goes the Base64 string
                audio_string = Base64.encodeToString(audioBytes, Base64.DEFAULT);

            } catch (Exception e) { }
            showProgressDialog(getActivity());
            JSONObject params = new JSONObject();
            try {
                if (MySharedPreferences.getMySharedPreferences().getAccositedType().equalsIgnoreCase("Hospital")) {
                    params.put("hospital_id", String.valueOf(MySharedPreferences.getMySharedPreferences().getHospitalId()));
                }
                params.put("patient_user_id", String.valueOf(patient_id));
                params.put("dr_user_id",String.valueOf(MySharedPreferences.getMySharedPreferences().getDoctorID()));
                params.put("access_token",MySharedPreferences.getMySharedPreferences().getAccessToken());
                params.put("user_device_id",MySharedPreferences.getMySharedPreferences().getDeviceId());
                params.put("title", "MyCare_" + String.valueOf(currentTime));
                params.put("audio_file", "" + audio_string);

            } catch (JSONException e) {
                e.printStackTrace();
            }
            Log.e("Upload Audio --->", params.toString());

            JsonParser jsonParser = new JsonParser();
            JsonObject object = (JsonObject) jsonParser.parse(params.toString());

            /*MultipartBody.Part partbody1 = null;
            if (fileName.length() > 0) {
                File file = new File(fileName);
                RequestBody reqFile1 = RequestBody.create(MediaType.parse("audio/*"), file);
                partbody1 = MultipartBody.Part.createFormData("audio_file", file.getName(), reqFile1);
            }*/

            Call<GeneralResponse> call;
            call = RetrofitRestClient_Encryption.getInstance().getuploadaudiofile(object);
            if (call == null) return;

            call.enqueue(new Callback<GeneralResponse>() {
                @Override
                public void onResponse(@NonNull Call<GeneralResponse> call, @NonNull Response<GeneralResponse> response) {
                    hideProgressDialog();
                    GeneralResponse generalResponse;
                    if (response.isSuccessful()) {
                        generalResponse = response.body();
                        if (Objects.requireNonNull(generalResponse).getCode() == 200) {
                            Toast.makeText(PatientDocumentDetailsActivity.this, generalResponse.getMessage(), Toast.LENGTH_SHORT).show();
                            documentCountApi();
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
}
