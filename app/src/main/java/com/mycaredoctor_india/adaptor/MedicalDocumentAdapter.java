package com.mycaredoctor_india.adaptor;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.mycaredoctor_india.model.MedicalDocumentListResponse.DocumentListResponse;
import com.mycaredoctor_india.R;
import com.mycaredoctor_india.onclick_listener.OnVideoCall;

import java.util.ArrayList;

import butterknife.BindView;
import butterknife.ButterKnife;

public class MedicalDocumentAdapter extends RecyclerView.Adapter<MedicalDocumentAdapter.MyViewHolder> {

    Context context;
    ArrayList<DocumentListResponse.Datum> list;
    private OnItemClickLister onItemClickLister = null;
    private OnVideoCall deleteClick;

    public MedicalDocumentAdapter(Context context, ArrayList<DocumentListResponse.Datum> list, OnVideoCall deleteClick) {
        this.context = context;
        this.list = list;
        this.deleteClick = deleteClick;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        return new MyViewHolder(LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.item_document,
                viewGroup, false));
    }

    public void setOnItemClickLister(MedicalDocumentAdapter.OnItemClickLister onItemClickLister) {
        this.onItemClickLister = onItemClickLister;
    }

    public interface OnItemClickLister {
        void itemClicked(View view, int position);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int i) {

        holder.txtPdfName.setText(list.get(i).getFilename());
    }

    public void removeItem(int position) {
        deleteClick.onClick_VideoCall(position);
       /* list.remove(position);
        notifyItemRemoved(position);*/
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public class MyViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {

        @BindView(R.id.txt_pdf_name)
        AppCompatTextView txtPdfName;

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
