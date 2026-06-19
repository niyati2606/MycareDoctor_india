package com.mycaredoctor_india.video_calling.activity;

import android.Manifest;
import android.accounts.AuthenticatorException;
import android.accounts.NetworkErrorException;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.res.AssetFileDescriptor;
import android.graphics.drawable.Drawable;
import android.hardware.display.DisplayManager;
import android.hardware.display.VirtualDisplay;
import android.media.AudioAttributes;
import android.media.AudioFocusRequest;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.media.MediaRecorder;
import android.media.projection.MediaProjection;
import android.media.projection.MediaProjectionManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.SystemClock;
import android.preference.PreferenceManager;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;

import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.util.Log;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.webkit.WebView;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.ToggleButton;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.target.Target;
import com.github.chrisbanes.photoview.PhotoView;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.koushikdutta.ion.Ion;
import com.mycaredoctor_india.activity.FullImageActivity;
import com.mycaredoctor_india.activity.LabActivity;
import com.mycaredoctor_india.activity.PharmacyActivity;
import com.mycaredoctor_india.adaptor.MedicalDocumentAdapter;
import com.mycaredoctor_india.adaptor.MyDocumentDateAdapter;
import com.mycaredoctor_india.adaptor.PatientFolderAdapter;
import com.mycaredoctor_india.adaptor.PatientNoteAdapter;
import com.mycaredoctor_india.adaptor.SelectDoctorAdapter;
import com.mycaredoctor_india.dialog.CreateNoteDialog;
import com.mycaredoctor_india.dialog.DoctorProfileDialog;
import com.mycaredoctor_india.dialog.TockenDialog;
import com.mycaredoctor_india.model.DocumentCountResponse;
import com.mycaredoctor_india.model.DocumentDataListResponse.DocumentListModel;
import com.mycaredoctor_india.model.MedicalDocumentListResponse.DocumentListResponse;
import com.mycaredoctor_india.model.NoteListResponse.NoteList;
import com.mycaredoctor_india.model.NoteListResponse.NoteListResponse;
import com.mycaredoctor_india.model.PatientFolderListResponse.PatientFolderListResponse;
import com.mycaredoctor_india.model.SelectDoctorResponse.SelectDoctorList;
import com.mycaredoctor_india.model.SelectDoctorResponse.SelectDoctorModel;
import com.mycaredoctor_india.model.VideoAddResponse;
import com.mycaredoctor_india.model.Videocalling_response;
import com.mycaredoctor_india.R;
import com.mycaredoctor_india.activity.BaseActivity;
import com.mycaredoctor_india.activity.DashBoardActivity;
import com.mycaredoctor_india.onclick_listener.OnRadioBtnSelect;
import com.mycaredoctor_india.onclick_listener.OnVideoCall;
import com.mycaredoctor_india.pagination.EndlessRecyclerOnScrollListener;
import com.mycaredoctor_india.retrofit.RetrofitRestClient_Encryption;
import com.mycaredoctor_india.util.AppUtils;
import com.mycaredoctor_india.util.MySharedPreferences;
import com.mycaredoctor_india.video_calling.dialog.Dialog;
import com.twilio.video.AudioCodec;
import com.twilio.video.CameraCapturer;
import com.twilio.video.CameraCapturer.CameraSource;
import com.twilio.video.ConnectOptions;
import com.twilio.video.EncodingParameters;
import com.twilio.video.LocalAudioTrack;
import com.twilio.video.LocalParticipant;
import com.twilio.video.LocalVideoTrack;
import com.twilio.video.OpusCodec;
import com.twilio.video.Participant;
import com.twilio.video.RemoteAudioTrack;
import com.twilio.video.RemoteAudioTrackPublication;
import com.twilio.video.RemoteDataTrack;
import com.twilio.video.RemoteDataTrackPublication;
import com.twilio.video.RemoteParticipant;
import com.twilio.video.RemoteVideoTrack;
import com.twilio.video.RemoteVideoTrackPublication;
import com.twilio.video.Room;
import com.twilio.video.TwilioException;
import com.twilio.video.Video;
import com.twilio.video.VideoCodec;
import com.twilio.video.VideoTextureView;
import com.twilio.video.VideoTrack;
import com.twilio.video.Vp8Codec;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.IOException;
import java.net.SocketTimeoutException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Stack;
import java.util.UUID;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import static android.view.View.GONE;

public class MultiPartyActivity extends BaseActivity implements OnVideoCall, OnRadioBtnSelect {
    private static final int MAX_PARTICIPANTS = 4;
    String ts;
    private static final int CAMERA_MIC_PERMISSION_REQUEST_CODE = 5;
    private static final String TAG = "MultiPartyActivity";

    /*
     * Audio and video tracks can be created with names. This feature is useful for categorizing
     * tracks of participants. For example, if one participant publishes a video track with
     * ScreenCapturer and CameraCapturer with the names "screen" and "camera" respectively then
     * other participants can use RemoteVideoTrack#getName to determine which video track is
     * produced from the other participant's screen or camera.
     */
    private static final String LOCAL_AUDIO_TRACK_NAME = "mic";
    private static final String LOCAL_VIDEO_TRACK_NAME = "camera";

    /*
     * You must provide a Twilio Access Token to connect to the Video service
     */
    private static final String TWILIO_ACCESS_TOKEN = "YOUR_TWILIO_ACCESS_TOKEN_HERE";
    //private static final String TWILIO_ACCESS_TOKEN = "YOUR_TWILIO_ACCESS_TOKEN_HERE";
    private static final String ACCESS_TOKEN_SERVER = "http://localhost:3000";
    /*
     * Access token used to connect. This field will be set either from the console generated token
     * or the request to the token server.
     */
    private String accessToken;

    /*
     * A room represents communication between a local participant and one or more participants.
     */
    private Room room;
    private LocalParticipant localParticipant;

    /*
     * AudioCodec and VideoCodec represent the preferred codec for encoding and decoding audio and
     * video.
     */
    private AudioCodec audioCodec;
    private VideoCodec videoCodec;

    /*
     * Encoding parameters represent the sender side bandwidth constraints.
     */
    private EncodingParameters encodingParameters;
    /*
     * Android shared preferences used for settings
     */
    private SharedPreferences preferences;

    /*
     * Android application UI elements
     */
    private TextView videoStatusTextView;
    private CameraCapturer cameraCapturerCompat;
    private LocalAudioTrack localAudioTrack;
    private LocalVideoTrack localVideoTrack;
    private FloatingActionButton connectActionFab, bt_bell;
    //  private FloatingActionButton switchCameraActionFab;
    private FloatingActionButton localVideoActionFab;
    private FloatingActionButton muteActionFab, bt_history;
    private ProgressBar reconnectingProgressBar;
    private AlertDialog connectDialog;
    private AudioManager audioManager;
    private String remoteParticipantIdentity;
    LinearLayout layout_video;
    private int previousAudioMode;
    private boolean previousMicrophoneMute;
    private boolean disconnectedFromOnDestroy;
    private boolean isSpeakerPhoneEnabled = true;

    private Stack<VideoTextureView> availableVideoTextureViews = new Stack<>();
    private Map<Participant, VideoTextureView> videoViewMap = new HashMap<>();
    private VideoTextureView localVideoTextureView;
    VideoTextureView remoteParticipantVideoTextureView1;
    int doctorid;
    String roomname, conferene_user_id = "", amount = "", appointment_id = "", conference_call = "";
    String patient_id, payment_id;
    String type;
    MediaPlayer mediaPlayer = null;
    String dateToStr;
    String flag,PATIENTNAME="";
    RelativeLayout layout_history;
    public static int backflag = 0;

    //video record
    private static final int PERMISSION_CODE = 1;
    private int mScreenDensity;
    private MediaProjectionManager mProjectionManager;
    private static final int DISPLAY_WIDTH = 480;
    private static final int DISPLAY_HEIGHT = 640;
    private MediaProjection mMediaProjection;
    private VirtualDisplay mVirtualDisplay;
    private ToggleButton mToggleButton;
    private MediaRecorder mMediaRecorder;
    String callstatus = "";
    private Handler customHandler = new Handler();

    long timeInMilliseconds = 0L;
    long timeSwapBuff = 0L;
    long updatedTime = 0L;
    String time;
    private long startTime = 0L;
    @BindView(R.id.li_videomain_layout)
    LinearLayout li_videomain_layout;
    @BindView(R.id.li_video_container_top)
    LinearLayout li_video_container_top;
    @BindView(R.id.li_video_container_bottom)
    LinearLayout li_video_container_bottom;
    //drag and drop
    float dX;
    float dY;
    int lastAction;
    //medical history initializer view
    @BindView(R.id.txt_header_title)
    AppCompatTextView txtHeaderTitle;
    @BindView(R.id.ivBackArrow)
    AppCompatImageView ivBackArrow;

    @BindView(R.id.lstFolder)
    RecyclerView lstFolder;
    @BindView(R.id.txt_history_record)
    AppCompatTextView txtHistoryRecord;
    @BindView(R.id.txt_doctor_notes_record)
    AppCompatTextView txtDoctorNotesRecord;
    @BindView(R.id.layout_document)
    LinearLayout layout_document;
    @BindView(R.id.ivRight)
    AppCompatImageView ivRight;
    @BindView(R.id.iv_Right)
    AppCompatImageView iv_Right;
    CreateNoteDialog noteDialog;
    TockenDialog dialog;
    String strPatient_name = "", medicalflag = "";
    PatientFolderAdapter adapter;
    ArrayList<PatientFolderListResponse.Datum> list = new ArrayList<>();
    //document list view
    @BindView(R.id.lstDocument)
    RecyclerView lstDocument;
    public MyDocumentDateAdapter documentDateAdapter;
    int document_id;
    @BindView(R.id.txt_no_data)
    AppCompatTextView txtNoData;
    @BindView(R.id.txtTryAgain)
    AppCompatTextView txtTryAgain;
    List<DocumentListModel.Datum> data = new ArrayList<>();
    String patient_name = "", intent_flag = "";
    public SelectDoctorAdapter selectDoctorAdapter;
    public ArrayList<SelectDoctorList> selectDoctorList = new ArrayList<>();
    private int TOTAL_PAGES;
    private static final int PAGE_START = 1;
    private int currentPage = PAGE_START;
    LinearLayoutManager linearLayoutManager;
    private EndlessRecyclerOnScrollListener endlessRecyclerOnScrollListener;
    //medical document
    public MedicalDocumentAdapter medicalDocumentAdapter;
    public ArrayList<DocumentListResponse.Datum> documentlist = new ArrayList<>();
    //note
    public PatientNoteAdapter patientNoteAdapter;
    public ArrayList<NoteList> noteLists = new ArrayList<>();
    //fullimage
    @BindView(R.id.rl_fullimag)
    RelativeLayout rl_fullimag;
    @BindView(R.id.txtheader_title)
    AppCompatTextView txtheader_title;


