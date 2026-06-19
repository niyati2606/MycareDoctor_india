package com.mycaredoctor_india.activity;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;

import androidx.appcompat.widget.AppCompatImageView;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.mikhaellopez.circularimageview.CircularImageView;
import com.mycaredoctor_india.R;
import com.mycaredoctor_india.adaptor.MedicaldataAdapter;
import com.mycaredoctor_india.adaptor.SimpleHeaderAdapter;
import com.mycaredoctor_india.dialog.DoctorProfileDialog;
import com.mycaredoctor_india.dialog.TockenDialog;
import com.mycaredoctor_india.model.MedicalData;
import com.mycaredoctor_india.model.SurgicalModel;
import com.mycaredoctor_india.util.AppUtils;

import java.util.ArrayList;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;

public class PatientDetailActivity extends BaseActivity {
    @BindView(R.id.txt_header_title)
    AppCompatTextView txtHeaderTitle;
    @BindView(R.id.profile_image)
    CircularImageView profileImage;
    @BindView(R.id.img_edit_icon)
    ImageView imgEditIcon;
    @BindView(R.id.text_patient)
    TextView textPatient;
    @BindView(R.id.text_patient_value)
    TextView textPatientValue;
    @BindView(R.id.text_mobile)
    TextView textMobile;
    @BindView(R.id.txt_mobile_value)
    TextView txtMobileValue;
    @BindView(R.id.img_mobile)
    LinearLayout imgMobile;
    @BindView(R.id.text_email)
    TextView textEmail;
    @BindView(R.id.txt_email_value)
    TextView txtEmailValue;
    @BindView(R.id.img_email)
    LinearLayout imgEmail;
    TockenDialog dialog;
    String str_profile_pic = "", strMobile = "", strEmail = "", remark = "";
    //=========================================================================
    @BindView(R.id.text_sex)
    TextView textSex;
    @BindView(R.id.txt_sex_value)
    TextView txtSexValue;
    @BindView(R.id.recy_persional)
    RecyclerView recy_persional;
    @BindView(R.id.text_ethnicitytext)
    TextView textEthnicitytext;
    @BindView(R.id.text_ethnicity)
    AppCompatTextView textEthnicity;
    @BindView(R.id.txt_ethnicity_value)
    AppCompatTextView txtEthnicityValue;
    @BindView(R.id.text_insurancetext)
    TextView textInsurancetext;
    @BindView(R.id.text_insurance)
    TextView textInsurance;
    @BindView(R.id.txt_insurance_value)
    TextView txtInsuranceValue;
    @BindView(R.id.text_insurancetype)
    TextView textInsurancetype;
    @BindView(R.id.txt_insurancetype_value)
    TextView txtInsurancetypeValue;
    @BindView(R.id.text_insurancemember)
    TextView textInsurancemember;
    @BindView(R.id.txt_insurancemember_value)
    TextView txtInsurancememberValue;
    @BindView(R.id.text_bloodtypetext)
    TextView textBloodtypetext;
    @BindView(R.id.text_bloodtype)
    TextView textBloodtype;
    @BindView(R.id.txt_bloodtype_value)
    TextView txtBloodtypeValue;
    @BindView(R.id.text_allergiestext)
    TextView textAllergiestext;
    @BindView(R.id.text_allergies)
    TextView textAllergies;
    @BindView(R.id.txt_allergies_value)
    TextView txtAllergiesValue;
    @BindView(R.id.text_allergiesdseparate)
    TextView textAllergiesdseparate;
    @BindView(R.id.txt_allergiesseparate_value)
    TextView txtAllergiesseparateValue;
    @BindView(R.id.text_tobaccotext)
    TextView textTobaccotext;
    @BindView(R.id.text_tobacco)
    TextView textTobacco;
    @BindView(R.id.txt_tobacco_value)
    TextView txtTobaccoValue;
    @BindView(R.id.text_tobaccoones)
    TextView textTobaccoones;
    @BindView(R.id.txt_tobaccoones_value)
    TextView txtTobaccoonesValue;
    @BindView(R.id.text_tobaccouse)
    TextView textTobaccouse;
    @BindView(R.id.txt_tobaccouse_value)
    TextView txtTobaccouseValue;
    @BindView(R.id.text_alcoholtext)
    TextView textAlcoholtext;
    @BindView(R.id.text_alcohol)
    TextView textAlcohol;
    @BindView(R.id.txt_alcohol_value)
    TextView txtAlcoholValue;
    @BindView(R.id.text_alcoholdrink)
    TextView textAlcoholdrink;
    @BindView(R.id.txt_alcoholdrink_value)
    TextView txtAlcoholdrinkValue;
    @BindView(R.id.text_drugtext)
    TextView textDrugtext;
    @BindView(R.id.text_drug)
    TextView textDrug;
    @BindView(R.id.txt_drug_value)
    TextView txtDrugValue;
    @BindView(R.id.text_drugones)
    TextView textDrugones;
    @BindView(R.id.txt_drugone_value)
    TextView txtDrugoneValue;
    @BindView(R.id.text_druguse)
    TextView textDruguse;
    @BindView(R.id.txt_druguse_value)
    TextView txtDruguseValue;
    @BindView(R.id.text_medicathistext)
    TextView textMedicathistext;
    @BindView(R.id.text_medicathis)
    TextView textMedicathis;
    @BindView(R.id.txt_medicathis_value)
    TextView txtMedicathisValue;
    @BindView(R.id.text_medicalone)
    TextView textMedicalone;
    @BindView(R.id.txt_medicalone_value)
    TextView txtMedicaloneValue;
    @BindView(R.id.txt_persionalhistory)
    TextView txtPersionalhistory;
    @BindView(R.id.txt_persiional_history)
    TextView txtPersiionalHistory;
    @BindView(R.id.txt_personal)
    TextView txtpersonal;
    @BindView(R.id.txt_number_surgery)
    TextView txtNumberSurgery;
    @BindView(R.id.txt_surgery_date)
    TextView txtSurgeryDate;
    @BindView(R.id.txt_surgery_part)
    TextView txtSurgeryPart;
    @BindView(R.id.txt_surgury_reason)
    TextView txtSurguryReason;
    @BindView(R.id.tv_has_surgery)
    TextView tv_has_surgery;
    @BindView(R.id.txt_remark)
    TextView txt_remark;
    @BindView(R.id.li_remark)
    LinearLayout li_remark;


