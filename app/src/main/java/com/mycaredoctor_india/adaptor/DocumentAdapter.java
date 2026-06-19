package com.mycaredoctor_india.adaptor;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RelativeLayout;

import com.mycaredoctor_india.model.DocumentDataListResponse.DocumentDataList;
import com.mycaredoctor_india.R;

import java.util.ArrayList;

import butterknife.BindView;
import butterknife.ButterKnife;

public class DocumentAdapter extends RecyclerView.Adapter<DocumentAdapter.MyViewHolder> {

    Context context;
    ArrayList<DocumentDataList> list;
    private OnItemClickLister onItemClickLister = null;

    public DocumentAdapter(Context context, ArrayList<DocumentDataList> list) {
        this.context = context;
        this.list = list;
    }


    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        return new MyViewHolder(LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.item_document,
                viewGroup, false));
    }

    public void setOnItemClickLister(DocumentAdapter.OnItemClickLister onItemClickLister) {
        this.onItemClickLister = onItemClickLister;
    }

    public interface OnItemClickLister {
        void itemClicked(View view, int position);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int i) {

        holder.txtPdfName.setText(list.get(i).getTitle());


        holder.llItem.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent();
                intent.setDataAndType(Uri.parse(list.get(i).getFilename()), "application/pdf");
                Intent chooserIntent = Intent.createChooser(intent, "Open Report");
                context.startActivity(chooserIntent);
                //           AppUtils.startFromRightToLeft(getActivity());

            }
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public class MyViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {

        @BindView(R.id.txt_pdf_name)
        AppCompatTextView txtPdfName;
        @BindView(R.id.llItem)
        RelativeLayout llItem;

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
