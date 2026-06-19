package com.mycaredoctor_india.activity;

import android.os.Build;
import androidx.annotation.RequiresApi;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.core.content.ContextCompat;
import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import androidx.appcompat.widget.AppCompatTextView;
import android.view.View;
import android.widget.ProgressBar;

import com.mycaredoctor_india.R;
import com.mycaredoctor_india.dialog.TockenDialog;
import com.mycaredoctor_india.fragment.HospitalFragment;
import com.mycaredoctor_india.fragment.IndividualFragment;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;

public class SelectIndividual_Hospital_Activity extends BaseActivity {
    @BindView(R.id.txt_header_title)
    AppCompatTextView txtHeaderTitle;
    TockenDialog dialog;
    @BindView(R.id.main_progress)
    ProgressBar mainProgress;
    @BindView(R.id.txt_individual)
    AppCompatTextView txt_individual;
    @BindView(R.id.txt_hospital)
    AppCompatTextView txt_hospital;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_select_individual__hospital_);
        ButterKnife.bind(this);
        initview();
    }

    private void initview() {
        dialog = new TockenDialog(this);
        txtHeaderTitle.setText(R.string.hospital);
        replaceFragment(new IndividualFragment());

    }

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
    @OnClick({R.id.ivBackArrow, R.id.ivRight, R.id.txt_hospital, R.id.txt_individual})
    public void onViewClicked(View view) {
        switch (view.getId()) {
            case R.id.ivBackArrow:
                finish();
                break;
            case R.id.ivRight:
                dialog.show();
                break;
            case R.id.txt_hospital:
                replaceFragment(new HospitalFragment());
                txt_individual.setBackground(ContextCompat.getDrawable(getActivity(), R.drawable.btn_left_side_rounded_corner_transparent));
                txt_hospital.setBackground(ContextCompat.getDrawable(getActivity(), R.drawable.btn_right_side_rounded_corner_blue));
                txt_hospital.setTextColor(getColor(R.color.white));
                txt_individual.setTextColor(getColor(R.color.black));
                break;
            case R.id.txt_individual:
                replaceFragment(new IndividualFragment());
                txt_hospital.setBackground(ContextCompat.getDrawable(getActivity(), R.drawable.btn_right_side_rounded_corner_transparent));
                txt_individual.setBackground(ContextCompat.getDrawable(getActivity(), R.drawable.btn_left_side_rounded_corner_blue));
                txt_individual.setTextColor(getColor(R.color.white));
                txt_hospital.setTextColor(getColor(R.color.black));
                break;

        }
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        finish();
    }
}