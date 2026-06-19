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
import android.widget.LinearLayout;

import com.mycaredoctor_india.model.NoteListResponse.NoteList;
import com.mycaredoctor_india.R;
import com.mycaredoctor_india.onclick_listener.OnRadioBtnSelect;

import java.util.ArrayList;

import butterknife.BindView;
import butterknife.ButterKnife;

public class PatientNoteAdapter extends RecyclerView.Adapter<PatientNoteAdapter.MyViewHolder> {

    Context context;
    ArrayList<NoteList> list;
    private OnRadioBtnSelect btnSelect;
    String getIntent;

    public PatientNoteAdapter(Context context, ArrayList<NoteList> list,OnRadioBtnSelect btnSelect, String getIntent) {
        this.context = context;
        this.list = list;
        this.btnSelect = btnSelect;
        this.getIntent = getIntent;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        return new MyViewHolder(LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.item_patient_note,
                viewGroup, false));
    }
    @SuppressLint("RecyclerView")
    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, final int i) {

        holder.txtNote.setText(list.get(i).getComment());

        if (getIntent.equalsIgnoreCase("SELECT_PATIENT")) {
            holder.btnEditNote.setVisibility(View.VISIBLE);
            if (list.get(i).getEditable().equals("Y")){
                holder.btnEditNote.setVisibility(View.VISIBLE);
            }else if (list.get(i).getEditable().equals("N")){
                holder.btnEditNote.setVisibility(View.GONE);
            }
        }

        holder.btnEditNote.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                btnSelect.onClick_Radio(i);
            }
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {

        @BindView(R.id.img_note)
        AppCompatImageView imgNote;
        @BindView(R.id.txt_note)
        AppCompatTextView txtNote;
        @BindView(R.id.btn_edit_note)
        AppCompatTextView btnEditNote;
        @BindView(R.id.row)
        LinearLayout row;


        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            ButterKnife.bind(this,itemView);

            if (getIntent.equalsIgnoreCase("SELECT_PATIENT")) {
                btnEditNote.setVisibility(View.VISIBLE);
            } else if (getIntent.equalsIgnoreCase("SELECT_DOCTOR")) {
                btnEditNote.setVisibility(View.GONE);
            }

        }

    }
}
