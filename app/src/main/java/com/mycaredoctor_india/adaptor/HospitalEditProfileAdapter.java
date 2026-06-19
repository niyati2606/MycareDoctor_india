package com.mycaredoctor_india.adaptor;


import android.content.Context;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.TextView;

import com.mycaredoctor_india.model.HospitalResponse.HospitalList;
import com.mycaredoctor_india.model.ProfileHospitalResponse;
import com.mycaredoctor_india.R;

import java.util.ArrayList;
import java.util.List;

import butterknife.BindView;
import butterknife.ButterKnife;

public class HospitalEditProfileAdapter extends RecyclerView.Adapter<HospitalEditProfileAdapter.MyViewHolder> {


    private Context context;
    private List<HospitalList> list;
    private List<ProfileHospitalResponse> selectedlist;
    private List<Integer> select;


    public HospitalEditProfileAdapter(Context context, ArrayList<HospitalList> list, List<ProfileHospitalResponse> selectedlist) {
        this.context = context;
        this.list = list;
        this.selectedlist = selectedlist;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        return new MyViewHolder(LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.item_hospital_spinner, viewGroup, false));
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {
        HospitalList hospitalList = list.get(position);
        holder.txtHospitalName.setText(hospitalList.getHospitalName());


        holder.checkbox.setTag(position);

        for (int i = 0; i < selectedlist.size(); i++) {
            if (selectedlist.get(i).getHospitalName().equals(hospitalList.getHospitalName())) {
               // if (selectedlist.get(i).isSelected()) {
                    hospitalList.setSelected(true);
               // }
            }
        }

        if (hospitalList.isSelected()) {
            holder.checkbox.setChecked(true);
        } else {
            holder.checkbox.setChecked(false);
        }

        holder.checkbox.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                hospitalList.setSelected(isChecked);
            }
        });
    }


    @Override
    public int getItemCount() {
        return list.size();
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {

        @BindView(R.id.txt_hospital_name)
        TextView txtHospitalName;
        @BindView(R.id.checkbox)
        CheckBox checkbox;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            ButterKnife.bind(this, itemView);
        }
    }

    @Override
    public int getItemViewType(int position) {
        return position;
    }
}


