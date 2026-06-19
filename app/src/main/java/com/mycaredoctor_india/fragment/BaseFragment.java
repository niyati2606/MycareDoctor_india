package com.mycaredoctor_india.fragment;

import android.annotation.SuppressLint;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import androidx.annotation.NonNull;
import com.google.android.material.snackbar.Snackbar;
import androidx.fragment.app.Fragment;
import androidx.core.content.ContextCompat;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.mycaredoctor_india.R;
import com.mycaredoctor_india.activity.LoginActivity;
import com.mycaredoctor_india.util.MySharedPreferences;

import java.text.SimpleDateFormat;
import java.util.Date;

public abstract class BaseFragment extends Fragment {

    private ProgressDialog progressDialog;
    boolean b;
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup parent, Bundle savedInstanseState) {
        View view = onCreateFragmentView(inflater, parent, savedInstanseState);
        return view;
    }

  /*  public void logout() {
        SharedPrefManager sharedPrefManager = SharedPrefManager.getInstance(getActivity());
        sharedPrefManager.getUser().setLogin(false);
        sharedPrefManager.getUser().getId();
        Intent i = new Intent(getActivity(), LoginActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(i);
        LoginManager.getInstance().logOut();
        getActivity().finish();

    }
*/
    public abstract View onCreateFragmentView(LayoutInflater inflater, ViewGroup parent, Bundle savedInstanceState);

    public  void showSnackBar(Context context, String message) {
        try {
            ViewGroup view = (ViewGroup) ((ViewGroup) getActivity().findViewById(android.R.id.content)).getChildAt(0);
            Snackbar snackbar = Snackbar.make(view, message, Snackbar.LENGTH_LONG).setActionTextColor(Color.WHITE);
            ViewGroup viewGroup = (ViewGroup) snackbar.getView();
            viewGroup.setBackgroundColor(ContextCompat.getColor(context, R.color.white));
            View viewTv = snackbar.getView();
            TextView tv = viewTv.findViewById(R.id.snackbar_text);
            tv.setTextColor(ContextCompat.getColor(context, R.color.red));
            tv.setMaxLines(5);
            tv.setTextSize(18);
            snackbar.show();
        } catch (Exception e) {
            e.printStackTrace();
        }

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
    public  void showSnackBars(Context context, String message) {
        try {
            ViewGroup view = (ViewGroup) ((ViewGroup) getActivity().findViewById(android.R.id.content)).getChildAt(0);
            Snackbar snackbar = Snackbar.make(view, message, Snackbar.LENGTH_LONG).setActionTextColor(Color.WHITE);
            ViewGroup viewGroup = (ViewGroup) snackbar.getView();
            viewGroup.setBackgroundColor(ContextCompat.getColor(context, R.color.white));
            View viewTv = snackbar.getView();
            TextView tv = viewTv.findViewById(R.id.snackbar_text);
            tv.setTextColor(ContextCompat.getColor(context, R.color.red));
            tv.setMaxLines(5);
            snackbar.show();
        } catch (Exception e) {
            e.printStackTrace();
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


    public void showProgressDialog(Context ctx) {
        try {
            progressDialog = ProgressDialog.show(ctx, "", getString(R.string.str_please_wait), true, false);
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    public void showProgressDialog(Context ctx, boolean canCancel) {
        try {
            progressDialog = ProgressDialog.show(ctx, "", getString(R.string.str_please_wait), true, canCancel);
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    public void hideProgressDialog() {
        try {
            if (progressDialog.isShowing() && progressDialog != null) {
                progressDialog.dismiss();
                progressDialog = null;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

    }
  }

