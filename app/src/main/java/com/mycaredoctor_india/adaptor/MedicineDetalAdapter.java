package com.mycaredoctor_india.adaptor;

import android.app.DatePickerDialog;
import android.content.Context;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.DatePicker;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatEditText;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.recyclerview.widget.RecyclerView;

import com.mycaredoctor_india.R;
import com.mycaredoctor_india.model.MedicalDetails;
import com.mycaredoctor_india.onclick_listener.OnClickvalue;
import com.mycaredoctor_india.util.AppUtils;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class MedicineDetalAdapter extends RecyclerView.Adapter<MedicineDetalAdapter.MyviewHolder> {

    private final OnClickvalue onClickvalue;
    List<MedicalDetails> medicallist;
    Context context;

    public MedicineDetalAdapter(List<MedicalDetails> medicallist, Context context, OnClickvalue onClickvalue) {
        this.medicallist = medicallist;
        this.context = context;
        this.onClickvalue=onClickvalue;
    }

    @NonNull
    @Override
    public MyviewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        View itemView = LayoutInflater.from(viewGroup.getContext())
                .inflate(R.layout.item_medical_detail, viewGroup, false);
        return new MyviewHolder(itemView);
    }

    @Override
    public int getItemViewType(int position) {
        return position;
    }

    @Override
    public void onBindViewHolder(@NonNull final MyviewHolder myviewHolder, final int position) {
        myviewHolder.et_medicinename.setText(medicallist.get(position).getName());
        myviewHolder.et_morning.setText(medicallist.get(position).getMorning());
        myviewHolder.et_afternoon.setText(medicallist.get(position).getAfternoon());
        myviewHolder.et_eve.setText(medicallist.get(position).getEvening());
        myviewHolder.et_totaldays.setText(medicallist.get(position).getTotaldays());

        myviewHolder.imag_remove.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onClickvalue.onclick(position,"");
            }
        });
        if (position == 0)
            myviewHolder.imag_remove.setVisibility(View.GONE);

        myviewHolder.et_medicinename.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                medicallist.get(position).setName(AppUtils.getText(myviewHolder.et_medicinename));
            }
        });

        myviewHolder.et_morning.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void afterTextChanged(Editable editable) {
                medicallist.get(position).setMorning(AppUtils.getText(myviewHolder.et_morning));

            }
        });
        myviewHolder.et_afternoon.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void afterTextChanged(Editable editable) {
                medicallist.get(position).setAfternoon(AppUtils.getText(myviewHolder.et_afternoon));

            }
        });

        myviewHolder.et_eve.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void afterTextChanged(Editable editable) {
                medicallist.get(position).setEvening(AppUtils.getText(myviewHolder.et_eve));

            }
        });
        myviewHolder.et_totaldays.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void afterTextChanged(Editable editable) {
                medicallist.get(position).setTotaldays(AppUtils.getText(myviewHolder.et_totaldays));

            }
        });
    }

    @Override
    public int getItemCount() {
        return medicallist.size();
    }

    public class MyviewHolder extends RecyclerView.ViewHolder {
        AppCompatEditText et_medicinename, et_morning, et_afternoon, et_eve, et_totaldays;
        AppCompatImageView imag_remove;

        public MyviewHolder(@NonNull View itemView) {
            super(itemView);
            et_medicinename = itemView.findViewById(R.id.et_medicinename);
            et_morning = itemView.findViewById(R.id.et_morning);
            et_afternoon = itemView.findViewById(R.id.et_afternoon);
            et_eve = itemView.findViewById(R.id.et_eve);
            et_totaldays = itemView.findViewById(R.id.et_totaldays);
            imag_remove = itemView.findViewById(R.id.imag_remove);
        }
    }
}
