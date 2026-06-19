package com.mycaredoctor_india.adaptor;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.appcompat.widget.AppCompatRadioButton;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RadioButton;

import com.bumptech.glide.Glide;
import com.mycaredoctor_india.R;
import com.mycaredoctor_india.activity.LabActivity;
import com.mycaredoctor_india.activity.PharmacyActivity;
import com.mycaredoctor_india.fragment.PatientFragment;
import com.mycaredoctor_india.model.PatientResponse;
import com.mycaredoctor_india.util.MySharedPreferences;

import java.util.ArrayList;

import butterknife.BindView;
import butterknife.ButterKnife;

public class PatientAdapter extends RecyclerView.Adapter<PatientAdapter.MyViewHolder> {

    Context context;
    ArrayList<PatientResponse.Datum> list;
    private MyHospitalAdapter.OnItemClickLister onItemClickLister = null;
    private RadioButton selectedRadioButton;
    PatientFragment patientFragment;

    public PatientAdapter(Context context, ArrayList<PatientResponse.Datum> list, PatientFragment patientFragment) {
        this.context = context;
        this.list = list;
        this.patientFragment = patientFragment;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        return new MyViewHolder(LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.item_patient,
                viewGroup, false));
    }

    public void setOnItemClickLister(MyHospitalAdapter.OnItemClickLister onItemClickLister) {
        this.onItemClickLister = onItemClickLister;
    }

    public interface OnItemClickLister {
        void itemClicked(View view, int position);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int i) {

        holder.txtHospitalName.setText(list.get(i).getName());
        holder.txtAddress.setText(list.get(i).getAddress());
        Glide.with(context)
                .load(MySharedPreferences.getMySharedPreferences().getUserProfilePic())
                .into(holder.img_patient);
        if (list.get(i).getFlag().equalsIgnoreCase("N")) {
            holder.bt_laboratory.setVisibility(View.VISIBLE);
            holder.bt_pharmacy.setVisibility(View.VISIBLE);
        } else {
            holder.bt_laboratory.setVisibility(View.GONE);
            holder.bt_pharmacy.setVisibility(View.GONE);

        }
        holder.img_patient.setOnTouchListener(new View.OnTouchListener() {

            @Override
            public boolean onTouch(View v, MotionEvent event) {
                patientFragment.opendilaog(MySharedPreferences.getMySharedPreferences().getUserProfilePic());
                return true;
            }
        });
        holder.bt_pharmacy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                context.startActivity(new Intent(context, PharmacyActivity.class).putExtra("PATIENTID", list.get(i).getPatientId()));
            }
        });
        holder.bt_laboratory.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                context.startActivity(new Intent(context, LabActivity.class).putExtra("PATIENTID", list.get(i).getPatientId()));
            }
        });


    }


    @Override
    public int getItemCount() {
        return list.size();
    }

    public class MyViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {

        @BindView(R.id.txt_hospital_name)
        AppCompatTextView txtHospitalName;
        @BindView(R.id.txt_address)
        AppCompatTextView txtAddress;
        @BindView(R.id.img_patient)
        AppCompatImageView img_patient;
        @BindView(R.id.bt_laboratory)
        AppCompatButton bt_laboratory;
        @BindView(R.id.bt_pharmacy)
        AppCompatButton bt_pharmacy;


        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            ButterKnife.bind(this, itemView);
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


