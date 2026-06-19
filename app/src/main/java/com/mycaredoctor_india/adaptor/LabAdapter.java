package com.mycaredoctor_india.adaptor;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import android.widget.RadioButton;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatCheckBox;
import androidx.appcompat.widget.AppCompatRadioButton;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.recyclerview.widget.RecyclerView;

import com.mycaredoctor_india.R;
import com.mycaredoctor_india.activity.LabActivity;
import com.mycaredoctor_india.model.LabResponse;
import com.mycaredoctor_india.model.PharmacylistResponse;
import com.mycaredoctor_india.onclick_listener.OnClickvalue;
import com.mycaredoctor_india.onclick_listener.SendListItem;

import java.util.ArrayList;

import butterknife.BindView;
import butterknife.ButterKnife;

public class LabAdapter extends RecyclerView.Adapter<LabAdapter.MyViewHolder> {

    private final ArrayList<LabResponse.Datum> list;
    private final OnClickvalue onClickvalue;
    Context context;
    ArrayList<Integer> SelectedSeatList = new ArrayList<>();
    private OnItemClickLister onItemClickLister = null;
    private RadioButton selectedRadioButton;

    public LabAdapter(Context context, ArrayList<LabResponse.Datum> list, OnClickvalue onClickvalue) {
        this.context = context;
        this.list=list;
        this.onClickvalue = onClickvalue;
    }

    public interface OnItemClickLister {
        void itemClicked(View view, int position);
    }

    public void setOnItemClickLister(LabAdapter.OnItemClickLister onItemClickLister) {
        this.onItemClickLister = onItemClickLister;
    }

    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {

        return new MyViewHolder(LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.item_lab,
                viewGroup, false));
    }

    @Override
    public void onBindViewHolder(@NonNull final MyViewHolder myViewHolder, final int position) {
        myViewHolder.txtPharmacyName.setText(list.get(position).getLaboratoryName());
        myViewHolder.txtPharmacyName.setSelected(true);
        myViewHolder.txt_address.setText(list.get(position).getAddress());
        RadioButton radioButton = myViewHolder.rb_select;
        selectedRadioButton = radioButton;

        selectedRadioButton.setChecked(list.get(position).isChecked());

        radioButton.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {

                // Set unchecked all other elements in the list, so to display only one selected radio button at a time
                for (LabResponse.Datum model : list) {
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


    public class MyViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {
        @BindView(R.id.txt_pharmacy_name)
        AppCompatTextView txtPharmacyName;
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

    @Override
    public int getItemViewType(int position) {
        return position;
    }
}

