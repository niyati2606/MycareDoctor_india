package com.mycaredoctor_india.adaptor;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.mycaredoctor_india.model.DocumentDataListResponse.DocumentDataList;
import com.mycaredoctor_india.model.DocumentDataListResponse.DocumentListModel;
import com.mycaredoctor_india.R;

import java.util.ArrayList;
import java.util.List;

import butterknife.BindView;
import butterknife.ButterKnife;

public class DocumentDateAdapter extends RecyclerView.Adapter<DocumentDateAdapter.MyViewHolder> {

    Context context;
    List<DocumentListModel.Datum> data;
    boolean clicked = false;

    public DocumentDateAdapter(Context context, List<DocumentListModel.Datum> history_list) {

        this.context = context;
        this.data = history_list;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int viewType) {
        View itemView = LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.row_prescripation, viewGroup, false);
        return new MyViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int i) {

        DocumentListModel.Datum documentlist = data.get(i);
        holder.txtDate.setText(documentlist.getDate());

        holder.layoutDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (clicked) {
                    clicked = false;
                    holder.rcvPrescripationData.setVisibility(View.GONE);
                    holder.imgPlus.setVisibility(View.VISIBLE);
                    holder.imgRemove.setVisibility(View.GONE);

                } else {
                    clicked = true;
                    data.get(i).getCategory();
                    holder.rcvPrescripationData.setLayoutManager(new LinearLayoutManager(context));
                    holder.documentAdapter = new DocumentAdapter(context, (ArrayList<DocumentDataList>) data.get(i).getCategory());
                    holder.rcvPrescripationData.setAdapter(holder.documentAdapter);
                    holder.imgPlus.setVisibility(View.GONE);
                    holder.imgRemove.setVisibility(View.VISIBLE);
                    holder.rcvPrescripationData.setVisibility(View.VISIBLE);

                }
            }
        });
        holder.imgPlus.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (clicked) {
                    clicked = false;
                    holder.rcvPrescripationData.setVisibility(View.GONE);
                    holder.imgPlus.setVisibility(View.VISIBLE);
                    holder.imgRemove.setVisibility(View.GONE);

                } else {
                    clicked = true;
                    data.get(i).getCategory();
                    holder.rcvPrescripationData.setLayoutManager(new LinearLayoutManager(context));
                    holder.documentAdapter = new DocumentAdapter(context, (ArrayList<DocumentDataList>) data.get(i).getCategory());
                    holder.rcvPrescripationData.setAdapter(holder.documentAdapter);
                    holder.imgPlus.setVisibility(View.GONE);
                    holder.imgRemove.setVisibility(View.VISIBLE);
                    holder.rcvPrescripationData.setVisibility(View.VISIBLE);

                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return data.size();
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {

        @BindView(R.id.txt_date)
        TextView txtDate;
        @BindView(R.id.img_plus)
        ImageView imgPlus;
        @BindView(R.id.img_remove)
        ImageView imgRemove;
        @BindView(R.id.layout_date)
        LinearLayout layoutDate;
        @BindView(R.id.rcv_prescripation_data)
        RecyclerView rcvPrescripationData;
        @BindView(R.id.row)
        RelativeLayout row;
        DocumentAdapter documentAdapter;


        public MyViewHolder(@NonNull View itemView) {
            super(itemView);

            ButterKnife.bind(this, itemView);
        }
    }
}
