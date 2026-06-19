package com.mycaredoctor_india.adaptor;

import android.annotation.SuppressLint;
import android.content.Context;
import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.mycaredoctor_india.R;
import com.mycaredoctor_india.model.MyHospitalResponse.MyHospitalList;
import com.mycaredoctor_india.onclick_listener.OnClickvalue;

import java.util.ArrayList;

import butterknife.BindView;
import butterknife.ButterKnife;

public class AllHospitalAdapter extends RecyclerView.Adapter<AllHospitalAdapter.MyViewHolder> {

    private final OnClickvalue onClickvalue;
    Context context;
    ArrayList<MyHospitalList> list;
    private AllHospitalAdapter.OnItemClickLister onItemClickLister = null;

    public AllHospitalAdapter(Context context, ArrayList<MyHospitalList> list, OnClickvalue onClickvalue) {
        this.context = context;
        this.list = list;
        this.onClickvalue = onClickvalue;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        return new MyViewHolder(LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.item_allhospital,
                viewGroup, false));
    }

    public void setOnItemClickLister(OnItemClickLister onItemClickLister) {
        this.onItemClickLister = onItemClickLister;
    }

    public interface OnItemClickLister {
        void itemClicked(View view, int position);
    }

    @SuppressLint("RecyclerView")
    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int i) {

        MyHospitalList hospitalList = list.get(i);
        holder.txtHospitalName.setText(hospitalList.getHospitalName());
        holder.txtHospitalName.setSelected(true);
        holder.txtAddress.setText(hospitalList.getHospitalAddress());
        if (hospitalList.getFlagselect().equalsIgnoreCase("Y"))
            holder.iv_plus.setVisibility(View.GONE);
        holder.iv_plus.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onClickvalue.onclick(i, "send request");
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
        @BindView(R.id.iv_plus)
        AppCompatImageView iv_plus;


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