    @BindView(R.id.imgFull)
    PhotoView imgFull;
    @BindView(R.id.progress)
    ProgressBar progress;
    private String url = "";
    //webview
    @BindView(R.id.li_webvie)
    LinearLayout li_webvie;
    @BindView(R.id.webview)
    WebView webview;
    String starttime, endtime;
    DoctorProfileDialog doctorProfileDialog;
    boolean isparticipant = false;
    Calendar calander;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_video);
        ButterKnife.bind(this);
        doctorProfileDialog = new DoctorProfileDialog(getActivity());
        bt_bell = findViewById(R.id.bt_bell);
       // ivRight.setVisibility(GONE);
        videoStatusTextView = findViewById(R.id.videoStatusText);
        videoStatusTextView.setVisibility(GONE);
        reconnectingProgressBar = findViewById(R.id.reconnecting_progress_bar);
        connectActionFab = findViewById(R.id.connect_action_fab);
        localVideoActionFab = findViewById(R.id.local_video_action_fab);
        muteActionFab = findViewById(R.id.mute_action_fab);
        layout_video = findViewById(R.id.layout_video);
        dialog = new TockenDialog(this);
        bt_history = findViewById(R.id.history_fb);
        layout_history = findViewById(R.id.layout_history);
        roomname = getIntent().getStringExtra("ROOMNAME");
        patient_id = getIntent().getStringExtra("PATIENT_ID");
        payment_id = getIntent().getStringExtra("PAYMENT_ID");
        type = getIntent().getStringExtra("TYPE");
        flag = getIntent().getStringExtra("INTENT");
        PATIENTNAME = getIntent().getStringExtra("PATIENTNAME");


        conferene_user_id = getIntent().getStringExtra("CONFERENCE_USER_ID");
        amount = getIntent().getStringExtra("AMOUNT");
        appointment_id = getIntent().getStringExtra("APPOINTMENT_ID");
        conference_call = getIntent().getStringExtra("CONFERENCE_CALL");
        calander = Calendar.getInstance();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        starttime = sdf.format(calander.getTime());
        initializeVideoTextureViews();
        //screen will on
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        /*
         * Get shared preferences to read settings
         */
        preferences = PreferenceManager.getDefaultSharedPreferences(this);

        /*
         * Enable changing the volume using the up/down keys during a conversation
         */
        setVolumeControlStream(AudioManager.STREAM_VOICE_CALL);

        /*
         * Needed for setting/abandoning audio focus during call
         */
        audioManager = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
        audioManager.setSpeakerphoneOn(isSpeakerPhoneEnabled);

        /*Current date and time store in variable */
        dateToStr = sdf.format(calander.getTime());


        /*
         * Check camera and microphone permissions. Needed in Android M.
         */
        if (!checkPermissionForCameraAndMicrophone()) {
            requestPermissionForCameraAndMicrophone();
        } else {
            createAudioAndVideoTracks();
        }

        //    settimestamp();
        if (flag.equalsIgnoreCase("ScheduleListActivity")) {
            connectToRoom(roomname, "send");
            callstatus = "Outgoing";
        } else {
            if (roomname != null) {
                connectToRoom(roomname, "receive");
            }
            callstatus = "Incoming";
        }

