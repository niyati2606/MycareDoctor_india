package com.mycaredoctor_india.adaptor;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatCheckBox;
import androidx.appcompat.widget.AppCompatRadioButton;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import android.widget.RadioButton;
import android.widget.Toast;

import com.mycaredoctor_india.R;
import com.mycaredoctor_india.model.MyHospitalResponse.MyHospitalList;
import com.mycaredoctor_india.model.PharmacyResponse.PharmacyList;
import com.mycaredoctor_india.model.PharmacylistResponse;
import com.mycaredoctor_india.onclick_listener.OnClickvalue;
import com.mycaredoctor_india.onclick_listener.SendListItem;

import java.util.ArrayList;

import butterknife.BindView;
import butterknife.ButterKnife;

public class PharmacyAdapter extends RecyclerView.Adapter<PharmacyAdapter.MyViewHolder> {
    private final OnClickvalue onClickvalue;

    private final ArrayList<PharmacylistResponse.Datum> list;
    Context context;
    private OnItemClickLister onItemClickLister = null;
    private RadioButton selectedRadioButton;

    public PharmacyAdapter(Context context, ArrayList<PharmacylistResponse.Datum> list, OnClickvalue onClickvalue) {
        this.context = context;
        this.list = list;
        this.onClickvalue = onClickvalue;
    }

    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        return new MyViewHolder(LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.item_pharmacy_list,
                viewGroup, false));
    }


    @Override
    public void onBindViewHolder(@NonNull final MyViewHolder myViewHolder, final int position) {
        myViewHolder.txt_pharmacy_name.setText(list.get(position).getPharmacyName());
        myViewHolder.txt_pharmacy_name.setSelected(true);

        myViewHolder.txt_address.setText(list.get(position).getAddress());
        RadioButton radioButton = myViewHolder.rb_select;
        selectedRadioButton = radioButton;
        selectedRadioButton.setChecked(list.get(position).isChecked());

        radioButton.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {

                // Set unchecked all other elements in the list, so to display only one selected radio button at a time
                for (PharmacylistResponse.Datum model : list) {
                    model.setChecked(false);
                   selectedRadioButton.setChecked(false);
                    // MySharedPreferences.getMySharedPreferences().clearPreferences();
                }
                notifyDataSetChanged();
                // Set "checked" the model associated to the clicked radio button
                list.get(position).setChecked(true);

                // If current view (RadioButton) differs from previous selected radio button, then uncheck selectedRadioButton
                if (null != selectedRadioButton && !v.equals(selectedRadioButton))
                    selectedRadioButton.setChecked(false);

                // Replace the previous selected radio button with the current (clicked) one, and "check" it
                selectedRadioButton = (RadioButton) v;
                selectedRadioButton.setChecked(true);
                //   path = list.get(i).getFilepath();
                onClickvalue.onclick(position, "Select Pharmacy");

            }

        });

    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    @Override
    public int getItemViewType(int position) {
        return position;
    }

    public interface OnItemClickLister {
        void itemClicked(View view, int position);
    }

    public void setOnItemClickLister(PharmacyAdapter.OnItemClickLister onItemClickLister) {
        this.onItemClickLister = onItemClickLister;
    }


    public class MyViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {
        @BindView(R.id.txt_pharmacy_name)
        AppCompatTextView txt_pharmacy_name;
        @BindView(R.id.txt_address)
        AppCompatTextView txt_address;
        @BindView(R.id.rb_select)
        AppCompatRadioButton rb_select;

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
