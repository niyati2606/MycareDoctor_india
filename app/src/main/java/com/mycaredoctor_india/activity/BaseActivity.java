package com.mycaredoctor_india.activity;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import androidx.annotation.Nullable;
import com.google.android.material.snackbar.Snackbar;
import androidx.core.content.ContextCompat;
import androidx.appcompat.app.AppCompatActivity;

import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.TextView;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.mycaredoctor_india.R;
import com.mycaredoctor_india.chat.FireBaseConstant;
import com.mycaredoctor_india.util.MySharedPreferences;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;


public class BaseActivity extends AppCompatActivity {
    private static final String TAG = "BaseActivity";
    public ProgressDialog progressDialog;
    DatabaseReference reference;
    long elapsedMinutes;
    boolean b;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    /**
     * compare time validation not less or equal
     **/
    public Boolean compare_time_start_and_end(String starttime, String endtime) {

        try {
            @SuppressLint("SimpleDateFormat")
            SimpleDateFormat sdf = new SimpleDateFormat("hh:mm a");
            Date inTime = sdf.parse(starttime);
            Date outTime = sdf.parse(endtime);
            if (isTimeAfter(inTime, outTime)) {
                b = true;
            } else {
                b = false;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (!b) {
            return false;
        }
        return true;
    }

    //istime after method
    boolean isTimeAfter(Date startTime, Date endTime) {
        if (endTime.before(startTime)) { //Same way you can check with after() method also.
            return false;
        } else if (endTime.equals(startTime)) {
            return false;
        } else {
            return true;
        }
    }

    /**
     * SIMPLE SNACKBAR
     */
    public void showSnackBar(Context context, String message) {
        ViewGroup view = (ViewGroup) ((ViewGroup) this.findViewById(android.R.id.content)).getChildAt(0);
        Snackbar snackbar = Snackbar.make(view, message, Snackbar.LENGTH_LONG).setActionTextColor(Color.WHITE);
        snackbar.setDuration(5000);
        ViewGroup viewGroup = (ViewGroup) snackbar.getView();
        viewGroup.setBackgroundColor(ContextCompat.getColor(context, R.color.white));
        View viewTv = snackbar.getView();
        TextView tv = viewTv.findViewById(com.google.android.material.R.id.snackbar_text);
        tv.setTextColor(ContextCompat.getColor(context, R.color.red));
        tv.setTextSize(18);
        tv.setMaxLines(5);
        snackbar.show();
    }

    /**
     * SIMPLE DIALOG PROGRESS
     */
    public void showProgressDialog(Context ctx) {
        try {
            progressDialog = ProgressDialog.show(ctx, "", getString(R.string.str_please_wait), true, false);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    //show dialog
    public void showProgressDialog(Context ctx, boolean canCancel) {
        progressDialog = ProgressDialog.show(ctx, "", getString(R.string.str_please_wait), true, canCancel);
    }

    //hicedialog
    public void hideProgressDialog() {
        try {
            if (progressDialog != null && progressDialog.isShowing()) {
                progressDialog.cancel();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    //update status
    private void status(String status) {
        reference = FirebaseDatabase.getInstance().getReference(FireBaseConstant.USERTABLE).child("DR" + MySharedPreferences.getMySharedPreferences().getDoctorID());
        HashMap<String, Object> hashMap = new HashMap<>();
        hashMap.put("status", status);
        reference.updateChildren(hashMap);
    }

    public Activity getActivity() {
        return this;
    }

    @Override
    public void onResume() {
        super.onResume();
        if (MySharedPreferences.getMySharedPreferences().isLogin()) {
            status("online");
        }

    }

    @Override
    protected void onPause() {
        super.onPause();
        if (MySharedPreferences.getMySharedPreferences().isLogin()) {
            status("offline");
        }
    }

    //logout
    public void logout() {
        MySharedPreferences mySharedPreferences = MySharedPreferences.getMySharedPreferences();
        mySharedPreferences.setLogin(false);
        String device_id = mySharedPreferences.getDeviceId();
        String login_id = mySharedPreferences.getUserLoginId();
        String password = mySharedPreferences.getPassword();
        boolean isRemember = mySharedPreferences.isRemember();
        Intent intent = new Intent(getActivity(), LoginActivity.class);
        mySharedPreferences.clearPreferences();
        mySharedPreferences.setDeviceId(device_id);
        mySharedPreferences.setPassword(password);
        mySharedPreferences.setRemember(isRemember);
        mySharedPreferences.setUserLoginId(login_id);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);

    }

    public class AppWebViewClients extends WebViewClient {
        @Override
        public boolean shouldOverrideUrlLoading(WebView view, String url) {
            // TODO Auto-generated method stub
            view.loadUrl(url);
        //    mainProgress.setVisibility(View.VISIBLE);
         showProgressDialog(getActivity());
            return true;
        }

        @Override
        public void onPageFinished(WebView view, String url) {
            // TODO Auto-generated method stub
            //   super.onPageFinished(view, url);
         //   mainProgress.setVisibility(View.GONE);
        hideProgressDialog();
        }
    }

}