    SimpleHeaderAdapter simpleHeaderAdapter;
    MedicaldataAdapter medicaldataAdapter;
    @BindView(R.id.recycler_view)
    RecyclerView recyclerView;
    @BindView(R.id.recy_family)
    RecyclerView recy_family;

    private TextView tvPateintEmail;
    private int i, j;


    String stralcohal;

    String strTobaccoone = "", strDrugone, strFamilytype = "", strPersonalType = "", strSuguryPart = "", strpainName = "", strSurgicaldate = "", strSurguryReason = "";

    ArrayList<String> tobbacolist = new ArrayList<>();
    ArrayList<String> druglist = new ArrayList<>();
    ArrayList<MedicalData> medicallist = new ArrayList<>();
    // ArrayList<PatientList.PainHistory> painHstoryList = new ArrayList<>();
    ArrayList<SurgicalModel> surgicalModelArrayList = new ArrayList<>();

    ArrayList<MedicalData> personalList = new ArrayList<>();
    ArrayList<MedicalData> familyList = new ArrayList<>();
    ArrayList<MedicalData> diseasType = new ArrayList<>();
    ArrayList<MedicalData> diseasDate = new ArrayList<>();
    ArrayList<MedicalData> affected_body_part = new ArrayList<>();
    ArrayList<MedicalData> note = new ArrayList<>();
    ArrayList<String> al_persional = new ArrayList<>();
    ArrayList<String> al_family = new ArrayList<>();

    /* PatientList model = new PatientList() =;*/

    // PatientList model = new PatientList();

