package com.mycaredoctor_india.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.widget.AppCompatTextView;

import com.bumptech.glide.Glide;
import com.mikhaellopez.circularimageview.CircularImageView;
import com.mycaredoctor_india.R;
import com.mycaredoctor_india.dialog.DoctorProfileDialog;
import com.mycaredoctor_india.dialog.TockenDialog;
import com.mycaredoctor_india.util.AppUtils;
import com.mycaredoctor_india.util.MySharedPreferences;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;

public class HospitalDetalisActivity extends BaseActivity {
    @BindView(R.id.txt_header_title)
    AppCompatTextView txtHeaderTitle;
    @BindView(R.id.text_patient_value)
    AppCompatTextView text_patient_value;
    @BindView(R.id.txt_email_value)
    AppCompatTextView txt_email_value;
    @BindView(R.id.text_patient)
    AppCompatTextView text_patient;
    @BindView(R.id.text_mobile)
    AppCompatTextView text_mobile;
    @BindView(R.id.text_email)
    AppCompatTextView text_email;
    @BindView(R.id.txt_mobile_value)
    AppCompatTextView txt_mobile_value;
    @BindView(R.id.txt_country_value)
    AppCompatTextView txt_country_value;
    @BindView(R.id.txt_state_value)
    AppCompatTextView txt_state_value;
    @BindView(R.id.txt_city_value)
    AppCompatTextView txt_city_value;
    TockenDialog dialog;
    String Email = "", Mobile = "", profile_pic = "", Name = "", City = "", Country = "", State = "", address = "", fragmentname = "";
    @BindView(R.id.text_address)
    TextView textAddress;
    @BindView(R.id.address)
    TextView tvaddress;
    @BindView(R.id.profile_image)
    CircularImageView profileImage;
    DoctorProfileDialog doctorProfileDialog;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hospital_detalis);
        ButterKnife.bind(this);
        dialog = new TockenDialog(this);
        doctorProfileDialog= new DoctorProfileDialog(getActivity());
        try {
            Intent intent = getIntent();
            if (intent != null) {
                fragmentname = intent.getStringExtra("fragment");
                txtHeaderTitle.setText(fragmentname + " " + getString(R.string.detalis));
                text_patient.setText(fragmentname + " " + getString(R.string.Name));
                text_mobile.setText(fragmentname + " " + getString(R.string.Mobile));
                text_email.setText(fragmentname + " " + getString(R.string.Email));
                textAddress.setText(fragmentname + " " + getString(R.string.address));

                Email = intent.getStringExtra("EMAIL");
                Mobile = intent.getStringExtra("MOBILE");
                profile_pic = intent.getStringExtra("IMAGE");
                Name = intent.getStringExtra("Name");
                Country = intent.getStringExtra("Country");
                State = intent.getStringExtra("State");
                City = intent.getStringExtra("City");
                address = intent.getStringExtra("Address");

                /*set data*/
                text_patient_value.setText(Name);
                txt_email_value.setText(Email);
                txt_mobile_value.setText(Mobile);
                txt_country_value.setText(Country);
                txt_state_value.setText(State);
                txt_city_value.setText(City);
                tvaddress.setText(address);
                Glide.with(getActivity()).load(profile_pic).into(profileImage);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    @OnClick({R.id.ivBackArrow, R.id.ivRight,R.id.profile_image})
    public void onViewClicked(View view) {
        switch (view.getId()) {
            case R.id.ivBackArrow:
                finish();
                AppUtils.finishFromLeftToRight(HospitalDetalisActivity.this);
                break;
            case R.id.ivRight:
                dialog.show();
                break;
            case R.id.profile_image:
                opendilaog(profile_pic);
                break;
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