package com.mycaredoctor_india.activity;

import android.Manifest;
import android.accounts.AuthenticatorException;
import android.accounts.NetworkErrorException;
import android.annotation.SuppressLint;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.media.MediaScannerConnection;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.Settings;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.core.content.FileProvider;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.appcompat.widget.AppCompatTextView;

import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.target.SimpleTarget;
import com.bumptech.glide.request.transition.Transition;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mycaredoctor_india.BuildConfig;
import com.mycaredoctor_india.R;
import com.mycaredoctor_india.dialog.TockenDialog;
import com.mycaredoctor_india.model.QRCode;
import com.mycaredoctor_india.model.TermsResponse;
import com.mycaredoctor_india.retrofit.RetrofitRestClient;
import com.mycaredoctor_india.retrofit.RetrofitRestClient_Encryption;
import com.mycaredoctor_india.util.AppUtils;
import com.mycaredoctor_india.util.MySharedPreferences;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedOutputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.SocketTimeoutException;
import java.util.HashMap;
import java.util.Objects;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ScannerActivity extends BaseActivity {
    @BindView(R.id.btn_shareqrcode)
    Button btn_shareqrcode;
    @BindView(R.id.btn_sendbutton)
    Button btn_sendbutton;
    @BindView(R.id.txt_header_title)
    AppCompatTextView txtHeaderTitle;
    @BindView(R.id.imgqrcode)
    AppCompatImageView imgqrcode;
    TockenDialog dialog;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_scanner);
        ButterKnife.bind(this);
        txtHeaderTitle.setText(R.string.myqrcode);
        dialog = new TockenDialog(this);
        generateQRCode();

    }

    private void generateQRCode() {
        if (AppUtils.isConnectedToInternet(getActivity())) {
            showProgressDialog(ScannerActivity.this);
            JSONObject params = new JSONObject();
            try {
                params.put("user_id", ""+MySharedPreferences.getMySharedPreferences().getDoctorID()).toString();
                params.put("user_device_id", ""+MySharedPreferences.getMySharedPreferences().getDeviceId());
                params.put("access_token", ""+MySharedPreferences.getMySharedPreferences().getAccessToken());
            } catch (JSONException e) {
                e.printStackTrace();
            }
            Log.e("QR Code --->", params.toString());

            JsonParser jsonParser = new JsonParser();
            JsonObject object = (JsonObject) jsonParser.parse(params.toString());

            Call<QRCode> call;
            call = RetrofitRestClient_Encryption.getInstance().getQRCode(object);
            if (call == null) return;

            call.enqueue(new Callback<QRCode>() {
                @Override
                public void onResponse(@NonNull Call<QRCode> call, @NonNull Response<QRCode> response) {
                    hideProgressDialog();
                    QRCode qrCode;
                    if (response.isSuccessful()) {
                        qrCode = response.body();
                        if (Objects.requireNonNull(qrCode).getCode() == 200) {
                          //  Toast.makeText(ScannerActivity.this, termsResponse.getMessage(), Toast.LENGTH_SHORT).show();
						  MySharedPreferences.getMySharedPreferences().setQrCodeImage(qrCode.getData().getQrcodeimage());
                            imgqrcode.setVisibility(View.VISIBLE);
                            Glide.with(getActivity())
                                    .load(qrCode.getData().getQrcodeimage())
                                    .into(imgqrcode);
                        } else if (Objects.requireNonNull(qrCode).getCode() == 999) {
                            Toast.makeText(getActivity(), getResources().getString(R.string.unauthorize_attempt), Toast.LENGTH_LONG).show();
                            logout();
                        } else {
                            showSnackBar(getActivity(), qrCode.getMessage());
                        }

                    } else {
                        showSnackBar(getActivity(), response.message());
                    }
                }

                @Override
                public void onFailure(@NonNull Call<QRCode> call, @NonNull Throwable t) {
                    hideProgressDialog();
                    getMethodFailure(t);
                }
            });

        } else {
            showSnackBar(getActivity(), getString(R.string.please_check_your_network));
        }
    }

    //click
    @OnClick({R.id.btn_shareqrcode, R.id.ivRight, R.id.btn_sendbutton, R.id.ivBackArrow})
    public void onViewClicked(View view) {
        switch (view.getId()) {
            case R.id.btn_shareqrcode:
                if (hasPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE)) {
                    saveImage();
                } else {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        requestPerm(new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, 101, "Storage");
                    }
                }
                break;

            case R.id.ivRight:
                dialog.show();
                break;
            case R.id.btn_sendbutton:
                mailsendapi();
                break;
            case R.id.ivBackArrow:
                finish();
                AppUtils.finishFromLeftToRight(ScannerActivity.this);

                break;
        }
    }
    /*
     * for Terms and Conditions & Privacy Policy Api
     * */
    private void mailsendapi() {
        if (AppUtils.isConnectedToInternet(getActivity())) {
            showProgressDialog(ScannerActivity.this);
            JSONObject params = new JSONObject();
            try {
                params.put("email", MySharedPreferences.getMySharedPreferences().getEmail());
            } catch (JSONException e) {
                e.printStackTrace();
            }
            Log.e("email --->", params.toString());

            JsonParser jsonParser = new JsonParser();
            JsonObject object = (JsonObject) jsonParser.parse(params.toString());

            Call<TermsResponse> call;
            call = RetrofitRestClient_Encryption.getInstance().getscanmail(object);
            if (call == null) return;

            call.enqueue(new Callback<TermsResponse>() {
                @Override
                public void onResponse(@NonNull Call<TermsResponse> call, @NonNull Response<TermsResponse> response) {
                    hideProgressDialog();
                    TermsResponse termsResponse;
                    if (response.isSuccessful()) {
                        termsResponse = response.body();
                        if (Objects.requireNonNull(termsResponse).getCode() == 200) {
                            Toast.makeText(ScannerActivity.this, termsResponse.getMessage(), Toast.LENGTH_SHORT).show();
                        } else if (Objects.requireNonNull(termsResponse).getCode() == 999) {
                            Toast.makeText(getActivity(), getResources().getString(R.string.unauthorize_attempt), Toast.LENGTH_LONG).show();
                            logout();
                        } else {
                            showSnackBar(getActivity(), termsResponse.getMessage());
                        }

                    } else {
                        showSnackBar(getActivity(), response.message());
                    }
                }

                @Override
                public void onFailure(@NonNull Call<TermsResponse> call, @NonNull Throwable t) {
                    hideProgressDialog();
                    getMethodFailure(t);
                }
            });

        } else {
            showSnackBar(getActivity(), getString(R.string.please_check_your_network));
        }
    }
    //validation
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

    private void saveImage() {
        Glide.with(this).asBitmap().load(MySharedPreferences.getMySharedPreferences().getQrCodeImage())
                .into(new SimpleTarget<Bitmap>() {
                    @Override
                    public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                        downloadImage(resource);
                    }

                    @Override
                    public void onLoadCleared(@Nullable Drawable placeholder) {

                    }
                });
    }

    @SuppressLint("StaticFieldLeak")
    private void downloadImage(Bitmap resource) {
        new AsyncTask<Void, Void, Void>() {
            @Override
            protected void onPreExecute() {
                super.onPreExecute();
            }

            @Override
            protected Void doInBackground(Void... params) {
                byte[] byteArray = null;
                try {
                    ByteArrayOutputStream stream = new ByteArrayOutputStream();
                    resource.compress(Bitmap.CompressFormat.PNG, 100, stream);
                    byteArray = stream.toByteArray();
                    resource.recycle();
                } catch (Exception e) {
                    e.printStackTrace();
                }

                File sdcard = Environment.getExternalStorageDirectory();
                File file = new File(sdcard + "/.MycareDoctor/" +"DR"+MySharedPreferences.getMySharedPreferences().getDoctorID()+ "QRIMAGE" + ".jpg");
                File dir = file.getParentFile();

                if (!file.exists()) {
                    try {
                        if (!Objects.requireNonNull(dir).mkdirs() && (!dir.exists() || !dir.isDirectory())) {
                            throw new IOException("Cannot ensure parent directory for file " + file);
                        }
                        BufferedOutputStream s = new BufferedOutputStream(new FileOutputStream(file));
                        s.write(Objects.requireNonNull(byteArray));
                        s.flush();
                        s.close();
                    } catch (IOException e) {
                        e.printStackTrace();
                    }

                    MediaScannerConnection.scanFile(ScannerActivity.this, new String[]{file.getPath()}, null,
                            (path, uri) -> {
                            });
                }
                return null;
            }

            @Override
            protected void onPostExecute(Void aVoid) {
                super.onPostExecute(aVoid);
                File sdcard = Environment.getExternalStorageDirectory();
                File file = new File(sdcard + "/.MycareDoctor/" +"DR"+MySharedPreferences.getMySharedPreferences().getDoctorID()+ "QRIMAGE" + ".jpg");

                String text = "Scan QR code and send request for connection to doctor";

                Intent shareIntent = new Intent();
                shareIntent.setAction(Intent.ACTION_SEND);
                shareIntent.putExtra(Intent.EXTRA_TEXT, text);
                shareIntent.putExtra(Intent.EXTRA_STREAM, FileProvider.getUriForFile(ScannerActivity.this, BuildConfig.APPLICATION_ID + ".provider", file));
                shareIntent.setType("image/*");
                shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                startActivity(Intent.createChooser(shareIntent, getString(R.string.share_qrcode_via)));
            }
        }.execute();
    }


    @RequiresApi(api = Build.VERSION_CODES.M)
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 101) {
            if (grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                saveImage();
            } else {
                if (!shouldShowRequestPermissionRationale(permissions[0])) {
                    //never ask again deny
                    new AlertDialog.Builder(this).setTitle("Permission")
                            .setMessage(getString(R.string.rationale_call))
                            .setPositiveButton("GO TO SETTINGS", (dialogInterface, i) -> {
                                Intent intent = new Intent();
                                intent.setAction(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                                Uri uri = Uri.fromParts("package", getPackageName(), null);
                                intent.setData(uri);
                                startActivity(intent);
                            })
                            .setNegativeButton("CANCEL", (dialogInterface, i) -> dialogInterface.dismiss()).show();
                    /*Toast.makeText(this, "Never ask again", Toast.LENGTH_SHORT).show();*/
                } else {
                    //Simple deny
                    /*Toast.makeText(this, "Deny", Toast.LENGTH_SHORT).show();*/
                    // /*requestPerm(permissions,requestCode);*/
                }
            }
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
    }

    @RequiresApi(api = Build.VERSION_CODES.M)
    private void requestPerm(final String[] permissions, final int requestCode, String mainPermissionName) {
        boolean showRationale = isShowRationale(permissions);
        if (showRationale) {
            new AlertDialog.Builder(this).setTitle("Permission")
                    .setMessage(getString(R.string.permission_message_settings))
                    .setPositiveButton("Allow", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialogInterface, int i) {
                            requestPermissions(permissions, requestCode);
                        }
                    })
                    .setNegativeButton("Deny", (dialogInterface, i) -> dialogInterface.dismiss()).show();
            //Own Dialog show for permission
            // /*Yes - requestPermission()*/
            // /*no- not anything*/
        } else {
            requestPermissions(permissions, requestCode);
        }
    }

    @RequiresApi(api = Build.VERSION_CODES.M)
    private boolean isShowRationale(String[] permissions) {
        boolean showRationale = false;
        for (String permission : permissions) {
            if (shouldShowRequestPermissionRationale(permission)) {
                showRationale = true;
                break;
            }
        }
        return showRationale;
    }

    private boolean hasPermission(String permission) {
        if (Build.VERSION.SDK_INT > 23) {
            return checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED;
        }
        return true;
    }

}