    DoctorProfileDialog doctorProfileDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_patient_detail);
        ButterKnife.bind(this);
        doctorProfileDialog = new DoctorProfileDialog(getActivity());
        initView();
    }

    //initialize
    private void initView() {

        txtEmailValue.setOnTouchListener(new View.OnTouchListener() {

            public boolean onTouch(View v, MotionEvent event) {
                if (txtEmailValue.hasFocus()) {
                    v.getParent().requestDisallowInterceptTouchEvent(true);
                    switch (event.getAction() & MotionEvent.ACTION_MASK){
                        case MotionEvent.ACTION_SCROLL:
                            v.getParent().requestDisallowInterceptTouchEvent(false);
                            return true;
                    }
                }
                return false;
            }
        });

        txtMobileValue.setOnTouchListener(new View.OnTouchListener() {

            public boolean onTouch(View v, MotionEvent event) {
                if (txtMobileValue.hasFocus()) {
                    v.getParent().requestDisallowInterceptTouchEvent(true);
                    switch (event.getAction() & MotionEvent.ACTION_MASK){
                        case MotionEvent.ACTION_SCROLL:
                            v.getParent().requestDisallowInterceptTouchEvent(false);
                            return true;
                    }
                }
                return false;
            }
        });

        dialog = new TockenDialog(this);
        Intent intent = getIntent();
        if (intent != null) {

            txtHeaderTitle.setText(intent.getStringExtra("NAME"));
            textPatientValue.setText(intent.getStringExtra("NAME"));
            strEmail = intent.getStringExtra("EMAIL");
            remark = intent.getStringExtra("Remark");

            strMobile = intent.getStringExtra("MOBILE");
            str_profile_pic = intent.getStringExtra("IMAGE");
            txtSexValue.setText(intent.getStringExtra("sex"));
            txtEthnicityValue.setText(intent.getStringExtra("ETHNICITY"));
            txtInsuranceValue.setText(intent.getStringExtra("INSURANCE"));
            txtInsurancetypeValue.setText(intent.getStringExtra("INSURANCE_TYPE"));
            txtInsurancememberValue.setText(intent.getStringExtra("INSURANCE_NUMBER"));
            txtBloodtypeValue.setText(intent.getStringExtra("BLOOD_TYPE"));
            txtTobaccoValue.setText(intent.getStringExtra("TOBBACO"));
            txtAlcoholValue.setText(intent.getStringExtra("ALCOHOL"));
            txtAllergiesValue.setText(intent.getStringExtra("ALERGY_FLAG"));
            txtDrugValue.setText(intent.getStringExtra("DRUG"));
            Bundle bundlemedical = intent.getBundleExtra("MEDICAL_LIST");
            Bundle bundletobacco = intent.getBundleExtra("Tobbacolist");
            Bundle bundledrug = intent.getBundleExtra("Druglist");
            if (remark != null) {
                if (!remark.equals(""))
                    txt_remark.setText(remark);
                else
                    li_remark.setVisibility(View.GONE);
            } else
                li_remark.setVisibility(View.GONE);
            if (txtAllergiesValue.getText().toString().equalsIgnoreCase("No"))
                txtAllergiesseparateValue.setText("N/A");
            else
                txtAllergiesseparateValue.setText(intent.getStringExtra("ALLERGIES"));
            if (txtAlcoholValue.getText().toString().equalsIgnoreCase("No"))
                txtAlcoholdrinkValue.setText("N/A");
            else
                txtAlcoholdrinkValue.setText(intent.getStringExtra("ALCOHOL_DURATION"));


            //      txtLevealPain.setText(i.getStringExtra("LEVEL_PAIN"));


            txtMedicathisValue.setText(intent.getStringExtra("MedicalFamilyDisease"));
            tv_has_surgery.setText(intent.getStringExtra("MedicalSurgeryDisease"));
            txtPersiionalHistory.setText(intent.getStringExtra("MedicalPersionalDisease"));
            medicallist = (ArrayList<MedicalData>) bundlemedical.getSerializable("MEDICAL_LIST");
            tobbacolist = (ArrayList<String>) bundletobacco.getSerializable("Tobbacolist");
            druglist = (ArrayList<String>) bundledrug.getSerializable("Druglist");
            //  painHstoryList = (ArrayList<PatientList.PainHistory>) b.getSerializable("PainHistorylist");


            //string buffer
            StringBuilder sb = new StringBuilder();
            for (int j = 0; j < tobbacolist.size(); j++) {
                sb.append(tobbacolist.get(j));
                sb.append(",");
                sb.append(" ");
            }

            StringBuilder sb_drug = new StringBuilder();
            for (int j = 0; j < druglist.size(); j++) {
                sb_drug.append(druglist.get(j));
                sb_drug.append(",");
                sb.append(" ");
            }

            /*StringBuilder sb_pain = new StringBuilder();
            for (int j = 0; j < painHstoryList.size(); j++) {
                sb_pain.append(painHstoryList.get(j));
                sb_pain.append(",");
                sb.append(" ");
            }
*/
            StringBuilder sb_family = new StringBuilder();
            StringBuilder sb_personal = new StringBuilder();
            StringBuilder sb_surgury = new StringBuilder();
            StringBuilder sb_DiseasDate = new StringBuilder();
            StringBuilder sb_AffectedPart = new StringBuilder();
            StringBuilder sb_Note = new StringBuilder();
            StringBuilder sb_PainCount = new StringBuilder();


            //tobbaco
            strTobaccoone = sb.toString();
            if (txtTobaccoValue.getText().toString().equalsIgnoreCase("No")) {
                txtTobaccoonesValue.setText("N/A");
                txtTobaccouseValue.setText("N/A");
            } else {
                txtTobaccoonesValue.setText(strTobaccoone);
                txtTobaccouseValue.setText(intent.getStringExtra("TOBACCO_DURATION"));
            }
            //drug
            strDrugone = String.valueOf(sb_drug);
            if (txtDrugValue.getText().toString().equalsIgnoreCase("No")) {
                txtDrugoneValue.setText("N/A");
                txtDruguseValue.setText("N/A");
            } else {
                txtDrugoneValue.setText(strDrugone);
                txtDruguseValue.setText(intent.getStringExtra("DRUG_DURATION"));
            }
            // Medical Data
            //   if(model.getMedicalData()!=null)
            SurgicalModel surgicalModel = new SurgicalModel();
            surgicalModel.setSurgicalDate("Date");
            surgicalModel.setSurgicalBody("Body Part");
            surgicalModel.setSurgicalReson("Reason");
            surgicalModel.setSurgicalPatient("");
            surgicalModelArrayList.add(surgicalModel);


            for (int i = 0; i < medicallist.size(); i++) {
                if (medicallist.get(i).getHistoryType().equals("Family")) {
                    al_family.add(medicallist.get(i).getDiseasType());
                }
                if (medicallist.get(i).getHistoryType().equals("Personal")) {
                    al_persional.add(medicallist.get(i).getDiseasType());
                }

                if (medicallist.get(i).getHistoryType().equals("Surgical")) {
                    sb_DiseasDate.append(medicallist.get(i).getDiseasDate());
                    sb_DiseasDate.append(",");
                    sb_DiseasDate.append(" ");
                    sb_AffectedPart.append(medicallist.get(i).getAffectedBodyPart());
                    sb_AffectedPart.append(",");
                    sb_AffectedPart.append(" ");
                    sb_Note.append(medicallist.get(i).getNote());
                    sb_Note.append(",");
                    sb_Note.append(" ");
                    sb_PainCount.append(medicallist.get(i).getPatient_habit_count());
                    sb_PainCount.append(",");
                    sb_PainCount.append(" ");
                    surgicalModel = new SurgicalModel();
                    surgicalModel.setSurgicalDate(medicallist.get(i).getDiseasDate());
                    surgicalModel.setSurgicalBody(medicallist.get(i).getAffectedBodyPart());
                    surgicalModel.setSurgicalReson(medicallist.get(i).getNote());
                    surgicalModel.setSurgicalPatient(medicallist.get(i).getPatient_habit_count());
                    surgicalModelArrayList.add(surgicalModel);
                }
            }


            if (surgicalModelArrayList.size() > 1) {
                recyclerView.setLayoutManager(new LinearLayoutManager(getActivity(), LinearLayoutManager.VERTICAL, false));
                recyclerView.setItemAnimator(new DefaultItemAnimator());
                simpleHeaderAdapter = new SimpleHeaderAdapter(getActivity(), surgicalModelArrayList);
                recyclerView.setAdapter(simpleHeaderAdapter);
            }

            strFamilytype = String.valueOf(sb_family);
            strPersonalType = String.valueOf(sb_personal);
            strSuguryPart = String.valueOf(sb_AffectedPart);
            strSurgicaldate = String.valueOf(sb_DiseasDate);
            strSurguryReason = String.valueOf(sb_Note);
            if (txtMedicathisValue.getText().toString().equalsIgnoreCase("No")) {
                txtpersonal.setVisibility(View.VISIBLE);
                txtMedicaloneValue.setText("N/A");
                recy_family.setVisibility(View.GONE);
            } else {
                txtMedicaloneValue.setVisibility(View.GONE);
                //   txtMedicaloneValue.setText(strFamilytype);
                recy_family.setVisibility(View.VISIBLE);
                if (al_family.size() > 1) {
                    recy_family.setLayoutManager(new GridLayoutManager(getActivity(), 2));
                    //  recyclerView.setItemAnimator(new DefaultItemAnimator());
                    medicaldataAdapter = new MedicaldataAdapter(getActivity(), al_family);
                    recy_family.setAdapter(medicaldataAdapter);
                }
            }
            if (txtPersiionalHistory.getText().toString().equalsIgnoreCase("No")) {
                txtpersonal.setVisibility(View.VISIBLE);
                txtpersonal.setText("N/A");
                recy_persional.setVisibility(View.GONE);

            } else {
                //  txtpersonal.setText(strPersonalType);
                txtpersonal.setVisibility(View.GONE);
                recy_persional.setVisibility(View.VISIBLE);
                if (al_persional.size() > 1) {
                    recy_persional.setLayoutManager(new GridLayoutManager(getActivity(), 2));
                    //  recyclerView.setItemAnimator(new DefaultItemAnimator());
                    medicaldataAdapter = new MedicaldataAdapter(getActivity(), al_persional);
                    recy_persional.setAdapter(medicaldataAdapter);
                }

            }

            //Pain
          /*  strpainName = String.valueOf(sb_pain);
            if (strpainName.equalsIgnoreCase(""))
                txtPainArea.setText("N/A");
            else
                txtPainArea.setText(strpainName);
            if (tv_has_surgery.getText().toString().equalsIgnoreCase("No")) {
                txtNumberSurgery.setText("N/A");
                txtSurgeryDate.setText("N/A");
                txtSurgeryPart.setText("N/A");
                txtSurguryReason.setText("N/A");
            } else {
                txtNumberSurgery.setText(bundle.getStringExtra("SURGURY_TIME"));
                txtSurgeryDate.setText(strSurgicaldate);
                txtSurgeryPart.setText(strSuguryPart);
                txtSurguryReason.setText(strSurguryReason);
            }*/

        }

        txtEmailValue.setText(strEmail);
        txtMobileValue.setText(strMobile);
        Glide.with(this)
                .load(str_profile_pic)
                .into(profileImage);
    }

    //click
    @OnClick({R.id.ivBackArrow, R.id.ivRight, R.id.img_edit_icon, R.id.img_email, R.id.img_mobile,R.id.profile_image})
    public void onViewClicked(View view) {
        switch (view.getId()) {
            case R.id.ivBackArrow:
                finish();
                AppUtils.finishFromLeftToRight(PatientDetailActivity.this);
                break;
            case R.id.ivRight:
                dialog.show();
                break;
            case R.id.profile_image:
                opendilaog(str_profile_pic);
                break;
            case R.id.img_email:
                Intent i = new Intent(Intent.ACTION_SENDTO);
                i.setData(Uri.parse("mailto:"));
                i.putExtra(Intent.EXTRA_EMAIL, new String[]{strEmail});
                i.putExtra(Intent.EXTRA_TEXT, "");
                try {
                    startActivity(Intent.createChooser(i, PatientDetailActivity.this.getString(R.string.txtWriteMailDialogTitle)));
                } catch (android.content.ActivityNotFoundException ex) {
                }
                break;
            case R.id.img_mobile:
                Intent intent = new Intent(Intent.ACTION_DIAL);
                intent.setData(Uri.parse("tel:" + strMobile));
                startActivity(intent);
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
