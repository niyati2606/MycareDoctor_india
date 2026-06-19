package com.mycaredoctor_india.adaptor;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RadioButton;

import com.mycaredoctor_india.R;
import com.mycaredoctor_india.fragment.LaboratoryFragment;
import com.mycaredoctor_india.model.LaboratoryDictionaryResponse;
import com.mycaredoctor_india.onclick_listener.OnClickvalue;
import com.mycaredoctor_india.onclick_listener.OnRadioBtnSelect;


import java.util.ArrayList;

import butterknife.BindView;
import butterknife.ButterKnife;

public class LaboratoryDictionaryAdaptore extends RecyclerView.Adapter<LaboratoryDictionaryAdaptore.MyViewHolder> {

    private final OnClickvalue onClickvalue;
    Context context;
    ArrayList<LaboratoryDictionaryResponse.Datum> list;
    private LaboratoryDictionaryAdaptore.OnItemClickLister onItemClickLister = null;

    public LaboratoryDictionaryAdaptore(Context context, ArrayList<LaboratoryDictionaryResponse.Datum> list, OnClickvalue onClickvalue) {
        this.context = context;
        this.list = list;
        this.onClickvalue = onClickvalue;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        return new MyViewHolder(LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.item_laboratory,
                viewGroup, false));
    }


    public void setOnItemClickLister(OnItemClickLister onItemClickLister) {
        this.onItemClickLister = onItemClickLister;
    }


    public interface OnItemClickLister {
        void itemClicked(View view, int position);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int i) {

        holder.txtHospitalName.setText(list.get(i).getLaboratoriesName());
        holder.txtHospitalName.setSelected(true);
        holder.txtAddress.setText(list.get(i).getLaboratoriesAddress());
        if (list.get(i).getFlageprescription().equalsIgnoreCase("Y")) {
            holder.iv_plus.setImageResource(R.drawable.minus);
        } else {
            holder.iv_plus.setImageResource(R.drawable.plus);
        }
        holder.iv_plus.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (list.get(i).getFlageprescription().equalsIgnoreCase("Y"))
                    onClickvalue.onclick(i, "remove");
                else
                    onClickvalue.onclick(i, "add");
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
        @BindView(R.id.iv_plus)
        AppCompatImageView iv_plus;
        @BindView(R.id.ivminus)
        AppCompatImageView ivminus;


        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            itemView.setOnClickListener(this);
            ButterKnife.bind(this, itemView);
        }

        @Override
        public void onClick(View v) {
            if (onItemClickLister != null) {
                onItemClickLister.itemClicked(v, getAdapterPosition());
            }
        }
    }
}



