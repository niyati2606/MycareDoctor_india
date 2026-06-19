package com.mycaredoctor_india.activity;

import android.Manifest;
import android.accounts.AuthenticatorException;
import android.accounts.NetworkErrorException;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Build;
import android.provider.MediaStore;
import androidx.annotation.NonNull;
import android.os.Bundle;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.appcompat.widget.AppCompatTextView;
import android.text.TextUtils;
import android.util.Base64;
import android.util.Log;
import android.view.View;
import android.widget.DatePicker;
import android.widget.LinearLayout;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mycaredoctor_india.model.UploadPrescription_Response;
import com.mycaredoctor_india.R;
import com.mycaredoctor_india.dialog.TockenDialog;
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
import java.net.SocketTimeoutException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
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

public class UploadActivity extends BaseActivity {

    @BindView(R.id.img_choosepic)
    AppCompatImageView img_choosepic;
    @BindView(R.id.li_startdate)
    LinearLayout li_startdate;
    @BindView(R.id.li_enddate)
    LinearLayout li_enddate;
    @BindView(R.id.txt_end)
    AppCompatTextView txt_end;
    @BindView(R.id.txt_header_title)
    AppCompatTextView txt_header_title;
    @BindView(R.id.txt_starttime)
    AppCompatTextView txt_starttime;
    private DatePicker datePicker;
    private static final int RC_WRITE_STORAGE_PERM = 124;
    private static final int RC_READ_STORAGE_PERM = 125;
    private String userChoosenTask, picturePath = "";
    private int PICK_CAMERA_REQUEST = 2;
    private static final int RC_CAMERA_PERM = 123;
    private CameraPhoto cameraPhoto;
    boolean progress = false;
    int year, month, dayOfMonth;
    private int PICK_IMAGE_REQUEST = 1;
    int patientid;
    Calendar calendar = Calendar.getInstance();
    TockenDialog dialog;
    Date date1, date2;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_upload);
        ButterKnife.bind(this);
        initview();
    }

    private void initview() {
        dialog = new TockenDialog(this);
        Intent intent = getIntent();
        patientid = Integer.parseInt(intent.getStringExtra("PATIENTID"));
        txt_header_title.setText("Add prescription");


    }

    /**
     * uploadapi
     **/
    private void uploadApi() {
        if (AppUtils.isConnectedToInternet(getActivity())) {
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            Bitmap bitmap = BitmapFactory.decodeFile(picturePath);
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, byteArrayOutputStream);
            byte[] imageBytes = byteArrayOutputStream.toByteArray();
            String imageString = Base64.encodeToString(imageBytes, Base64.DEFAULT);
            showProgressDialog(getActivity());
            JSONObject params=new JSONObject();
            try {
                if (MySharedPreferences.getMySharedPreferences().getAccositedType().equalsIgnoreCase("Hospital"))
                    params.put("hospital_id", "" + MySharedPreferences.getMySharedPreferences().getHospitalId());
                params.put("physician_user_id", String.valueOf(MySharedPreferences.getMySharedPreferences().getDoctorID()));
                params.put("user_device_id", MySharedPreferences.getMySharedPreferences().getDeviceId());
                params.put("access_token", MySharedPreferences.getMySharedPreferences().getAccessToken());
                params.put("start_date", AppUtils.getText(txt_starttime));
                params.put("expire_date", AppUtils.getText(txt_end));
                params.put("patient_user_id", "" + patientid);
                params.put("filename", "" + imageString);

            } catch (JSONException e) {
                e.printStackTrace();
            }
            Log.e("UploadPrescription--->",params.toString());
            JsonParser jsonParser = new JsonParser();
            JsonObject object = (JsonObject) jsonParser.parse(params.toString());
          /*  MultipartBody.Part partbody1 = null;
            if (picturePath.length() > 0) {
                File file = new File(picturePath);
                RequestBody reqFile1 = RequestBody.create(MediaType.parse("image/*"), file);
                partbody1 = MultipartBody.Part.createFormData("filename", file.getName(), reqFile1);
            }
*/
            Call<UploadPrescription_Response> call;
            call = RetrofitRestClient_Encryption.getInstance().getuploadprescription(object);

            if (call == null) return;
            call.enqueue(new Callback<UploadPrescription_Response>() {
                @Override
                public void onResponse(@NonNull Call<UploadPrescription_Response> call, @NonNull Response<UploadPrescription_Response> response) {
                    hideProgressDialog();
                    UploadPrescription_Response updateProfileResponse;
                    if (response.isSuccessful()) {
                        updateProfileResponse = response.body();
                        if (Objects.requireNonNull(updateProfileResponse).getCode() == 200) {
                            Toast.makeText(UploadActivity.this, updateProfileResponse.getMessage(), Toast.LENGTH_SHORT).show();
                            startActivity(new Intent(UploadActivity.this, DashBoardActivity.class).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK));
                            finish();

                            AppUtils.finishFromLeftToRight(UploadActivity.this);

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
                public void onFailure(@NonNull Call<UploadPrescription_Response> call, @NonNull Throwable t) {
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
    @OnClick({R.id.img_choosepic, R.id.li_startdate, R.id.li_enddate, R.id.btn_submit, R.id.ivRight, R.id.ivBackArrow})
    public void onclick(View view) {
        switch (view.getId()) {
            case R.id.img_choosepic:
                selectImage();
                break;
            case R.id.li_startdate:
                DatePickerDialog datePickerDialog = new DatePickerDialog(UploadActivity.this,
                        new DatePickerDialog.OnDateSetListener() {
                            @Override
                            public void onDateSet(DatePicker datePicker, int year, int month, int day) {
                                SimpleDateFormat simpledateformat = new SimpleDateFormat("yyyy-MM-dd");
                                Calendar newDate = Calendar.getInstance();
                                newDate.set(year, month, day);
                                String selectedDate = simpledateformat.format(newDate.getTime());
                                txt_starttime.setText(selectedDate);
                            }
                        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));
                datePickerDialog.getDatePicker().setMinDate(calendar.getTimeInMillis());
                datePickerDialog.show();

                break;
            case R.id.li_enddate:
                datePickerDialog = new DatePickerDialog(UploadActivity.this,
                        new DatePickerDialog.OnDateSetListener() {
                            @Override
                            public void onDateSet(DatePicker datePicker, int year, int month, int day) {
                                SimpleDateFormat simpledateformat = new SimpleDateFormat("yyyy-MM-dd");
                                Calendar newDate = Calendar.getInstance();
                                newDate.set(year, month, day);
                                String selectedDate = simpledateformat.format(newDate.getTime());

                                txt_end.setText(selectedDate);
                            }
                        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));
                datePickerDialog.getDatePicker().setMinDate(calendar.getTimeInMillis());
                datePickerDialog.show();
                break;
            case R.id.btn_submit:
                if (validation())
                    uploadApi();
                break;
            case R.id.ivRight:
                dialog.show();
                break;
            case R.id.ivBackArrow:
                finish();
                break;
        }
    }

    private void datedifference() {
        date2 = null;
        try {
            date2 = new SimpleDateFormat("yyyy-MM-dd").parse(txt_end.getText().toString());
        } catch (ParseException e) {
            e.printStackTrace();
        }
        String sDate1 = txt_starttime.getText().toString();
        date1 = null;
        try {
            date1 = new SimpleDateFormat("yyyy-MM-dd").parse(sDate1);
        } catch (ParseException e) {
            e.printStackTrace();
        }
        System.out.println(sDate1 + "\t" + date1);

    }

    private boolean validation() {
        //set difference of date
        datedifference();
        if (TextUtils.isEmpty(picturePath)) {
            showSnackBar(getActivity(), getString(R.string.Pleaseuploadprescriptionimage));
            return false;
        } else if (TextUtils.isEmpty(AppUtils.getText(txt_starttime))) {
            showSnackBar(getActivity(), getString(R.string.please_enter_start_Date));
            return false;
        } else if (TextUtils.isEmpty(AppUtils.getText(txt_end))) {
            showSnackBar(getActivity(), getString(R.string.please_enter_end_Date));
            return false;
        } else if (isTimeAfter(date1, date2) == false) {
            showSnackBar(getActivity(), "Please enter start date less than  end date");
            return false;
        }
        return true;
    }

    boolean isTimeAfter(Date startTime, Date endTime) {
        if (endTime.before(startTime)) { //Same way you can check with after() method also.
            return false;
        } else if (endTime.equals(startTime)) {
            return false;
        } else {
            return true;
        }
    }

    private void selectImage() {
       /* if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            userChoosenTask = "Take Photo";
            callWrite();
        } else {
            CaptureImage();
        }*/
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
    /**
     * pick image from gallery
     */
    private void PickGalleryImage() {
        Intent i = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(i, PICK_IMAGE_REQUEST);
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

    /**
     * capture image from camera
     */
    private void CaptureImage() {
        cameraPhoto = new CameraPhoto(UploadActivity.this);
        try {
            startActivityForResult(cameraPhoto.takePhotoIntent(), PICK_CAMERA_REQUEST);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
     /*   if (requestCode == PICK_CAMERA_REQUEST && resultCode == RESULT_OK) {
            cameraPhoto.addToGallery();
            picturePath = cameraPhoto.getPhotoPath();
            picturePath = ImageCompression.compressImage(picturePath);
            Glide.with(Objects.requireNonNull(UploadActivity.this)).load(picturePath).into(img_choosepic);
        }*/
        if (requestCode == PICK_CAMERA_REQUEST && resultCode == RESULT_OK) {
            cameraPhoto.addToGallery();
            picturePath = cameraPhoto.getPhotoPath();
            picturePath = ImageCompression.compressImage(picturePath);
            Glide.with(Objects.requireNonNull(getActivity())).load(picturePath).into(img_choosepic);
        } else if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            Uri uri = data.getData();
            String[] projection = {MediaStore.Images.Media.DATA};
            Cursor cursor = Objects.requireNonNull(getActivity()).getContentResolver().query(uri, projection, null, null, null);
            Objects.requireNonNull(cursor).moveToFirst();
            int columnIndex = cursor.getColumnIndex(projection[0]);
            picturePath = cursor.getString(columnIndex); // returns null
            cursor.close();
            picturePath = ImageCompression.compressImage(picturePath);
            Glide.with(getActivity()).load(picturePath).into(img_choosepic);
        }
    }

}
