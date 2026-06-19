package com.mycaredoctor_india.adaptor;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;

import com.mycaredoctor_india.model.PrescripationDataResponse.CategoryList;
import com.mycaredoctor_india.model.PrescripationDataResponse.PrescripationDateModel;
import com.mycaredoctor_india.R;

import java.util.List;

import butterknife.BindView;
import butterknife.ButterKnife;

public class PrescriptionDateDetailAdapter extends RecyclerView.Adapter<PrescriptionDateDetailAdapter.MyViewHolder> {

    Context context;
    List<PrescripationDateModel.Datum> history_list;
    boolean clicked = false;
    List<CategoryList> categoryList;


    public PrescriptionDateDetailAdapter(Context context, List<PrescripationDateModel.Datum> history_list) {

        this.context = context;
        this.history_list = history_list;

    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int viewType) {
        View itemView = LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.row_prescripation, viewGroup, false);
        return new MyViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int i) {

        PrescripationDateModel.Datum historyResponse = history_list.get(i);
        holder.txtDate.setText(historyResponse.getDate());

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
                    history_list.get(i).getCategory();
                    holder.rcvPrescripationData.setLayoutManager(new LinearLayoutManager(context));
                    holder.prescripationDataAdapter = new PrescripationDataAdapter(context, history_list.get(i).getCategory());
                    holder.rcvPrescripationData.setAdapter(holder.prescripationDataAdapter);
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
                    history_list.get(i).getCategory();
                    holder.rcvPrescripationData.setLayoutManager(new LinearLayoutManager(context));
                    holder.prescripationDataAdapter = new PrescripationDataAdapter(context, history_list.get(i).getCategory());
                    holder.rcvPrescripationData.setAdapter(holder.prescripationDataAdapter);
                    holder.imgPlus.setVisibility(View.GONE);
                    holder.imgRemove.setVisibility(View.VISIBLE);
                    holder.rcvPrescripationData.setVisibility(View.VISIBLE);

                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return history_list.size();
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {

        @BindView(R.id.txt_date)
        AppCompatTextView txtDate;
        @BindView(R.id.img_plus)
        AppCompatImageView imgPlus;
        @BindView(R.id.img_remove)
        AppCompatImageView imgRemove;
        @BindView(R.id.layout_date)
        LinearLayout layoutDate;
        @BindView(R.id.rcv_prescripation_data)
        RecyclerView rcvPrescripationData;
        @BindView(R.id.row)
        RelativeLayout row;
        PrescripationDataAdapter prescripationDataAdapter;


        public MyViewHolder(@NonNull View itemView) {
            super(itemView);

            ButterKnife.bind(this, itemView);
        }
    }
}
