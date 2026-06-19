package com.mycaredoctor_india.adaptor;

import android.annotation.SuppressLint;
import android.content.Context;
import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatRadioButton;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RadioButton;

import com.mycaredoctor_india.R;
import com.mycaredoctor_india.model.MyHospitalResponse.MyHospitalList;
import com.mycaredoctor_india.onclick_listener.OnClickvalue;
import com.mycaredoctor_india.util.MySharedPreferences;

import java.util.ArrayList;

import butterknife.BindView;
import butterknife.ButterKnife;

public class Hospitallistadapter extends RecyclerView.Adapter<Hospitallistadapter.MyViewHolder> {

    private final OnClickvalue onClickvalue;
    Context context;
    ArrayList<MyHospitalList> list;
    private MyHospitalAdapter.OnItemClickLister onItemClickLister = null;
    private RadioButton selectedRadioButton;
    public int flag = 1;

    public Hospitallistadapter(Context context, ArrayList<MyHospitalList> list, OnClickvalue onClickvalue) {
        this.context = context;
        this.list = list;
        this.onClickvalue = onClickvalue;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        return new MyViewHolder(LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.item_hospitallist,
                viewGroup, false));
    }

    public void setOnItemClickLister(MyHospitalAdapter.OnItemClickLister onItemClickLister) {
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
        holder.txtAddress.setText(hospitalList.getHospitalAddress());
        RadioButton radioButton = holder.rb_hospital;
        selectedRadioButton = radioButton;

        if (flag == 1) {
            if (MySharedPreferences.getMySharedPreferences().getHospitalId().equalsIgnoreCase(list.get(i).getId())) {
                list.get(i).setChecked(true);
                flag = 0;
            }
        }
        selectedRadioButton.setChecked(list.get(i).isChecked());
        radioButton.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {

                // Set unchecked all other elements in the list, so to display only one selected radio button at a time
                for (MyHospitalList model : list) {
                    model.setChecked(false);
                    selectedRadioButton.setChecked(false);
                    // MySharedPreferences.getMySharedPreferences().clearPreferences();
                }
                notifyDataSetChanged();
                // Set "checked" the model associated to the clicked radio button
                list.get(i).setChecked(true);

                // If current view (RadioButton) differs from previous selected radio button, then uncheck selectedRadioButton
                if (null != selectedRadioButton && !v.equals(selectedRadioButton))
                    selectedRadioButton.setChecked(false);

                // Replace the previous selected radio button with the current (clicked) one, and "check" it
                selectedRadioButton = (RadioButton) v;
                selectedRadioButton.setChecked(true);
                //   path = list.get(i).getFilepath();
                onClickvalue.onclick(i, "Select Hospital");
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
        @BindView(R.id.rb_hospital)
        AppCompatRadioButton rb_hospital;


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

