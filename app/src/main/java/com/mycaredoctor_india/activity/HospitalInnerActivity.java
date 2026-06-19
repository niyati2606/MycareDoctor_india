package com.mycaredoctor_india.activity;

import android.os.Bundle;
import androidx.appcompat.widget.AppCompatEditText;
import androidx.appcompat.widget.AppCompatTextView;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.Spinner;

import com.mycaredoctor_india.R;
import com.mycaredoctor_india.adaptor.CustomSpecialistAdapter;
import com.mycaredoctor_india.dialog.TockenDialog;
import com.mycaredoctor_india.util.AppUtils;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;

public class HospitalInnerActivity extends BaseActivity {

    @BindView(R.id.edtDisease)
    AppCompatEditText edtDisease;
    @BindView(R.id.btn_submit)
    Button btnSubmit;
    @BindView(R.id.spinner_specialist)
    Spinner spinnerSpecialist;
    String[] spinner_type = {"Mr.Doshi", "Mrs. Shah", "Mr.Doshi"};
    @BindView(R.id.txt_header_title)
    AppCompatTextView txtHeaderTitle;
    TockenDialog dialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hospital_inner);
        ButterKnife.bind(this);
        dialog = new TockenDialog(this);
        txtHeaderTitle.setText("Akshar Hospital");
        setSpecialistData();

    }
   //set data
    private void setSpecialistData() {
        CustomSpecialistAdapter customAdapter = new CustomSpecialistAdapter(getApplicationContext(), spinner_type);
        spinnerSpecialist.setAdapter(customAdapter);

        spinnerSpecialist.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

    }

//click
    @OnClick({R.id.ivBackArrow, R.id.ivRight,R.id.btn_submit})
    public void onViewClicked(View view) {
        switch (view.getId()) {
            case R.id.ivBackArrow:
                finish();
                AppUtils.finishFromLeftToRight(this);
                break;
            case R.id.ivRight:
                dialog.show();
                break;
          case R.id.btn_submit:
                break;
        }
    }
}
