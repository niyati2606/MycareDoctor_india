package com.mycaredoctor_india.adaptor;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatTextView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RadioButton;
import android.widget.RelativeLayout;

import com.bumptech.glide.Glide;
import com.mikhaellopez.circularimageview.CircularImageView;
import com.mycaredoctor_india.activity.PatientHospitalActivity;
import com.mycaredoctor_india.model.PatientHospital_Resonse;
import com.mycaredoctor_india.R;
import com.mycaredoctor_india.pagination.BaseRecyclerAdapter;
import com.mycaredoctor_india.pagination.LoadMoreRecyclerAdapter;

import java.util.ArrayList;

import butterknife.BindView;
import butterknife.ButterKnife;

public class PatientHospitalAdaptor extends LoadMoreRecyclerAdapter<PatientHospitalAdaptor.MyViewHolder, PatientHospital_Resonse.Datum> {

    Context context;
    private OnItemClickLister onItemClickLister = null;
    PatientHospitalActivity patientHospitalActivity;

    public PatientHospitalAdaptor(Context context, ArrayList<PatientHospital_Resonse.Datum> list,PatientHospitalActivity patientHospitalActivity) {
        super(list);
        this.context = context;
        this.patientHospitalActivity=patientHospitalActivity;

    }

    @Override
    public MyViewHolder onCreateHolder(ViewGroup parent, int viewType) {
        return new MyViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_select_patient,
                parent, false));
    }

    @Override
    public void onBindHolder(MyViewHolder holder, int position) {
        PatientHospital_Resonse.Datum patientList = getList().get(position);
        holder.txtPatientName.setText(patientList.getName());
        holder.txtPatientPhoneNo.setText(patientList.getMobile());
        Glide.with(context)
                .load(patientList.getImage())
                .into(holder.imgPatient);

        holder.imgPatient.setOnTouchListener((v, event) -> {
            patientHospitalActivity.opendilaog(patientList.getImage());
            return true;
        });
    }

    @Override
    public int getItemViewType(int position) {
        return super.getItemViewType(position);
    }

    public void setOnItemClickLister(OnItemClickLister onItemClickLister) {
        this.onItemClickLister = onItemClickLister;
    }

    public interface OnItemClickLister {
        void itemClicked(View view, int position);
    }

    public class MyViewHolder extends BaseRecyclerAdapter<PatientHospitalAdaptor.MyViewHolder, PatientHospital_Resonse.Datum>.ViewHolder implements View.OnClickListener {

        @BindView(R.id.img_Patient)
        CircularImageView imgPatient;
        @BindView(R.id.radioBtn)
        RadioButton radioBtn;
        @BindView(R.id.txt_patient_name)
        AppCompatTextView txtPatientName;
        @BindView(R.id.txt_patient_phone_no)
        AppCompatTextView txtPatientPhoneNo;
        @BindView(R.id.row)
        RelativeLayout row;


        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            ButterKnife.bind(this, itemView);

            radioBtn.setVisibility(View.GONE);
            itemView.setOnClickListener(this);
        }

        @Override
        public void onClick(View v) {
            if (onItemClickLister != null) {
                onItemClickLister.itemClicked(v, getAdapterPosition());
            }
        }
    }
}

