package com.mycaredoctor_india.adaptor;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.mycaredoctor_india.model.PatientFolderListResponse.PatientFolderListResponse;
import com.mycaredoctor_india.R;

import java.util.ArrayList;

import butterknife.BindView;
import butterknife.ButterKnife;

public class PatientFolderAdapter extends RecyclerView.Adapter<PatientFolderAdapter.MyViewHolder> {

    Context context;
    ArrayList<PatientFolderListResponse.Datum> list;

    private OnItemClickLister onItemClickLister = null;

    public PatientFolderAdapter(Context context, ArrayList<PatientFolderListResponse.Datum> list) {
        this.context = context;
        this.list = list;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        return new MyViewHolder(LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.item_patient_document_folder,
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

        holder.txtNotes.setText(list.get(i).getDocumentType());


    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public class MyViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {
        @BindView(R.id.img_notes)
        AppCompatImageView imgNotes;
        @BindView(R.id.txt_notes)
        AppCompatTextView txtNotes;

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
