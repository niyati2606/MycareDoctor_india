package com.mycaredoctor_india.adaptor;

import android.content.Context;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatEditText;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.recyclerview.widget.RecyclerView;

import com.mycaredoctor_india.R;
import com.mycaredoctor_india.model.MedicalDetails;
import com.mycaredoctor_india.onclick_listener.OnClickvalue;
import com.mycaredoctor_india.util.AppUtils;

import java.util.List;

public class Laboratory_PrescriptionAdapter extends RecyclerView.Adapter<Laboratory_PrescriptionAdapter.MyviewHolder> {

    private final OnClickvalue onClickvalue;
    List<MedicalDetails> medicallist;
    Context context;

    public Laboratory_PrescriptionAdapter(List<MedicalDetails> medicallist, Context context, OnClickvalue onClickvalue) {
        this.medicallist = medicallist;
        this.context = context;
        this.onClickvalue=onClickvalue;
    }

    @NonNull
    @Override
    public MyviewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        View itemView = LayoutInflater.from(viewGroup.getContext())
                .inflate(R.layout.item_lab_detail, viewGroup, false);
        return new MyviewHolder(itemView);
    }

    @Override
    public int getItemViewType(int position) {
        return position;
    }

    @Override
    public void onBindViewHolder(@NonNull final MyviewHolder myviewHolder, final int position) {
        myviewHolder.et_labtest.setText(medicallist.get(position).getName());
        myviewHolder.imag_remove.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onClickvalue.onclick(position,"");
            }
        });
        if (position == 0)
            myviewHolder.imag_remove.setVisibility(View.GONE);

        myviewHolder.et_labtest.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                medicallist.get(position).setName(AppUtils.getText(myviewHolder.et_labtest));
            }
        });

    }

    @Override
    public int getItemCount() {
        return medicallist.size();
    }

    public class MyviewHolder extends RecyclerView.ViewHolder {
        AppCompatEditText et_labtest;
        AppCompatImageView imag_remove;

        public MyviewHolder(@NonNull View itemView) {
            super(itemView);
            et_labtest = itemView.findViewById(R.id.et_labtest);
            imag_remove = itemView.findViewById(R.id.imag_remove);
        }
    }
}