//set timer
        startTime = SystemClock.uptimeMillis();
        customHandler.postDelayed(updateTimerThread, 0);

        /*
         * Set the initial state of the UI
         */
        intializeUI();
    }

    private Runnable updateTimerThread = new Runnable() {

        public void run() {

            timeInMilliseconds = SystemClock.uptimeMillis() - startTime;

            updatedTime = timeSwapBuff + timeInMilliseconds;

            int secs = (int) (updatedTime / 1000);
            int mins = secs / 60;
            secs = secs % 60;
            int milliseconds = (int) (updatedTime % 1000);
            time = "" + mins + ":"
                    + String.format("%02d", secs) + ":"
                    + String.format("%03d", milliseconds);
            customHandler.postDelayed(this, 0);
        }

    };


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


    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        if (requestCode == CAMERA_MIC_PERMISSION_REQUEST_CODE) {
            boolean cameraAndMicPermissionGranted = true;

            for (int grantResult : grantResults) {
                cameraAndMicPermissionGranted &= grantResult == PackageManager.PERMISSION_GRANTED;
            }

            if (cameraAndMicPermissionGranted) {
                createAudioAndVideoTracks();
                //     setAccessToken();
            } else {
                Toast.makeText(this,
                        R.string.permissions_needed,
                        Toast.LENGTH_LONG).show();
            }
        }
    }

    public AudioCodec getAudioCodec() {
        return new OpusCodec();
    }

    public VideoCodec getVideoCodec() {
        return new Vp8Codec();
    }

    @Override
    public void onResume() {
        super.onResume();
        try {
            audioCodec = getAudioCodec();
            videoCodec = getVideoCodec();

            /*
             * If the local video track was released when the app was put in the background, recreate.
             */
            if (localVideoTrack == null && checkPermissionForCameraAndMicrophone()) {
                localVideoTrack = LocalVideoTrack.create(this,
                        true,
                        cameraCapturerCompat,
                        LOCAL_VIDEO_TRACK_NAME);
                localVideoTrack.addRenderer(localVideoTextureView);

                /*
                 * If connected to a room then share the local video track.
                 */
                if (localParticipant != null) {
                    localParticipant.publishTrack(localVideoTrack);

                }
            }

            /*
             * Route audio through cached value.
             */
            audioManager.setSpeakerphoneOn(isSpeakerPhoneEnabled);

            /*
             * Update reconnecting UI
             */
            if (room != null) {

                reconnectingProgressBar.setVisibility((room.getState() != Room.State.RECONNECTING) ?
                        GONE :
                        View.VISIBLE);
                videoStatusTextView.setText("Connected to " + room.getName());
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    protected void onPause() {
        /*
         * Release the local video track before going in the background. This ensures that the
         * camera can be used by other applications while this app is in the background.
         */
         if (localVideoTrack != null) {
         /*
         * If this local video track is being shared in a room, unpublish from room before
         * releasing the video track. Participants will be notified that the track has been
         * unpublished.
         */
            if (localParticipant != null) {
                localParticipant.unpublishTrack(localVideoTrack);
            }

            localVideoTrack.release();
            localVideoTrack = null;
        }
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        /*
         * Always disconnect from the room before leaving the Activity to
         * ensure any memory allocated to the room resource is freed.
         */
        if (room != null && room.getState() != Room.State.DISCONNECTED) {
            room.disconnect();
            disconnectedFromOnDestroy = true;
        }
        if (mediaPlayer != null)
            mediaPlayer.release();
        /*
         * Release the local audio and video tracks ensuring any memory allocated to audio
         * or video is freed.
         */
        if (localAudioTrack != null) {
            localAudioTrack.release();
            localAudioTrack = null;
        }
        if (localVideoTrack != null) {
            localVideoTrack.release();
            localVideoTrack = null;
        }
//stop video recording
   /*     if (mMediaProjection != null) {
            mMediaProjection.stop();
            mMediaProjection = null;
        }*/
        super.onDestroy();
    }

    private boolean checkPermissionForCameraAndMicrophone() {
        int resultCamera = ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA);
        int resultMic = ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO);
        return resultCamera == PackageManager.PERMISSION_GRANTED &&
                resultMic == PackageManager.PERMISSION_GRANTED;
    }

    private void requestPermissionForCameraAndMicrophone() {
        if (ActivityCompat.shouldShowRequestPermissionRationale(this, Manifest.permission.CAMERA) ||
                ActivityCompat.shouldShowRequestPermissionRationale(this,
                        Manifest.permission.RECORD_AUDIO)) {
            Toast.makeText(this,
                    R.string.permissions_needed,
                    Toast.LENGTH_LONG).show();

        } else {
            ActivityCompat.requestPermissions(
                    this,
                    new String[]{Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO},
                    CAMERA_MIC_PERMISSION_REQUEST_CODE);
        }
    }

    private void createAudioAndVideoTracks() {
        // Share your microphone
        try {
            localAudioTrack = LocalAudioTrack.create(this, true, LOCAL_AUDIO_TRACK_NAME);

            // Share your camera
            cameraCapturerCompat = new CameraCapturer(this, getAvailableCameraSource());
            localVideoTrack = LocalVideoTrack.create(this,
                    true,
                    cameraCapturerCompat,
                    LOCAL_VIDEO_TRACK_NAME);
            localVideoTrack.addRenderer(localVideoTextureView);
        } catch (Exception e) {
        }

    }

    private CameraSource getAvailableCameraSource() {
        return (CameraCapturer.isSourceAvailable(CameraSource.FRONT_CAMERA)) ?
                (CameraSource.FRONT_CAMERA) :
                (CameraSource.BACK_CAMERA);
    }

    private void setAccessToken(String data) {
        if (true) {
            /*
             * OPTION 1 - Generate an access token from the getting started portal
             * https://www.twilio.com/console/video/dev-tools/testing-tools and add
             * the variable TWILIO_ACCESS_TOKEN setting it equal to the access token
             * string in your local.properties file.
             */
            this.accessToken = data;
        } else {
            /*
             * OPTION 2 - Retrieve an access token from your own web app.
             * Add the variable ACCESS_TOKEN_SERVER assigning it to the url of your
             * token server and the variable USE_TOKEN_SERVER=true to your
             * local.properties file.
             */
            retrieveAccessTokenfromServer(data);
        }
    }

    private void connectToRoom(String roomName, String status) {
        if (roomName != null) {
            sendNotification(roomName, status);
        }


    }

    private void sendNotification(String roomName, String status) {
        if (AppUtils.isConnectedToInternet(getActivity())) {
            JSONObject params=new JSONObject();
            try {
                params.put("user_id", "" + MySharedPreferences.getMySharedPreferences().getDoctorID());
                params.put("room_name", roomName);
                params.put("role", "Doctor");
                  params.put("participate_id", patient_id);
                params.put("access_token", "" + MySharedPreferences.getMySharedPreferences().getAccessToken());
                params.put("user_device_id", "" + "" + MySharedPreferences.getMySharedPreferences().getDeviceId());

            } catch (JSONException e) {
                e.printStackTrace();
            }
            JsonParser jsonParser = new JsonParser();
            JsonObject object = (JsonObject) jsonParser.parse(params.toString());

            Call<Videocalling_response> call;
            call = RetrofitRestClient_Encryption.getInstance().getVideocallNotification(object);

            if (call == null) return;

            call.enqueue(new Callback<Videocalling_response>() {
                @Override
                public void onResponse(@NonNull Call<Videocalling_response> call, @NonNull Response<Videocalling_response> response) {
                    Videocalling_response videocalling_response;
                    if (response.isSuccessful()) {
                        videocalling_response = response.body();
                        if (Objects.requireNonNull(videocalling_response).getCode() == 200) {
                            Toast.makeText(MultiPartyActivity.this, videocalling_response.getMessage(), Toast.LENGTH_SHORT).show();
                            setAccessToken(videocalling_response.getData());
                            configureAudio(true);
                            ConnectOptions.Builder connectOptionsBuilder = new ConnectOptions.Builder(accessToken)
                                    .roomName(roomName);

                            /*
                             * Add local audio track to connect options to share with participants.
                             */
                            if (localAudioTrack != null) {
                                connectOptionsBuilder
                                        .audioTracks(Collections.singletonList(localAudioTrack));
                            }

                            /*
                             * Add local video track to connect options to share with participants.
                             */
                            if (localVideoTrack != null) {
                                connectOptionsBuilder.videoTracks(Collections.singletonList(localVideoTrack));
                            }

                            /*
                             * Set the preferred audio and video codec for media.
                             */
                            connectOptionsBuilder.preferAudioCodecs(Collections.singletonList(audioCodec));
                            connectOptionsBuilder.preferVideoCodecs(Collections.singletonList(videoCodec));

                            /*
                             * Set the sender side encoding parameters.
                             */
                            //        connectOptionsBuilder.encodingParameters(encodingParameters);
                            room = Video.connect(MultiPartyActivity.this, connectOptionsBuilder.build(), roomListener());
                            setDisconnectAction();
                            if (status.equalsIgnoreCase("send"))
                                SendCallingNotification(roomName);

                        } else {
                            showSnackBar(getActivity(), videocalling_response.getMessage());
                        }

                    } else {
                        showSnackBar(getActivity(), response.message());
                    }
                }

                @Override
                public void onFailure(@NonNull Call<Videocalling_response> call, @NonNull Throwable t) {
                    getMethodFailure(t);
                }
            });

        } else {
            showSnackBar(getActivity(), getString(R.string.please_check_your_network));
        }
    }

    private void SendCallingNotification(String roomName) {
        if (AppUtils.isConnectedToInternet(getActivity())) {
            JSONObject params=new JSONObject();
            try {
                params.put("user_id", "" + MySharedPreferences.getMySharedPreferences().getDoctorID());
                params.put("room_name", roomName);
                params.put("role", "Doctor");
                params.put("participate_id", patient_id);
                params.put("access_token", "" + MySharedPreferences.getMySharedPreferences().getAccessToken());
                params.put("user_device_id", "" + "" + MySharedPreferences.getMySharedPreferences().getDeviceId());
                params.put("appointment_id", appointment_id);

            } catch (JSONException e) {
                e.printStackTrace();
            }
            JsonParser jsonParser = new JsonParser();
            JsonObject object = (JsonObject) jsonParser.parse(params.toString());

            Call<Videocalling_response> call;
            call = RetrofitRestClient_Encryption.getInstance().get_SendCallingNotification(object);

            if (call == null) return;

            call.enqueue(new Callback<Videocalling_response>() {
                @Override
                public void onResponse(@NonNull Call<Videocalling_response> call, @NonNull Response<Videocalling_response> response) {
                    Videocalling_response videocalling_response;
                    if (response.isSuccessful()) {
                        videocalling_response = response.body();
                        if (Objects.requireNonNull(videocalling_response).getCode() == 200) {
                            //     playSound(MultiPartyActivity.this, "ringtone.wav");
                            Toast.makeText(MultiPartyActivity.this, videocalling_response.getMessage(), Toast.LENGTH_SHORT).show();

                        } else {
                            showSnackBar(getActivity(), videocalling_response.getMessage());
                        }

                    } else {
                        showSnackBar(getActivity(), response.message());
                    }
                }

                @Override
                public void onFailure(@NonNull Call<Videocalling_response> call, @NonNull Throwable t) {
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

    /*
     * The initial state when there is no active room.
     */
    private void intializeUI() {
        connectActionFab.setImageDrawable(ContextCompat.getDrawable(this,
                R.drawable.ic_video_call_white_24dp));
        connectActionFab.show();
        connectActionFab.setOnClickListener(connectActionClickListener());
        localVideoActionFab.show();
        localVideoActionFab.setOnClickListener(localVideoClickListener());
        muteActionFab.show();
        muteActionFab.setOnClickListener(muteClickListener());
        txtheader_title.setText(PATIENTNAME+"'s Documents");
        bt_bell.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                SendCallingNotification(roomname);
            }
        });
        bt_history.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                //manage back stack
                backflag = 1;
                layout_history.setVisibility(View.VISIBLE);
                layout_video.setVisibility(GONE);
                li_video_container_top.setVisibility(View.INVISIBLE);
                li_videomain_layout.getLayoutParams().width = ViewGroup.LayoutParams.MATCH_PARENT;
                li_videomain_layout.requestLayout();
                videoStatusTextView.setVisibility(GONE);
                LinearLayout.LayoutParams param = new LinearLayout.LayoutParams(
                        300,
                        300, 0);
                li_video_container_bottom.setLayoutParams(param);
                li_video_container_bottom.setGravity(Gravity.BOTTOM);
              /*  li_video_container_bottom.setOnTouchListener(new View.OnTouchListener() {
                    @Override
                    public boolean onTouch(View view, MotionEvent event) {
                        switch (event.getActionMasked()) {
                            case MotionEvent.ACTION_DOWN:
                                dX = view.getX() - event.getRawX();
                                dY = view.getY() - event.getRawY();
                                lastAction = MotionEvent.ACTION_DOWN;
                                break;

                            case MotionEvent.ACTION_MOVE:
                                view.setY(event.getRawY() + dY);
                                view.setX(event.getRawX() + dX);
                                lastAction = MotionEvent.ACTION_MOVE;
                                break;

                            case MotionEvent.ACTION_UP:
                                if (lastAction == MotionEvent.ACTION_DOWN)
                                    Toast.makeText(MultiPartyActivity.this, "Clicked!", Toast.LENGTH_SHORT).show();
                                break;

                            default:
                                return false;
                        }

                        return true;
                    }
                });
              */  //     patientremoteview.setVisibility(View.VISIBLE);
                documentCountApi();
                patientDocumentlistAPI();
            }
        });
    }

    /*
     * for patient Document List api
     * */
    private void patientDocumentlistAPI() {
        if (AppUtils.isConnectedToInternet(getActivity())) {
            JSONObject params=new JSONObject();
            try {
                params.put("user_id", String.valueOf(MySharedPreferences.getMySharedPreferences().getDoctorID()));
                params.put("user_device_id", MySharedPreferences.getMySharedPreferences().getDeviceId());
                params.put("patient_user_id", String.valueOf(patient_id));
                params.put("access_token", MySharedPreferences.getMySharedPreferences().getAccessToken());
            } catch (JSONException e) {
                e.printStackTrace();
            }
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
                            list.clear();
                            list.addAll(listResponse.getData());
                            lstFolder.setLayoutManager(new LinearLayoutManager(MultiPartyActivity.this));
                            adapter = new PatientFolderAdapter(MultiPartyActivity.this, list);
                            lstFolder.setAdapter(adapter);

                            adapter.setOnItemClickLister(new PatientFolderAdapter.OnItemClickLister() {
                                @Override
                                public void itemClicked(View view, int position) {
                                    layout_document.setVisibility(View.VISIBLE);
                                    layout_history.setVisibility(View.GONE);
                                    layout_video.setVisibility(GONE);
                                    documentlistAPI(position);
                                    txtHeaderTitle.setText(getString(R.string.attachment));
                                    backflag = 2;
                                }
                            });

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
                public void onFailure(@NonNull Call<PatientFolderListResponse> call, @NonNull Throwable t) {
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
    private void documentlistAPI(int position) {
        if (AppUtils.isConnectedToInternet(getActivity())) {
            showProgressDialog(MultiPartyActivity.this);
            txtNoData.setVisibility(View.GONE);
            txtTryAgain.setVisibility(View.GONE);
            lstDocument.setVisibility(View.VISIBLE);
            JSONObject params=new JSONObject();
            try {
                params.put("user_id", String.valueOf(MySharedPreferences.getMySharedPreferences().getDoctorID()));
                params.put("document_type_id", String.valueOf(list.get(position).getId()));
                params.put("user_device_id", MySharedPreferences.getMySharedPreferences().getDeviceId());
                params.put("patient_user_id", String.valueOf(patient_id));
                params.put("access_token", MySharedPreferences.getMySharedPreferences().getAccessToken());

            } catch (JSONException e) {
                e.printStackTrace();
            }
            JsonParser jsonParser = new JsonParser();
            JsonObject object = (JsonObject) jsonParser.parse(params.toString());

            Call<DocumentListModel> call;
            call = RetrofitRestClient_Encryption.getInstance().document_data_list(object);

            if (call == null) return;

            call.enqueue(new Callback<DocumentListModel>() {
                @Override
                public void onResponse(@NonNull Call<DocumentListModel> call, @NonNull Response<DocumentListModel> response) {
                    hideProgressDialog();
                    DocumentListModel listResponse;
                    if (response.isSuccessful()) {
                        listResponse = response.body();
                        if (Objects.requireNonNull(listResponse).getCode() == 200) {
                            //        backflag=4;
                            data.clear();
                            //    data = listResponse.getData();
                            data.addAll(listResponse.getData());
                            lstDocument.setLayoutManager(new LinearLayoutManager(MultiPartyActivity.this));
                            documentDateAdapter = new MyDocumentDateAdapter(MultiPartyActivity.this, data, webview, li_webvie, layout_document, backflag, txtHeaderTitle, ivBackArrow);
                            lstDocument.setAdapter(documentDateAdapter);
                        } else if (Objects.requireNonNull(listResponse).getCode() == 999) {
                            Toast.makeText(getActivity(), getResources().getString(R.string.unauthorize_attempt), Toast.LENGTH_LONG).show();
                            logout();
                        } else {
                            lstDocument.setVisibility(View.GONE);
                            txtNoData.setText(listResponse.getMessage());
                            txtNoData.setVisibility(View.VISIBLE);
                        }
                    } else {
                        showSnackBar(getActivity(), response.message());
                    }
                }

                @Override
                public void onFailure(@NonNull Call<DocumentListModel> call, @NonNull Throwable t) {
                    hideProgressDialog();
                    getMethodFailure(t);
                }
            });
        } else {
            lstDocument.setVisibility(View.GONE);
            txtNoData.setVisibility(View.VISIBLE);
            txtNoData.setText(getResources().getString(R.string.please_check_your_network));
            txtTryAgain.setVisibility(View.VISIBLE);
        }
    }

    //document count list
    private void documentCountApi() {
        if (AppUtils.isConnectedToInternet(getActivity())) {
            showProgressDialog(getActivity());
            JSONObject params=new JSONObject();
            try {
                params.put("user_id", String.valueOf(patient_id));
                params.put("user_device_id", MySharedPreferences.getMySharedPreferences().getDeviceId());
                params.put("access_token", MySharedPreferences.getMySharedPreferences().getAccessToken());
                params.put("patient_user_id", ""+patient_id);

            } catch (JSONException e) {
                e.printStackTrace();
            }
            Log.e("--->TotalDocument",params.toString());
            JsonParser jsonParser = new JsonParser();
            JsonObject object = (JsonObject) jsonParser.parse(params.toString());

            Call<DocumentCountResponse> call;
            call = RetrofitRestClient_Encryption.getInstance().documentCount_Api(object);

            if (call == null) return;

            call.enqueue(new Callback<DocumentCountResponse>() {
                @Override
                public void onResponse(@NonNull Call<DocumentCountResponse> call, @NonNull Response<DocumentCountResponse> response) {
                    hideProgressDialog();
                    DocumentCountResponse countResponse;
                    if (response.isSuccessful()) {
                        countResponse = response.body();
                        if (Objects.requireNonNull(countResponse).getCode() == 200) {

                            txtHistoryRecord.setText(countResponse.getData().getPrescriptionCount() + " " + getResources().getString(R.string.records));
                            txtDoctorNotesRecord.setText(countResponse.getData().getPhysicianCommentCount() + " " + getResources().getString(R.string.records));
                            //        patientDocumentlistAPI();
                        } else if (Objects.requireNonNull(countResponse).getCode() == 999) {
                            Toast.makeText(getActivity(), getResources().getString(R.string.unauthorize_attempt), Toast.LENGTH_LONG).show();
                            logout();
                        } else {
                        }
                    } else {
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
     * The actions performed during disconnect.
     */
    private void setDisconnectAction() {
        connectActionFab.setImageDrawable(ContextCompat.getDrawable(this,
                R.drawable.call_end));
        connectActionFab.show();
        connectActionFab.setOnClickListener(disconnectClickListener());
    }

    /*
     * Creates an connect UI dialog
     */
    private void showConnectDialog() {
        EditText roomEditText = new EditText(this);
        connectDialog = Dialog.createConnectDialog(roomEditText,
                connectClickListener(roomEditText),
                cancelConnectDialogClickListener(),
                this);
        connectDialog.show();
    }

    private void initializeVideoTextureViews() {
        localVideoTextureView = findViewById(R.id.local_participant_video_texture_view);

        localVideoTextureView.setMirror(true);

        videoViewMap.clear();
        videoViewMap.put(localParticipant, localVideoTextureView);

        availableVideoTextureViews.clear();

        VideoTextureView remoteParticipantVideoTextureView3 = findViewById(R.id.remote_participant_video_texture_view3);
        remoteParticipantVideoTextureView3.setVisibility(GONE);
        availableVideoTextureViews.push(remoteParticipantVideoTextureView3);

        VideoTextureView remoteParticipantVideoTextureView2 = findViewById(R.id.remote_participant_video_texture_view2);
        remoteParticipantVideoTextureView2.setVisibility(GONE);
        availableVideoTextureViews.push(remoteParticipantVideoTextureView2);

      /*  VideoTextureView patientremoteview = findViewById(R.id.patientremotevideo);
        patientremoteview.setVisibility(GONE);
        availableVideoTextureViews.push(patientremoteview);
*/
        remoteParticipantVideoTextureView1 = findViewById(R.id.remote_participant_video_texture_view1);
        remoteParticipantVideoTextureView1.setVisibility(GONE);
        availableVideoTextureViews.push(remoteParticipantVideoTextureView1);

      /*  VideoTextureView patientremoteview = findViewById(R.id.patientremoteview);
        patientremoteview.setVisibility(GONE);
        availableVideoTextureViews.push(patientremoteview);*/

    }

    private VideoTextureView getAvailableVideoTextureView() {
        if (availableVideoTextureViews.size() == 0) {
            throw new RuntimeException(String.format("This example app doesn't support more than %d RemoteParticipants", MAX_PARTICIPANTS));
        }
        // Just remove the first element
        return availableVideoTextureViews.pop();
    }

    /*
     * Called when remote participant joins the room
     */
    private void addRemoteParticipant(RemoteParticipant remoteParticipant) {
        if (mediaPlayer != null)
            mediaPlayer.stop();
        isparticipant = true;
        remoteParticipantIdentity = remoteParticipant.getIdentity();
        videoStatusTextView.setText(String.format("RemoteParticipant %s joined", remoteParticipantIdentity));

        /*
         * Add remote participant renderer
         */
        if (remoteParticipant.getRemoteVideoTracks().size() > 0) {
            RemoteVideoTrackPublication remoteVideoTrackPublication =
                    remoteParticipant.getRemoteVideoTracks().get(0);

            /*
             * Only render video tracks that are subscribed to
             */
            if (remoteVideoTrackPublication.isTrackSubscribed()) {
                addRemoteParticipantVideo(remoteParticipant, remoteVideoTrackPublication.getRemoteVideoTrack());
            }
        }

        /*
         * Start listening for participant events
         */
        remoteParticipant.setListener(remoteParticipantListener());
    }

    /*
     * Set primary view as renderer for participant video track
     */
    private void addRemoteParticipantVideo(RemoteParticipant remoteParticipant, VideoTrack videoTrack) {
        VideoTextureView videoTextureView = getAvailableVideoTextureView();
        videoTextureView.setTag(videoTrack);
        videoTextureView.setVisibility(View.VISIBLE);
        videoTrack.addRenderer(videoTextureView);
        videoViewMap.put(remoteParticipant, videoTextureView);
    }

    /*
     * Called when remote participant leaves the room
     */
    private void removeRemoteParticipant(RemoteParticipant remoteParticipant) {
        if (mediaPlayer != null)
            mediaPlayer.stop();
        videoStatusTextView.setText(String.format("RemoteParticipant %s left", remoteParticipant.getIdentity()));
        if (!remoteParticipant.getIdentity().equals(remoteParticipantIdentity)) {
            return;
        }

        /*
         * Remove remote participant renderer
         */
        if (!remoteParticipant.getRemoteVideoTracks().isEmpty()) {
            RemoteVideoTrackPublication remoteVideoTrackPublication =
                    remoteParticipant.getRemoteVideoTracks().get(0);

            /*
             * Remove video only if subscribed to participant track
             */
            if (remoteVideoTrackPublication.isTrackSubscribed()) {
                removeParticipantVideo(remoteParticipant);
            }
        }

    }

    private void removeParticipantVideo(RemoteParticipant remoteParticipant) {
        VideoTextureView videoTextureView = videoViewMap.get(remoteParticipant);
        VideoTrack videoTrack = (VideoTrack) videoTextureView.getTag();
        videoTrack.removeRenderer(videoTextureView);
        videoTextureView.setTag(null);
        videoViewMap.remove(remoteParticipant);
        videoTextureView.setVisibility(GONE);
        availableVideoTextureViews.add(videoTextureView);
    }

    /*
     * room events listener
     */
    private Room.Listener roomListener() {
        return new Room.Listener() {
            @Override
            public void onConnected(Room room) {
                localParticipant = room.getLocalParticipant();
                videoStatusTextView.setText(String.format("Connected to %s", room.getName()));
                setTitle(room.getName());

                for (RemoteParticipant remoteParticipant : room.getRemoteParticipants()) {
                    addRemoteParticipant(remoteParticipant);
                }
            }

            @Override
            public void onReconnecting(@NonNull Room room, @NonNull TwilioException twilioException) {
                videoStatusTextView.setText(String.format("Reconnecting to %s", room.getName()));
                reconnectingProgressBar.setVisibility(View.VISIBLE);
            }

            @Override
            public void onReconnected(@NonNull Room room) {
                videoStatusTextView.setText(String.format("Connected to %s", room.getName()));
                reconnectingProgressBar.setVisibility(GONE);
            }

            @Override
            public void onConnectFailure(Room room, TwilioException e) {
                videoStatusTextView.setText("Failed to connect");
                configureAudio(false);
                intializeUI();
            }

            @Override
            public void onDisconnected(Room room, TwilioException e) {
                localParticipant = null;
                videoStatusTextView.setText(String.format("Disconnected from %s", room.getName()));
                reconnectingProgressBar.setVisibility(GONE);
                MultiPartyActivity.this.room = null;
                // Only reinitialize the UI if disconnect was not called from onDestroy()
                if (!disconnectedFromOnDestroy) {
                    configureAudio(false);
                    initializeVideoTextureViews();
                    //         intializeUI();
                }
            }

            @Override
            public void onParticipantConnected(Room room, RemoteParticipant remoteParticipant) {
                addRemoteParticipant(remoteParticipant);
                isparticipant = true;
            }

            @Override
            public void onParticipantDisconnected(Room room, RemoteParticipant remoteParticipant) {
                removeRemoteParticipant(remoteParticipant);
            }

            @Override
            public void onRecordingStarted(Room room) {
                /*
                 * Indicates when media shared to a room is being recorded. Note that
                 * recording is only available in our Group Rooms developer preview.
                 */
            }

            @Override
            public void onRecordingStopped(Room room) {
                /*
                 * Indicates when media shared to a room is no longer being recorded. Note that
                 * recording is only available in our Group Rooms developer preview.
                 */

            }
        };
    }

    private RemoteParticipant.Listener remoteParticipantListener() {
        return new RemoteParticipant.Listener() {
            @Override
            public void onAudioTrackPublished(RemoteParticipant remoteParticipant,
                                              RemoteAudioTrackPublication remoteAudioTrackPublication) {
                Log.i(TAG, String.format("onAudioTrackPublished: " +
                                "[RemoteParticipant: identity=%s], " +
                                "[RemoteAudioTrackPublication: sid=%s, enabled=%b, " +
                                "subscribed=%b, name=%s]",
                        remoteParticipant.getIdentity(),
                        remoteAudioTrackPublication.getTrackSid(),
                        remoteAudioTrackPublication.isTrackEnabled(),
                        remoteAudioTrackPublication.isTrackSubscribed(),
                        remoteAudioTrackPublication.getTrackName()));
                videoStatusTextView.setText("onAudioTrackPublished");
                if (mediaPlayer != null)
                    mediaPlayer.stop();
            }

            @Override
            public void onAudioTrackUnpublished(RemoteParticipant remoteParticipant,
                                                RemoteAudioTrackPublication remoteAudioTrackPublication) {
                Log.i(TAG, String.format("onAudioTrackUnpublished: " +
                                "[RemoteParticipant: identity=%s], " +
                                "[RemoteAudioTrackPublication: sid=%s, enabled=%b, " +
                                "subscribed=%b, name=%s]",
                        remoteParticipant.getIdentity(),
                        remoteAudioTrackPublication.getTrackSid(),
                        remoteAudioTrackPublication.isTrackEnabled(),
                        remoteAudioTrackPublication.isTrackSubscribed(),
                        remoteAudioTrackPublication.getTrackName()));
                videoStatusTextView.setText("onAudioTrackUnpublished");
            }

            @Override
            public void onDataTrackPublished(RemoteParticipant remoteParticipant,
                                             RemoteDataTrackPublication remoteDataTrackPublication) {
                Log.i(TAG, String.format("onDataTrackPublished: " +
                                "[RemoteParticipant: identity=%s], " +
                                "[RemoteDataTrackPublication: sid=%s, enabled=%b, " +
                                "subscribed=%b, name=%s]",
                        remoteParticipant.getIdentity(),
                        remoteDataTrackPublication.getTrackSid(),
                        remoteDataTrackPublication.isTrackEnabled(),
                        remoteDataTrackPublication.isTrackSubscribed(),
                        remoteDataTrackPublication.getTrackName()));
                videoStatusTextView.setText("onDataTrackPublished");
            }

            @Override
            public void onDataTrackUnpublished(RemoteParticipant remoteParticipant,
                                               RemoteDataTrackPublication remoteDataTrackPublication) {
                Log.i(TAG, String.format("onDataTrackUnpublished: " +
                                "[RemoteParticipant: identity=%s], " +
                                "[RemoteDataTrackPublication: sid=%s, enabled=%b, " +
                                "subscribed=%b, name=%s]",
                        remoteParticipant.getIdentity(),
                        remoteDataTrackPublication.getTrackSid(),
                        remoteDataTrackPublication.isTrackEnabled(),
                        remoteDataTrackPublication.isTrackSubscribed(),
                        remoteDataTrackPublication.getTrackName()));
                videoStatusTextView.setText("onDataTrackUnpublished");
            }

            @Override
            public void onVideoTrackPublished(RemoteParticipant remoteParticipant,
                                              RemoteVideoTrackPublication remoteVideoTrackPublication) {
                Log.i(TAG, String.format("onVideoTrackPublished: " +
                                "[RemoteParticipant: identity=%s], " +
                                "[RemoteVideoTrackPublication: sid=%s, enabled=%b, " +
                                "subscribed=%b, name=%s]",
                        remoteParticipant.getIdentity(),
                        remoteVideoTrackPublication.getTrackSid(),
                        remoteVideoTrackPublication.isTrackEnabled(),
                        remoteVideoTrackPublication.isTrackSubscribed(),
                        remoteVideoTrackPublication.getTrackName()));
                videoStatusTextView.setText("onVideoTrackPublished");
            }

            @Override
            public void onVideoTrackUnpublished(RemoteParticipant remoteParticipant,
                                                RemoteVideoTrackPublication remoteVideoTrackPublication) {
                Log.i(TAG, String.format("onVideoTrackUnpublished: " +
                                "[RemoteParticipant: identity=%s], " +
                                "[RemoteVideoTrackPublication: sid=%s, enabled=%b, " +
                                "subscribed=%b, name=%s]",
                        remoteParticipant.getIdentity(),
                        remoteVideoTrackPublication.getTrackSid(),
                        remoteVideoTrackPublication.isTrackEnabled(),
                        remoteVideoTrackPublication.isTrackSubscribed(),
                        remoteVideoTrackPublication.getTrackName()));
                videoStatusTextView.setText("onVideoTrackUnpublished");
            }

            @Override
            public void onAudioTrackSubscribed(RemoteParticipant remoteParticipant,
                                               RemoteAudioTrackPublication remoteAudioTrackPublication,
                                               RemoteAudioTrack remoteAudioTrack) {
                Log.i(TAG, String.format("onAudioTrackSubscribed: " +
                                "[RemoteParticipant: identity=%s], " +
                                "[RemoteAudioTrack: enabled=%b, playbackEnabled=%b, name=%s]",
                        remoteParticipant.getIdentity(),
                        remoteAudioTrack.isEnabled(),
                        remoteAudioTrack.isPlaybackEnabled(),
                        remoteAudioTrack.getName()));
                videoStatusTextView.setText("onAudioTrackSubscribed");
            }

            @Override
            public void onAudioTrackUnsubscribed(RemoteParticipant remoteParticipant,
                                                 RemoteAudioTrackPublication remoteAudioTrackPublication,
                                                 RemoteAudioTrack remoteAudioTrack) {
                Log.i(TAG, String.format("onAudioTrackUnsubscribed: " +
                                "[RemoteParticipant: identity=%s], " +
                                "[RemoteAudioTrack: enabled=%b, playbackEnabled=%b, name=%s]",
                        remoteParticipant.getIdentity(),
                        remoteAudioTrack.isEnabled(),
                        remoteAudioTrack.isPlaybackEnabled(),
                        remoteAudioTrack.getName()));
                videoStatusTextView.setText("onAudioTrackUnsubscribed");
            }

            @Override
            public void onAudioTrackSubscriptionFailed(RemoteParticipant remoteParticipant,
                                                       RemoteAudioTrackPublication remoteAudioTrackPublication,
                                                       TwilioException twilioException) {
                Log.i(TAG, String.format("onAudioTrackSubscriptionFailed: " +
                                "[RemoteParticipant: identity=%s], " +
                                "[RemoteAudioTrackPublication: sid=%b, name=%s]" +
                                "[TwilioException: code=%d, message=%s]",
                        remoteParticipant.getIdentity(),
                        remoteAudioTrackPublication.getTrackSid(),
                        remoteAudioTrackPublication.getTrackName(),
                        twilioException.getCode(),
                        twilioException.getMessage()));
                videoStatusTextView.setText("onAudioTrackSubscriptionFailed");
            }

            @Override
            public void onDataTrackSubscribed(RemoteParticipant remoteParticipant,
                                              RemoteDataTrackPublication remoteDataTrackPublication,
                                              RemoteDataTrack remoteDataTrack) {
                Log.i(TAG, String.format("onDataTrackSubscribed: " +
                                "[RemoteParticipant: identity=%s], " +
                                "[RemoteDataTrack: enabled=%b, name=%s]",
                        remoteParticipant.getIdentity(),
                        remoteDataTrack.isEnabled(),
                        remoteDataTrack.getName()));
                videoStatusTextView.setText("onDataTrackSubscribed");
            }

            @Override
            public void onDataTrackUnsubscribed(RemoteParticipant remoteParticipant,
                                                RemoteDataTrackPublication remoteDataTrackPublication,
                                                RemoteDataTrack remoteDataTrack) {
                Log.i(TAG, String.format("onDataTrackUnsubscribed: " +
                                "[RemoteParticipant: identity=%s], " +
                                "[RemoteDataTrack: enabled=%b, name=%s]",
                        remoteParticipant.getIdentity(),
                        remoteDataTrack.isEnabled(),
                        remoteDataTrack.getName()));
                videoStatusTextView.setText("onDataTrackUnsubscribed");
            }

            @Override
            public void onDataTrackSubscriptionFailed(RemoteParticipant remoteParticipant,
                                                      RemoteDataTrackPublication remoteDataTrackPublication,
                                                      TwilioException twilioException) {
                Log.i(TAG, String.format("onDataTrackSubscriptionFailed: " +
                                "[RemoteParticipant: identity=%s], " +
                                "[RemoteDataTrackPublication: sid=%b, name=%s]" +
                                "[TwilioException: code=%d, message=%s]",
                        remoteParticipant.getIdentity(),
                        remoteDataTrackPublication.getTrackSid(),
                        remoteDataTrackPublication.getTrackName(),
                        twilioException.getCode(),
                        twilioException.getMessage()));
                videoStatusTextView.setText("onDataTrackSubscriptionFailed");
            }

            @Override
            public void onVideoTrackSubscribed(RemoteParticipant remoteParticipant,
                                               RemoteVideoTrackPublication remoteVideoTrackPublication,
                                               RemoteVideoTrack remoteVideoTrack) {
                Log.i(TAG, String.format("onVideoTrackSubscribed: " +
                                "[RemoteParticipant: identity=%s], " +
                                "[RemoteVideoTrack: enabled=%b, name=%s]",
                        remoteParticipant.getIdentity(),
                        remoteVideoTrack.isEnabled(),
                        remoteVideoTrack.getName()));
                videoStatusTextView.setText("onVideoTrackSubscribed");
                addRemoteParticipantVideo(remoteParticipant, remoteVideoTrack);
            }

            @Override
            public void onVideoTrackUnsubscribed(RemoteParticipant remoteParticipant,
                                                 RemoteVideoTrackPublication remoteVideoTrackPublication,
                                                 RemoteVideoTrack remoteVideoTrack) {
                Log.i(TAG, String.format("onVideoTrackUnsubscribed: " +
                                "[RemoteParticipant: identity=%s], " +
                                "[RemoteVideoTrack: enabled=%b, name=%s]",
                        remoteParticipant.getIdentity(),
                        remoteVideoTrack.isEnabled(),
                        remoteVideoTrack.getName()));
                videoStatusTextView.setText("onVideoTrackUnsubscribed");
                removeParticipantVideo(remoteParticipant);
            }

            @Override
            public void onVideoTrackSubscriptionFailed(RemoteParticipant remoteParticipant,
                                                       RemoteVideoTrackPublication remoteVideoTrackPublication,
                                                       TwilioException twilioException) {
                Log.i(TAG, String.format("onVideoTrackSubscriptionFailed: " +
                                "[RemoteParticipant: identity=%s], " +
                                "[RemoteVideoTrackPublication: sid=%b, name=%s]" +
                                "[TwilioException: code=%d, message=%s]",
                        remoteParticipant.getIdentity(),
                        remoteVideoTrackPublication.getTrackSid(),
                        remoteVideoTrackPublication.getTrackName(),
                        twilioException.getCode(),
                        twilioException.getMessage()));
                videoStatusTextView.setText("onVideoTrackSubscriptionFailed");
                Snackbar.make(connectActionFab,
                        String.format("Failed to subscribe to %s video track",
                                remoteParticipant.getIdentity()),
                        Snackbar.LENGTH_LONG)
                        .show();
            }

            @Override
            public void onAudioTrackEnabled(RemoteParticipant remoteParticipant,
                                            RemoteAudioTrackPublication remoteAudioTrackPublication) {

            }

            @Override
            public void onAudioTrackDisabled(RemoteParticipant remoteParticipant,
                                             RemoteAudioTrackPublication remoteAudioTrackPublication) {

            }

            @Override
            public void onVideoTrackEnabled(RemoteParticipant remoteParticipant,
                                            RemoteVideoTrackPublication remoteVideoTrackPublication) {

            }

            @Override
            public void onVideoTrackDisabled(RemoteParticipant remoteParticipant,
                                             RemoteVideoTrackPublication remoteVideoTrackPublication) {

            }
        };
    }

    private DialogInterface.OnClickListener connectClickListener(final EditText roomEditText) {
        return (dialog, which) -> {

            //video record
          /*  initRecorder();
            prepareRecorder();

            mProjectionManager = (MediaProjectionManager) getSystemService
                    (Context.MEDIA_PROJECTION_SERVICE);
            mMediaProjectionCallback = new MediaProjectionCallback();
            shareScreen();*/


            /*
             * Connect to room
             */
            if (!AppUtils.getText(roomEditText).isEmpty())
                connectToRoom(roomEditText.getText().toString(), "send");
            else
                showSnackBar(getActivity(), getString(R.string.pleaee_enter_roomname));
        };
    }

    //delet the document
    @Override
    public void onClick_VideoCall(int pos) {

    }

    //open dialog for edit
    @Override
    public void onClick_Radio(int pos) {

    }

    /* //onactivity result for video record
     @Override
     public void onActivityResult(int requestCode, int resultCode, Intent data) {
         if (requestCode != PERMISSION_CODE) {
             return;
         }
         if (resultCode != RESULT_OK) {
             Toast.makeText(this,
                     "Screen Cast Permission Denied", Toast.LENGTH_SHORT).show();
             return;
         }
         try {
             mMediaProjection = mProjectionManager.getMediaProjection(resultCode, data);
             mMediaProjection.registerCallback(mMediaProjectionCallback, null);
             mVirtualDisplay = createVirtualDisplay();
             mMediaRecorder.start();
         }catch (Exception e)
         {}

     }*/

    private View.OnClickListener disconnectClickListener() {
        return v -> {
            /*
             * Disconnect from room
             */
            if (room != null) {
                room.disconnect();
            }
            if (mediaPlayer != null)
                mediaPlayer.stop();
            if (customHandler != null)
                customHandler.removeCallbacks(updateTimerThread);

            //   endtime = String.valueOf(Calendar.getInstance().getTime());

            getVideoAdd();
            //   sendDisconnectNotification();
            //    startActivity(new Intent(MultiPartyActivity.this, DashBoardActivity.class).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK));
            finish();
            //  intializeUI();
        };
    }

    //video record
    private void initRecorder() {
        if (mMediaRecorder == null) {
            mMediaRecorder = new MediaRecorder();
            mMediaRecorder.setAudioSource(MediaRecorder.AudioSource.MIC);
            mMediaRecorder.setVideoSource(MediaRecorder.VideoSource.SURFACE);
            mMediaRecorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4);
            mMediaRecorder.setVideoEncoder(MediaRecorder.VideoEncoder.H264);
            mMediaRecorder.setAudioEncoder(MediaRecorder.AudioEncoder.AMR_NB);
            mMediaRecorder.setVideoEncodingBitRate(512 * 1000);
            mMediaRecorder.setVideoFrameRate(30);
            mMediaRecorder.setVideoSize(DISPLAY_WIDTH, DISPLAY_HEIGHT);
            mMediaRecorder.setOutputFile(getFilePath());
        }
    }

    //get file path for video record
    public String getFilePath() {
        final String directory = Environment.getExternalStorageDirectory() + File.separator + "Recordings";
        if (!Environment.MEDIA_MOUNTED.equals(Environment.getExternalStorageState())) {
            Toast.makeText(this, "Failed to get External Storage", Toast.LENGTH_SHORT).show();
            return null;
        }
        final File folder = new File(directory);
        boolean success = true;
        if (!folder.exists()) {
            success = folder.mkdir();
        }
        String filePath;
        if (success) {
            String videoName = ("capture_" + getCurSysDate() + ".mp4");
            filePath = directory + File.separator + videoName;
        } else {
            Toast.makeText(this, "Failed to create Recordings directory", Toast.LENGTH_SHORT).show();
            return null;
        }
        return filePath;
    }

    //set timestamp for video record
    public String getCurSysDate() {
        return new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss").format(new Date());
    }

    private void sendDisconnectNotification() {
        if (AppUtils.isConnectedToInternet(getActivity())) {
            HashMap<String, String> params = new HashMap<>();
            params.put("user_id", "" + MySharedPreferences.getMySharedPreferences().getDoctorID());
            params.put("role", "Doctor");
            params.put("participate_id", patient_id);
            params.put("access_token", "" + MySharedPreferences.getMySharedPreferences().getAccessToken());
            params.put("user_device_id", "" + "" + MySharedPreferences.getMySharedPreferences().getDeviceId());
            Call<Videocalling_response> call;
            call = RetrofitRestClient_Encryption.getInstance().getdisconnectNotification(params);
            if (call == null) return;

            call.enqueue(new Callback<Videocalling_response>() {
                @Override
                public void onResponse(@NonNull Call<Videocalling_response> call, @NonNull Response<Videocalling_response> response) {
                    Videocalling_response videocalling_response;
                    if (response.isSuccessful()) {
                        videocalling_response = response.body();
                        if (Objects.requireNonNull(videocalling_response).getCode() == 200) {
                            //             Toast.makeText(MultiPartyActivity.this, videocalling_response.getMessage(), Toast.LENGTH_SHORT).show();
                        } else {
                            showSnackBar(getActivity(), videocalling_response.getMessage());
                        }

                    } else {
                        showSnackBar(getActivity(), response.message());
                    }
                }

                @Override
                public void onFailure(@NonNull Call<Videocalling_response> call, @NonNull Throwable t) {
                    getMethodFailure(t);
                }
            });

        } else {
            showSnackBar(getActivity(), getString(R.string.please_check_your_network));
        }
    }

    @Override
    public void onBackPressed() {
        //      super.onBackPressed();
        if (backflag == 1) {
            layout_history.setVisibility(GONE);
            layout_video.setVisibility(View.VISIBLE);
            li_video_container_top.setVisibility(View.VISIBLE);
            li_videomain_layout.getLayoutParams().width = ViewGroup.LayoutParams.MATCH_PARENT;
            li_videomain_layout.requestLayout();
            videoStatusTextView.setVisibility(GONE);
            LinearLayout.LayoutParams param = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT, 1);
            li_video_container_bottom.setLayoutParams(param);
            backflag = 0;
            //   li_video_container_bottom.setGravity(Gravity.BOTTOM);

        } else if (backflag == 2) {
            layout_document.setVisibility(GONE);
            layout_history.setVisibility(View.VISIBLE);
            backflag = 1;
        } else if (backflag == 3) {
            txtHeaderTitle.setText(getString(R.string.select_Doctor));
            doctorlistAPI();
            backflag = 2;
        } else if (backflag == 4) {
            layout_document.setVisibility(View.VISIBLE);
            rl_fullimag.setVisibility(GONE);
            li_webvie.setVisibility(GONE);
            backflag = 3;
        } else {
            if (localVideoTrack != null) {
                if (localParticipant != null) {
                    localParticipant.unpublishTrack(localVideoTrack);
                }

                localVideoTrack.release();
                localVideoTrack = null;
            }
            if (localAudioTrack != null) {
                localAudioTrack.release();
                localAudioTrack = null;
            }
            getVideoAdd();
            finish();
        }
    }

    //patient document details click listner
    @OnClick({R.id.ivBackArrow, R.id.ivRight,R.id.iv_Right, R.id.rl_medical_history, R.id.rl_doctor_notes,R.id.fb_pharmacy,R.id.fb_laboratory})
    public void onViewClicked(View view) {
        switch (view.getId()) {
            case R.id.ivBackArrow:

                if (backflag == 1) {
                    layout_history.setVisibility(GONE);
                    layout_video.setVisibility(View.VISIBLE);
                    li_video_container_top.setVisibility(View.VISIBLE);
                    li_videomain_layout.getLayoutParams().width = ViewGroup.LayoutParams.MATCH_PARENT;
                    li_videomain_layout.requestLayout();
                    videoStatusTextView.setVisibility(GONE);
                    LinearLayout.LayoutParams param = new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT, 1);
                    li_video_container_bottom.setLayoutParams(param);
                    backflag = 0;
                    //   li_video_container_bottom.setGravity(Gravity.BOTTOM);

                } else if (backflag == 2) {
                    layout_document.setVisibility(GONE);
                    layout_history.setVisibility(View.VISIBLE);
                    backflag = 1;
                } else if (backflag == 3) {
                    txtHeaderTitle.setText(getString(R.string.select_Doctor));
                    doctorlistAPI();
                    backflag = 2;
                } else {
                    startActivity(new Intent(MultiPartyActivity.this, DashBoardActivity.class).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK));
                    finish();
                }
                break;
            case R.id.fb_pharmacy:
                startActivity(new Intent(MultiPartyActivity.this, PharmacyActivity.class).putExtra("PATIENTID",patient_id));
                break;
            case R.id.fb_laboratory:
                startActivity(new Intent(MultiPartyActivity.this, LabActivity.class).putExtra("PATIENTID",patient_id));
                break;
            case R.id.ivRight:
                dialog.show();
                break;
            case R.id.iv_Right:
                dialog.show();
                break;

            case R.id.rl_medical_history:
                medicalflag = "medical_document";
                layout_document.setVisibility(View.VISIBLE);
                layout_history.setVisibility(View.GONE);
                layout_video.setVisibility(GONE);
                txtHeaderTitle.setText(getString(R.string.select_Doctor));
                backflag = 2;
                doctorlistAPI();
                break;
            case R.id.rl_doctor_notes:
                medicalflag = "medical_notes";
                layout_document.setVisibility(View.VISIBLE);
                layout_history.setVisibility(View.GONE);
                layout_video.setVisibility(GONE);
                txtHeaderTitle.setText(getString(R.string.select_Doctor));
                doctorlistAPI();
                backflag = 2;
             /*   startActivity(new Intent(MultiPartyActivity.this, SelectDoctorActivity.class)
                        .putExtra("PATIENT_NAME", strPatient_name).putExtra("PATIENT_ID", patient_id)
                        .putExtra("SELECT", "NOTES"));
                AppUtils.startFromRightToLeft(this);
             */
                break;

        }
    }

    /*
     * for Doctor List api
     * */
    private void doctorlistAPI() {
        if (AppUtils.isConnectedToInternet(getActivity())) {
            showProgressDialog(getActivity());
            txtNoData.setVisibility(View.GONE);
            txtTryAgain.setVisibility(View.GONE);
            JSONObject params=new JSONObject();
            try {
                params.put("user_device_id", String.valueOf(MySharedPreferences.getMySharedPreferences().getDeviceId()));
                params.put("user_id", String.valueOf(patient_id));
                params.put("access_token", "" + MySharedPreferences.getMySharedPreferences().getAccessToken());

            } catch (JSONException e) {
                e.printStackTrace();
            }
            JsonParser jsonParser = new JsonParser();
            JsonObject object = (JsonObject) jsonParser.parse(params.toString());

            Call<SelectDoctorModel> call;
            call = RetrofitRestClient_Encryption.getInstance().doctorList_Api(object);
            if (call == null) return;
            call.enqueue(new Callback<SelectDoctorModel>() {
                @Override
                public void onResponse(@NonNull Call<SelectDoctorModel> call, @NonNull Response<SelectDoctorModel> response) {
                    hideProgressDialog();
                    SelectDoctorModel listResponse;
                    if (response.isSuccessful()) {
                        listResponse = response.body();
                        if (Objects.requireNonNull(listResponse).getCode() == 200) {
                            selectDoctorList.clear();
                            selectDoctorList.addAll(listResponse.getData());
                            lstDocument.setVisibility(View.VISIBLE);
                            linearLayoutManager = new LinearLayoutManager(getActivity(), LinearLayoutManager.VERTICAL, false);
                            lstDocument.setLayoutManager(linearLayoutManager);//Linear Items
                            lstDocument.setItemAnimator(new DefaultItemAnimator());
                            selectDoctorAdapter = new SelectDoctorAdapter(getActivity(), selectDoctorList, null, MultiPartyActivity.this, "Multipart");
                            lstDocument.setAdapter(selectDoctorAdapter);
                            selectDoctorAdapter.setOnItemClickLister(new SelectDoctorAdapter.OnItemClickLister() {
                                @Override
                                public void itemClicked(View view, int position) {
                                    if (medicalflag.equalsIgnoreCase("medical_document")) {
                                        medicaldocumentlistAPI(selectDoctorList.get(position).getUserId(), selectDoctorList.get(position).getHospital_id());
                                        txtHeaderTitle.setText(getString(R.string.attachment));
                                        backflag = 3;
                                    } else if (medicalflag.equalsIgnoreCase("medical_notes")) {
                                        noteslistAPI(selectDoctorList.get(position).getUserId(), selectDoctorList.get(position).getHospital_id());
                                        txtHeaderTitle.setText(getString(R.string.notes));
                                        backflag = 3;

                             /*           startActivity(new Intent(SelectDoctorActivity.this, PatientNoteActivity.class)
                                                .putExtra("PATIENT_NAME", patient_name)
                                                .putExtra("PATIENT_ID", patient_id)
                                                .putExtra("NOTES", "SELECT_DOCTOR")
                                                .putExtra("DOCTOR_ID", list.get(position).getUserId())
                                        );
*/
                                        //                                      Log.e("ID", "DOCTOR_ID" + list.get(position).getUserId());
                                    }

                                }
                            });

                        } else if (Objects.requireNonNull(listResponse).getCode() == 999) {
                            Toast.makeText(getActivity(), getResources().getString(R.string.unauthorize_attempt), Toast.LENGTH_LONG).show();
                            logout();
                        } else {
                            txtNoData.setText(listResponse.getMessage());
                            txtNoData.setVisibility(View.VISIBLE);
                        }

                    } else {
                        showSnackBar(getActivity(), response.message());
                    }
                }

                @Override
                public void onFailure(@NonNull Call<SelectDoctorModel> call, @NonNull Throwable t) {
                    //            mainProgress.setVisibility(View.GONE);
                    hideProgressDialog();
                    getMethodFailure(t);
                }
            });

        } else {
            //  mainProgress.setVisibility(View.GONE);
            txtNoData.setVisibility(View.VISIBLE);
            txtNoData.setText(getResources().getString(R.string.please_check_your_network));
            txtTryAgain.setVisibility(View.VISIBLE);
        }
    }

    /*
     * for note List api
     * */
    private void noteslistAPI(int doctor_id, String hospitalid) {
        if (AppUtils.isConnectedToInternet(getActivity())) {
            showProgressDialog(getActivity());
            txtNoData.setVisibility(View.GONE);
            txtTryAgain.setVisibility(View.GONE);
            lstDocument.setVisibility(View.VISIBLE);
            JSONObject params=new JSONObject();
            try {
                if (hospitalid != null) {
                    if (hospitalid.length() > 0)
                        params.put("hospital_id", hospitalid);
                }
                params.put("patient_user_id", String.valueOf(patient_id));
                params.put("dr_user_id", String.valueOf(doctor_id));
                params.put("access_token", MySharedPreferences.getMySharedPreferences().getAccessToken());
                params.put("user_device_id", MySharedPreferences.getMySharedPreferences().getDeviceId());

            } catch (JSONException e) {
                e.printStackTrace();
            }
            JsonParser jsonParser = new JsonParser();
            JsonObject object = (JsonObject) jsonParser.parse(params.toString());

            Call<NoteListResponse> call;
            call = RetrofitRestClient_Encryption.getInstance().noteList(object);

            if (call == null) return;

            call.enqueue(new Callback<NoteListResponse>() {
                @Override
                public void onResponse(@NonNull Call<NoteListResponse> call, @NonNull Response<NoteListResponse> response) {
                    hideProgressDialog();
                    NoteListResponse listResponse;
                    if (response.isSuccessful()) {
                        listResponse = response.body();
                        if (Objects.requireNonNull(listResponse).getCode() == 200) {
                            noteLists.clear();
                            noteLists.addAll(listResponse.getData());
                            lstDocument.setLayoutManager(new LinearLayoutManager(getActivity()));
                            patientNoteAdapter = new PatientNoteAdapter(getActivity(), noteLists, MultiPartyActivity.this, "SELECT_PATIENT");
                            lstDocument.setAdapter(patientNoteAdapter);


                        } else if (Objects.requireNonNull(listResponse).getCode() == 999) {
                            Toast.makeText(getActivity(), getResources().getString(R.string.unauthorize_attempt), Toast.LENGTH_LONG).show();
                            logout();
                        } else {
                            lstDocument.setVisibility(View.GONE);
                            txtNoData.setText(listResponse.getMessage());
                            txtNoData.setVisibility(View.VISIBLE);
                        }

                    } else {
                        showSnackBar(getActivity(), response.message());
                    }
                }

                @Override
                public void onFailure(@NonNull Call<NoteListResponse> call, @NonNull Throwable t) {
                    hideProgressDialog();
                    getMethodFailure(t);
                }
            });

        } else {
            lstDocument.setVisibility(View.GONE);
            txtNoData.setVisibility(View.VISIBLE);
            txtNoData.setText(getResources().getString(R.string.please_check_your_network));
            txtTryAgain.setVisibility(View.VISIBLE);
        }
    }

    /*
     * for patient Document List api
     * */
    private void medicaldocumentlistAPI(Integer doctorid, String hospitalid) {
        if (AppUtils.isConnectedToInternet(getActivity())) {
            showProgressDialog(getActivity());
            txtNoData.setVisibility(View.GONE);
            txtTryAgain.setVisibility(View.GONE);
            lstDocument.setVisibility(View.VISIBLE);
            JSONObject params=new JSONObject();
            try {
                if (hospitalid != null) {
                    if (hospitalid.length() > 0)
                        params.put("hospital_id", hospitalid);
                }
                params.put("user_id", String.valueOf(doctorid));
                params.put("patient_user_id", String.valueOf(patient_id));
                params.put("user_device_id", MySharedPreferences.getMySharedPreferences().getDeviceId());
                params.put("access_token", MySharedPreferences.getMySharedPreferences().getAccessToken());

            } catch (JSONException e) {
                e.printStackTrace();
            }
            JsonParser jsonParser = new JsonParser();
            JsonObject object = (JsonObject) jsonParser.parse(params.toString());

            Call<DocumentListResponse> call;
            call = RetrofitRestClient_Encryption.getInstance().medical_documentList_Api(object);
            if (call == null) return;
            call.enqueue(new Callback<DocumentListResponse>() {
                @Override
                public void onResponse(@NonNull Call<DocumentListResponse> call, @NonNull Response<DocumentListResponse> response) {
                    hideProgressDialog();
                    DocumentListResponse listResponse;
                    if (response.isSuccessful()) {
                        listResponse = response.body();
                        if (Objects.requireNonNull(listResponse).getCode() == 200) {
                            documentlist.clear();
                            documentlist.addAll(listResponse.getData());
                            lstDocument.setLayoutManager(new LinearLayoutManager(getActivity()));
                            medicalDocumentAdapter = new MedicalDocumentAdapter(getActivity(), documentlist, MultiPartyActivity.this);
                            lstDocument.setAdapter(medicalDocumentAdapter);
                         /*   if (MySharedPreferences.getMySharedPreferences().getDoctorID() == doctor_id) {
                                enableSwipeToDeleteAndUndo();
                            }
*/
                            medicalDocumentAdapter.setOnItemClickLister(new MedicalDocumentAdapter.OnItemClickLister() {
                                @Override
                                public void itemClicked(View view, int position) {
                                    backflag = 4;
                                    layout_document.setVisibility(GONE);
                                    String type = documentlist.get(position).getFilepath().substring(documentlist.get(position).getFilepath().length() - 3);
                                  /*  if (type.equalsIgnoreCase("pdf")) {
                                       // rl_fullimag.setVisibility(GONE);
                                        li_webvie.setVisibility(GONE);
                                        Intent intent = new Intent();
                                        intent.setDataAndType(Uri.parse(documentlist.get(position).getFilepath()), "application/pdf");
                                        Intent chooserIntent = Intent.createChooser(intent, "Open Report");
                                        startActivity(chooserIntent);

                                    }
                                    else {
                                  */      rl_fullimag.setVisibility(View.VISIBLE);
                                        Glide.with(getActivity())
                                                .load(documentlist.get(position).getFilepath())
                                                .listener(new RequestListener<Drawable>() {
                                                    @Override
                                                    public boolean onLoadFailed(@Nullable GlideException e, Object model, Target<Drawable> target, boolean isFirstResource) {
                                                        progress.setVisibility(View.GONE);
                                                        return false;
                                                    }

                                                    @Override
                                                    public boolean onResourceReady(Drawable resource, Object model, Target<Drawable> target, DataSource dataSource, boolean isFirstResource) {
                                                        progress.setVisibility(View.GONE);
                                                        return false;
                                                    }
                                                })
                                                .into(imgFull);
                                    //}
                           /*
                                    txtHeaderTitle.setText("Pdf Viewer");
                                    webview.setWebViewClient(new AppWebViewClients());
                                    webview.getSettings().setJavaScriptEnabled(true);
                                    webview.getSettings().setBuiltInZoomControls(true);
                                    try {
                                        url = URLEncoder.encode(documentlist.get(position).getFilepath(), "UTF-8");
                                        webview.loadUrl("http://docs.google.com/gview?embedded=true&url=" + url);
                                    } catch (UnsupportedEncodingException e) {
                                        e.printStackTrace();
                                    }*/

                                    //String base = Environment.getExternalStorageDirectory().getAbsolutePath().toString();
                                    //  String imagePath = "file://"+ base + "/image_name.jpg";
                                    //    String html = "<html><head></head><body> <img src=\""+ imagePath + "\"> </body></html>";
                                }
                            });

                        } else if (Objects.requireNonNull(listResponse).getCode() == 999) {
                            Toast.makeText(getActivity(), getResources().getString(R.string.unauthorize_attempt), Toast.LENGTH_LONG).show();
                            logout();
                        } else {
                            lstDocument.setVisibility(View.GONE);
                            txtNoData.setText(listResponse.getMessage());
                            txtNoData.setVisibility(View.VISIBLE);
                        }

                    } else {
                        showSnackBar(getActivity(), response.message());
                    }
                }

                @Override
                public void onFailure(@NonNull Call<DocumentListResponse> call, @NonNull Throwable t) {
                    hideProgressDialog();
                    getMethodFailure(t);
                }
            });

        } else {
            lstDocument.setVisibility(View.GONE);
            txtNoData.setVisibility(View.VISIBLE);
            txtNoData.setText(getResources().getString(R.string.please_check_your_network));
            txtTryAgain.setVisibility(View.VISIBLE);
        }
    }

    private View.OnClickListener connectActionClickListener() {
        return v -> showConnectDialog();
    }

    private DialogInterface.OnClickListener cancelConnectDialogClickListener() {
        return (dialog, which) -> {
            intializeUI();
            connectDialog.dismiss();
        };
    }

    private View.OnClickListener localVideoClickListener() {
        return v -> {
            /*
             * Enable/disable the local video track
             */
            if (localVideoTrack != null) {
                boolean enable = !localVideoTrack.isEnabled();
                localVideoTrack.enable(enable);
                int icon;
                if (enable) {
                    icon = R.drawable.video_2;
                    //   switchCameraActionFab.show();
                } else {
                    icon = R.drawable.video_pause;
                    // switchCameraActionFab.hide();
                }
                localVideoActionFab.setImageDrawable(
                        ContextCompat.getDrawable(MultiPartyActivity.this, icon));
            }
        };
    }

    private View.OnClickListener muteClickListener() {
        return v -> {
            /*
             * Enable/disable the local audio track. The results of this operation are
             * signaled to other Participants in the same room. When an audio track is
             * disabled, the audio is muted.
             */
            if (localAudioTrack != null) {
                boolean enable = !localAudioTrack.isEnabled();
                localAudioTrack.enable(enable);
                int icon = enable ?
                        R.drawable.mic : R.drawable.mute;
                muteActionFab.setImageDrawable(ContextCompat.getDrawable(
                        MultiPartyActivity.this, icon));
            }
        };
    }

    /* VIDEO ADD API CALL---------------------------------------------------------------------------------------------------------*/
    private void getVideoAdd() {
        if (AppUtils.isConnectedToInternet(getActivity())) {
            calander = Calendar.getInstance();
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            endtime = sdf.format(calander.getTime());
            JSONObject params=new JSONObject();
            try {
                params.put("patient_user_id", patient_id);
                params.put("user_device_id", MySharedPreferences.getMySharedPreferences().getDeviceId());
                params.put("access_token", MySharedPreferences.getMySharedPreferences().getAccessToken());
                params.put("physician_user_id", "" + MySharedPreferences.getMySharedPreferences().getDoctorID());
                params.put("payment_id", payment_id);
                params.put("participant",""+ isparticipant);
                params.put("appointment_id", appointment_id);
                params.put("start_time", starttime);
                params.put("end_time", endtime);
                params.put("is_conference", conference_call);
                params.put("date_time", dateToStr);
                params.put("time_duration", time);
                params.put("charge", amount);
                params.put("call_status", callstatus);
                if (conference_call.equalsIgnoreCase("Y"))
                    params.put("con_physician_id", conferene_user_id);

            } catch (JSONException e) {
                e.printStackTrace();
            }
            JsonParser jsonParser = new JsonParser();
            JsonObject object = (JsonObject) jsonParser.parse(params.toString());

            Call<VideoAddResponse> call;
            call = RetrofitRestClient_Encryption.getInstance().getVideoAdd(object);
            if (call == null) return;

            call.enqueue(new Callback<VideoAddResponse>() {
                @Override
                public void onResponse(@NonNull Call<VideoAddResponse> call, @NonNull Response<VideoAddResponse> response) {
                    VideoAddResponse videoAddResponse;
                    if (response.isSuccessful()) {
                        videoAddResponse = response.body();
                        if (Objects.requireNonNull(videoAddResponse).getCode() == 200) {
                           // Toast.makeText(MultiPartyActivity.this, videoAddResponse.getMessage(), Toast.LENGTH_SHORT).show();
                        } else {
                            showSnackBar(getActivity(), videoAddResponse.getMessage());
                        }

                    } else {
                        showSnackBar(getActivity(), response.message());
                    }
                }

                @Override
                public void onFailure(@NonNull Call<VideoAddResponse> call, @NonNull Throwable t) {
                    getMethodFailure(t);
                }
            });

        } else {
            showSnackBar(getActivity(), getString(R.string.please_check_your_network));
        }
    }

    private void retrieveAccessTokenfromServer(String data) {
        Ion.with(this)
                .load(String.format("%s?identity=%s", data,
                        UUID.randomUUID().toString()))
                .asString()
                .setCallback((e, token) -> {
                    if (e == null) {
                        MultiPartyActivity.this.accessToken = token;
                    } else {
                        Toast.makeText(MultiPartyActivity.this,
                                R.string.error_retrieving_access_token, Toast.LENGTH_LONG)
                                .show();
                    }
                });
    }

    private void configureAudio(boolean enable) {
        if (enable) {
            previousAudioMode = audioManager.getMode();
            // Request audio focus before making any device switch
            requestAudioFocus();
            /*
             * Use MODE_IN_COMMUNICATION as the default audio mode. It is required
             * to be in this mode when playout and/or recording starts for the best
             * possible VoIP performance. Some devices have difficulties with
             * speaker mode if this is not set.
             */
            audioManager.setMode(AudioManager.MODE_IN_COMMUNICATION);
            /*
             * Always disable microphone mute during a WebRTC call.
             */
            previousMicrophoneMute = audioManager.isMicrophoneMute();
            audioManager.setMicrophoneMute(false);
        } else {
            audioManager.setMode(previousAudioMode);
            audioManager.abandonAudioFocus(null);
            audioManager.setMicrophoneMute(previousMicrophoneMute);
        }
    }

    private void requestAudioFocus() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            AudioAttributes playbackAttributes = new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_VOICE_COMMUNICATION)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build();
            AudioFocusRequest focusRequest =
                    new AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT)
                            .setAudioAttributes(playbackAttributes)
                            .setAcceptsDelayedFocusGain(true)
                            .setOnAudioFocusChangeListener(
                                    i -> {
                                    })
                            .build();
            audioManager.requestAudioFocus(focusRequest);
        } else {
            audioManager.requestAudioFocus(null, AudioManager.STREAM_VOICE_CALL,
                    AudioManager.AUDIOFOCUS_GAIN_TRANSIENT);
        }
    }

    public void opendilaog(String image) {
        doctorProfileDialog.show();
        Glide.with(this)
                .load(image)
                .into(doctorProfileDialog.imagecamera);
        doctorProfileDialog.imagecamera.setOnClickListener(v -> {
            Intent i = new Intent(getActivity(), FullImageActivity.class);
            i.putExtra("URL", image);
            doctorProfileDialog.dismiss();
            startActivity(i);
        });
    }
}
