package com.mycaredoctor_india.activity;

import android.os.Build;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.core.content.ContextCompat;
import androidx.appcompat.widget.AppCompatEditText;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.appcompat.widget.AppCompatTextView;

import android.view.View;
import android.widget.ProgressBar;

import com.mycaredoctor_india.fragment.AllHospitalListFragment;
import com.mycaredoctor_india.fragment.RegisteredHospitalFragment;
import com.mycaredoctor_india.R;
import com.mycaredoctor_india.dialog.TockenDialog;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;

public class HospitalActivity extends BaseActivity {

    @BindView(R.id.txt_header_title)
    AppCompatTextView txtHeaderTitle;
    TockenDialog dialog;
    @BindView(R.id.main_progress)
    ProgressBar mainProgress;
    @BindView(R.id.txt_allhospital)
    AppCompatTextView txt_allhospital;
    @BindView(R.id.txt_registerhospital)
    AppCompatTextView txt_registerhospital;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hospital);
        ButterKnife.bind(this);
        initview();
    }

    //initialize
    private void initview() {
        dialog = new TockenDialog(this);
        txtHeaderTitle.setText(R.string.hospital);
        replaceFragment(new AllHospitalListFragment());
    }

    //replace fragment
    public void replaceFragment(Fragment fragment) {
        FragmentManager fragmentManager = getSupportFragmentManager();
        FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
        fragmentTransaction.replace(R.id.frame, fragment);
        fragmentTransaction.addToBackStack(fragment.toString());
        fragmentTransaction.setTransition(FragmentTransaction.TRANSIT_FRAGMENT_OPEN);
        fragmentTransaction.commit();
    }

    //click
    @RequiresApi(api = Build.VERSION_CODES.M)
    @OnClick({R.id.ivBackArrow, R.id.ivRight,R.id.txt_registerhospital,R.id.txt_allhospital})
    public void onViewClicked(View view) {
        switch (view.getId()) {
            case R.id.ivBackArrow:
                finish();
                break;
            case R.id.ivRight:
                dialog.show();
                break;
            case R.id.txt_registerhospital:
                replaceFragment(new RegisteredHospitalFragment());
                txt_allhospital.setBackground(ContextCompat.getDrawable(getActivity(), R.drawable.btn_left_side_rounded_corner_transparent));
                txt_registerhospital.setBackground(ContextCompat.getDrawable(getActivity(), R.drawable.btn_right_side_rounded_corner_blue));
                txt_registerhospital.setTextColor(getColor(R.color.white));
                txt_allhospital.setTextColor(getColor(R.color.black));
                break;
            case R.id.txt_allhospital:
                replaceFragment(new AllHospitalListFragment());
                txt_registerhospital.setBackground(ContextCompat.getDrawable(getActivity(), R.drawable.btn_right_side_rounded_corner_transparent));
                txt_allhospital.setBackground(ContextCompat.getDrawable(getActivity(), R.drawable.btn_left_side_rounded_corner_blue));
                txt_allhospital.setTextColor(getColor(R.color.white));
                txt_registerhospital.setTextColor(getColor(R.color.black));
                break;

        }
    }

    //back press
    @Override
    public void onBackPressed() {
        super.onBackPressed();
        finish();
    }
}
