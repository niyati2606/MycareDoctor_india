package com.mycaredoctor_india.activity;

import android.accounts.AuthenticatorException;
import android.accounts.NetworkErrorException;
import android.content.Intent;
import android.media.MediaPlayer;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Chronometer;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mycaredoctor_india.R;
import com.mycaredoctor_india.adaptor.AudioNoteAdapter;
import com.mycaredoctor_india.adaptor.PatientNoteAdapter;
import com.mycaredoctor_india.dialog.EditNoteDialog;
import com.mycaredoctor_india.dialog.TockenDialog;
import com.mycaredoctor_india.model.AudioNote.AudioNoeRSponseData;
import com.mycaredoctor_india.model.AudioNote.AudioNoteResponse;
import com.mycaredoctor_india.model.GeneralResponse;
import com.mycaredoctor_india.model.NoteListResponse.NoteList;
import com.mycaredoctor_india.model.NoteListResponse.NoteListResponse;
import com.mycaredoctor_india.onclick_listener.OnRadioBtnSelect;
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
import butterknife.OnClick;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PatientNoteActivity extends BaseActivity implements OnRadioBtnSelect {

    @BindView(R.id.txt_header_title)
    AppCompatTextView txtHeaderTitle;
    @BindView(R.id.lstPatientNote)
    RecyclerView lstPatientNote;
    @BindView(R.id.lstPatientNotea)
    RecyclerView lstPatientNotea;
    @BindView(R.id.swipeRefreshLayout)
    SwipeRefreshLayout swipeRefreshLayout;
    @BindView(R.id.swipeRefreshLayouta)
    SwipeRefreshLayout swipeRefreshLayouta;
    EditNoteDialog editNoteDialog;
    public PatientNoteAdapter adapter;
    public ArrayList<NoteList> list = new ArrayList<>();
    public ArrayList<AudioNoeRSponseData> recordingArrayList = new ArrayList<>();
    TockenDialog dialog;
    String strEditNote = "", strPatient_name = "", getIntent = "";
    int noteId, patient_id, doctor_id;
    @BindView(R.id.txt_no_data)
    AppCompatTextView txtNoData;
    @BindView(R.id.txt_no_dataa)
    AppCompatTextView txtNoDataa;
    @BindView(R.id.txtTryAgain)
    AppCompatTextView txtTryAgain;
    @BindView(R.id.txtTryAgaina)
    AppCompatTextView txtTryAgaina;
    @BindView(R.id.lltextnote)
    RelativeLayout lltextnote;
    @BindView(R.id.llaudionote)
    RelativeLayout llaudionote;
    @BindView(R.id.txt_registerhospital)
    AppCompatTextView txt_registerhospital;
    AudioNoteAdapter audionoteadapter;
    String hospitalid;
    @BindView(R.id.txt_allhospital)
    AppCompatTextView txt_allhospital;
    @BindView(R.id.main_progress)
    ProgressBar mainProgress;
    @BindView(R.id.main_progress2)
    ProgressBar mainProgress2;
    private MediaPlayer mPlayer;
    private Chronometer chronometer;
    private ImageView imageViewPlay;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_patient_note);
        ButterKnife.bind(this);
        initView();
    }

    //initialize
    private void initView() {
        Intent i = getIntent();
        patient_id = i.getIntExtra("PATIENT_ID", 0);
        strPatient_name = i.getStringExtra("PATIENT_NAME");
        getIntent = i.getStringExtra("NOTES"); //SELECT_PATIENT  //SELECT_DOCTOR
        doctor_id = i.getIntExtra("DOCTOR_ID", 0);
        hospitalid = String.valueOf(i.getStringExtra("HOSPITLID"));

        txtNoData.setVisibility(View.GONE);
        txtTryAgain.setVisibility(View.GONE);
        txtHeaderTitle.setText(strPatient_name + "'s" + " " + getResources().getString(R.string.notes));
        dialog = new TockenDialog(this);
        editNoteDialog = new EditNoteDialog(this);

        if (getIntent.equals("SELECT_PATIENT")) {
            noteslistAPI(MySharedPreferences.getMySharedPreferences().getDoctorID());
        } else if (getIntent.equals("SELECT_DOCTOR")) {
            noteslistAPI(doctor_id);
        }

        swipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                list.clear();
                txtNoData.setVisibility(View.GONE);
                txtTryAgain.setVisibility(View.GONE);
                swipeRefreshLayout.setRefreshing(false);
                if (getIntent.equals("SELECT_PATIENT")) {
                    noteslistAPI(MySharedPreferences.getMySharedPreferences().getDoctorID());
                } else if (getIntent.equals("SELECT_DOCTOR")) {
                    noteslistAPI(doctor_id);
                }
            }
        });

    }

    /*private void stopPlaying() {
        try{
            mPlayer.release();
        }catch (Exception e){
            e.printStackTrace();
        }
        mPlayer = null;
        //showing the play button
        imageViewPlay.setImageResource(R.drawable.ic_play);
        chronometer.stop();
    }*/

    /*
     * for note List api
     * */
    private void noteslistAPI(int doctor_id) {
        if (AppUtils.isConnectedToInternet(getActivity())) {
            list.clear();
            mainProgress.setVisibility(View.VISIBLE);
            txtNoData.setVisibility(View.GONE);
            txtTryAgain.setVisibility(View.GONE);
            lstPatientNote.setVisibility(View.VISIBLE);
            JSONObject params = new JSONObject();
            try {
                if (!hospitalid.equals("null")) {
                    if (hospitalid.length() > 0)
                        params.put("hospital_id", hospitalid);
                } else {
                    if (MySharedPreferences.getMySharedPreferences().getAccositedType().equalsIgnoreCase("Hospital")) {
                        params.put("hospital_id", "" + MySharedPreferences.getMySharedPreferences().getHospitalId());
                    }
                }
                params.put("patient_user_id", String.valueOf(patient_id));
                params.put("dr_user_id", String.valueOf(doctor_id));
                params.put("access_token", MySharedPreferences.getMySharedPreferences().getAccessToken());
                params.put("user_device_id", MySharedPreferences.getMySharedPreferences().getDeviceId());

            } catch (JSONException e) {
                e.printStackTrace();
            }
            Log.e("Notes --->", params.toString());

            JsonParser jsonParser = new JsonParser();
            JsonObject object = (JsonObject) jsonParser.parse(params.toString());

            Call<NoteListResponse> call;
            call = RetrofitRestClient_Encryption.getInstance().noteList(object);
            if (call == null) return;

            call.enqueue(new Callback<NoteListResponse>() {
                @Override
                public void onResponse(@NonNull Call<NoteListResponse> call, @NonNull Response<NoteListResponse> response) {
                    mainProgress.setVisibility(View.GONE);
                    NoteListResponse listResponse;
                    if (response.isSuccessful()) {
                        listResponse = response.body();
                        if (Objects.requireNonNull(listResponse).getCode() == 200) {
                            list.addAll(listResponse.getData());
                            lstPatientNote.setLayoutManager(new LinearLayoutManager(PatientNoteActivity.this));
                            adapter = new PatientNoteAdapter(PatientNoteActivity.this, list, PatientNoteActivity.this, getIntent);
                            lstPatientNote.setAdapter(adapter);
                        } else if (Objects.requireNonNull(listResponse).getCode() == 999) {
                            Toast.makeText(getActivity(), getResources().getString(R.string.unauthorize_attempt), Toast.LENGTH_LONG).show();
                            logout();
                        } else {
                            lstPatientNote.setVisibility(View.GONE);
                            txtNoData.setText(listResponse.getMessage());
                            txtNoData.setVisibility(View.VISIBLE);
                        }

                    } else {
                        showSnackBar(getActivity(), response.message());
                    }
                }

                @Override
                public void onFailure(@NonNull Call<NoteListResponse> call, @NonNull Throwable t) {
                    mainProgress.setVisibility(View.GONE);
                    getMethodFailure(t);
                }
            });

        } else {
            lstPatientNote.setVisibility(View.GONE);
            txtNoData.setVisibility(View.VISIBLE);
            txtNoData.setText(getResources().getString(R.string.please_check_your_network));
            txtTryAgain.setVisibility(View.VISIBLE);
        }
    }


    @Override
    public void onBackPressed() {
        //stopPlaying();
        onPause();
        finish();
    }

    /*
     * for note List api
     * */
    private void audiolistAPI(int doctor_id) {
        if (AppUtils.isConnectedToInternet(getActivity())) {
            mainProgress2.setVisibility(View.VISIBLE);
            recordingArrayList.clear();
            txtNoDataa.setVisibility(View.GONE);
            txtTryAgaina.setVisibility(View.GONE);
            lstPatientNotea.setVisibility(View.VISIBLE);
            JSONObject params = new JSONObject();
            try {
                if (!hospitalid.equals("null")) {
                    if (hospitalid.length() > 0)
                        params.put("hospital_id", hospitalid);
                } else {
                    if (MySharedPreferences.getMySharedPreferences().getAccositedType().equalsIgnoreCase("Hospital")) {
                        params.put("hospital_id", "" + MySharedPreferences.getMySharedPreferences().getHospitalId());
                    }
                }
                params.put("patient_user_id", String.valueOf(patient_id));
                params.put("dr_user_id", String.valueOf(doctor_id));
                params.put("access_token", MySharedPreferences.getMySharedPreferences().getAccessToken());
                params.put("user_device_id", MySharedPreferences.getMySharedPreferences().getDeviceId());

            } catch (JSONException e) {
                e.printStackTrace();
            }
            Log.e("Audio List --->", params.toString());

            JsonParser jsonParser = new JsonParser();
            JsonObject object = (JsonObject) jsonParser.parse(params.toString());

            Call<AudioNoteResponse> call;
            call = RetrofitRestClient_Encryption.getInstance().audioList(object);
            if (call == null) return;

            call.enqueue(new Callback<AudioNoteResponse>() {
                @Override
                public void onResponse(@NonNull Call<AudioNoteResponse> call, @NonNull Response<AudioNoteResponse> response) {
                    mainProgress2.setVisibility(View.GONE);
                    AudioNoteResponse listResponse;
                    if (response.isSuccessful()) {
                        listResponse = response.body();
                        if (Objects.requireNonNull(listResponse).getCode() == 200) {
                            recordingArrayList.addAll(listResponse.getData());
                            lstPatientNotea.setLayoutManager(new LinearLayoutManager(PatientNoteActivity.this));
                            audionoteadapter = new AudioNoteAdapter(PatientNoteActivity.this, recordingArrayList);
                            lstPatientNotea.setAdapter(audionoteadapter);
                        } else if (Objects.requireNonNull(listResponse).getCode() == 999) {
                            Toast.makeText(getActivity(), getResources().getString(R.string.unauthorize_attempt), Toast.LENGTH_LONG).show();
                            logout();
                        } else {
                            lstPatientNotea.setVisibility(View.GONE);
                            txtNoDataa.setText(listResponse.getMessage());
                            txtNoDataa.setVisibility(View.VISIBLE);
                        }

                    } else {
                        showSnackBar(getActivity(), response.message());
                    }
                }

                @Override
                public void onFailure(@NonNull Call<AudioNoteResponse> call, @NonNull Throwable t) {
                    mainProgress.setVisibility(View.GONE);
                    getMethodFailure(t);
                }
            });

        } else {
            mainProgress.setVisibility(View.GONE);
            lstPatientNotea.setVisibility(View.GONE);
            txtNoDataa.setVisibility(View.VISIBLE);
            txtNoDataa.setText(getResources().getString(R.string.please_check_your_network));
            txtTryAgaina.setVisibility(View.VISIBLE);
        }


    }

    //click
    @RequiresApi(api = Build.VERSION_CODES.M)
    @OnClick({R.id.ivBackArrow, R.id.ivRight, R.id.txt_allhospital, R.id.txt_registerhospital})
    public void onViewClicked(View view) {
        switch (view.getId()) {
            case R.id.ivBackArrow:
                //stopPlaying();
                finish();
                AppUtils.finishFromLeftToRight(PatientNoteActivity.this);
                break;
            case R.id.ivRight:
                dialog.show();
                break;
            case R.id.txt_registerhospital:
                lltextnote.setVisibility(View.GONE);
                llaudionote.setVisibility(View.VISIBLE);

                txt_allhospital.setBackground(ContextCompat.getDrawable(getActivity(), R.drawable.btn_left_side_rounded_corner_transparent));
                txt_registerhospital.setBackground(ContextCompat.getDrawable(getActivity(), R.drawable.btn_right_side_rounded_corner_blue));
                txt_registerhospital.setTextColor(getColor(R.color.white));
                txt_allhospital.setTextColor(getColor(R.color.black));

                lstPatientNote.setVisibility(View.GONE);
                lstPatientNotea.setVisibility(View.VISIBLE);

                if (getIntent.equals("SELECT_PATIENT")) {
                    audiolistAPI(MySharedPreferences.getMySharedPreferences().getDoctorID());
                } else if (getIntent.equals("SELECT_DOCTOR")) {
                    audiolistAPI(doctor_id);
                }

                swipeRefreshLayouta.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
                    @Override
                    public void onRefresh() {
                        recordingArrayList.clear();
                        txtNoDataa.setVisibility(View.GONE);
                        txtTryAgaina.setVisibility(View.GONE);
                        swipeRefreshLayouta.setRefreshing(false);
                        if (getIntent.equals("SELECT_PATIENT")) {
                            audiolistAPI(MySharedPreferences.getMySharedPreferences().getDoctorID());
                        } else if (getIntent.equals("SELECT_DOCTOR")) {
                            audiolistAPI(doctor_id);
                        }
                    }
                });
                break;
            case R.id.txt_allhospital:
                txt_registerhospital.setBackground(ContextCompat.getDrawable(getActivity(), R.drawable.btn_right_side_rounded_corner_transparent));
                txt_allhospital.setBackground(ContextCompat.getDrawable(getActivity(), R.drawable.btn_left_side_rounded_corner_blue));
                txt_allhospital.setTextColor(getColor(R.color.white));
                txt_registerhospital.setTextColor(getColor(R.color.black));
                lltextnote.setVisibility(View.VISIBLE);
                llaudionote.setVisibility(View.GONE);
                lstPatientNote.setVisibility(View.VISIBLE);
                lstPatientNotea.setVisibility(View.GONE);
                if (getIntent.equals("SELECT_PATIENT")) {
                    noteslistAPI(MySharedPreferences.getMySharedPreferences().getDoctorID());
                } else if (getIntent.equals("SELECT_DOCTOR")) {
                    noteslistAPI(doctor_id);
                }

                swipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
                    @Override
                    public void onRefresh() {
                        list.clear();
                        txtNoData.setVisibility(View.GONE);
                        txtTryAgain.setVisibility(View.GONE);
                        swipeRefreshLayout.setRefreshing(false);
                        if (getIntent.equals("SELECT_PATIENT")) {
                            noteslistAPI(MySharedPreferences.getMySharedPreferences().getDoctorID());
                        } else if (getIntent.equals("SELECT_DOCTOR")) {
                            noteslistAPI(doctor_id);
                        }
                    }
                });
                break;
        }
    }

    @Override
    public void onClick_Radio(int pos) {
        strEditNote = list.get(pos).getComment();
        noteId = list.get(pos).getId();
        showEditDialog();
    }

    //show progress dialog
    private void showEditDialog() {
        editNoteDialog.show();
        editNoteDialog.edtNote.setText(strEditNote);
        editNoteDialog.btnSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!TextUtils.isEmpty(editNoteDialog.edtNote.getText())) {
                    editNotesAPI();
                    editNoteDialog.dismiss();
                } else {
                    Toast.makeText(getActivity(), getString(R.string.addnote), Toast.LENGTH_LONG).show();
                }
            }
        });
        editNoteDialog.btnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                editNoteDialog.dismiss();
            }
        });
    }

    /*
     * for edit Notes api
     * */
    private void editNotesAPI() {
        if (AppUtils.isConnectedToInternet(getActivity())) {
            showProgressDialog(PatientNoteActivity.this);
            JSONObject params = new JSONObject();
            try {
                params.put("dr_user_id", String.valueOf(MySharedPreferences.getMySharedPreferences().getDoctorID()));
                params.put("access_token", MySharedPreferences.getMySharedPreferences().getAccessToken());
                params.put("user_device_id", MySharedPreferences.getMySharedPreferences().getDeviceId());
                params.put("comment", AppUtils.getText(editNoteDialog.edtNote));
                params.put("id", String.valueOf(noteId));

            } catch (JSONException e) {
                e.printStackTrace();
            }
            Log.e("Edit Note --->", params.toString());

            JsonParser jsonParser = new JsonParser();
            JsonObject object = (JsonObject) jsonParser.parse(params.toString());

            Call<GeneralResponse> call;
            call = RetrofitRestClient_Encryption.getInstance().editNote(object);
            if (call == null) return;

            call.enqueue(new Callback<GeneralResponse>() {
                @Override
                public void onResponse(@NonNull Call<GeneralResponse> call, @NonNull Response<GeneralResponse> response) {
                    hideProgressDialog();
                    GeneralResponse generalResponse;
                    if (response.isSuccessful()) {
                        generalResponse = response.body();
                        if (Objects.requireNonNull(generalResponse).getCode() == 200) {
                            Toast.makeText(PatientNoteActivity.this, generalResponse.getMessage(), Toast.LENGTH_SHORT).show();
                            list.clear();
                            if (getIntent.equals("SELECT_PATIENT")) {
                                noteslistAPI(MySharedPreferences.getMySharedPreferences().getDoctorID());
                            } else if (getIntent.equals("SELECT_DOCTOR")) {
                                noteslistAPI(doctor_id);
                            }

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
    @OnClick(R.id.txtTryAgain)
    public void onViewClicked() {
        list.clear();
        if (getIntent.equals("SELECT_PATIENT")) {
            noteslistAPI(MySharedPreferences.getMySharedPreferences().getDoctorID());
        } else if (getIntent.equals("SELECT_DOCTOR")) {
            noteslistAPI(doctor_id);
        }
    }
}
