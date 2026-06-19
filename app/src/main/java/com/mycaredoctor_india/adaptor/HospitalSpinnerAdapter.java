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
import com.mycaredoctor_india.R;

import java.util.ArrayList;
import java.util.List;

import butterknife.BindView;
import butterknife.ButterKnife;

public class HospitalSpinnerAdapter extends RecyclerView.Adapter<HospitalSpinnerAdapter.MyViewHolder> {


    private Context context;
    private List<HospitalList> list;


    public HospitalSpinnerAdapter(Context context, ArrayList<HospitalList> list) {
        this.context = context;
        this.list = list;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        return new MyViewHolder(LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.item_hospital_spinner,
                viewGroup, false));
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, final int i) {
        holder.txtHospitalName.setText(list.get(i).getHospitalName());
        holder.checkbox.setChecked(list.get(i).isSelected());

        holder.checkbox.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {

                list.get(i).setSelected(isChecked);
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


