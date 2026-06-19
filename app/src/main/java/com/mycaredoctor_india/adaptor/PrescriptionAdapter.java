package com.mycaredoctor_india.adaptor;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.appcompat.widget.AppCompatTextView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RelativeLayout;

import com.mycaredoctor_india.model.PrescriptionListResponse.PrescriptionList;
import com.mycaredoctor_india.R;
import com.mycaredoctor_india.pagination.BaseRecyclerAdapter;
import com.mycaredoctor_india.pagination.LoadMoreRecyclerAdapter;

import java.util.ArrayList;

import butterknife.BindView;
import butterknife.ButterKnife;

public class PrescriptionAdapter extends LoadMoreRecyclerAdapter<PrescriptionAdapter.MyViewHolder, PrescriptionList> {

    Context context;
    //  ArrayList<PrescriptionList> list;
    private OnItemClickLister onItemClickLister = null;

    public PrescriptionAdapter(Context context, ArrayList<PrescriptionList> list) {
        super(list);
        this.context = context;

    }


    public void setOnItemClickLister(OnItemClickLister onItemClickLister) {
        this.onItemClickLister = onItemClickLister;
    }

    @Override
    public MyViewHolder onCreateHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.row_prescripation, parent, false);
        return new MyViewHolder(view);
    }

    @Override
    public void onBindHolder(MyViewHolder holder, int position) {

        PrescriptionList prescriptionList =getList().get(position);
        holder.txtPrescriptionName.setText(prescriptionList.getPatientname());
        // holder.txtPrescriptionName.setText(prescriptionList.getDrugName());
        holder.txtPatientName.setText(prescriptionList.getStartDate());
        holder.txtExpiryDate.setText(prescriptionList.getExpireDate());

      /*  if (prescriptionList.getStatus().equalsIgnoreCase("Redeem")) {

            holder.txtStatus.setBackground(context.getResources().getDrawable(R.drawable.btn_rounded_coner_green));
            holder.txtStatus.setText(prescriptionList.getStatus());

        } else if (prescriptionList.getStatus().equalsIgnoreCase("Not Redeem")) {

            holder.txtStatus.setBackground(context.getResources().getDrawable(R.drawable.btn_rounded_coner_yellow));
            holder.txtStatus.setText(prescriptionList.getStatus());

        } else if (prescriptionList.getStatus().equalsIgnoreCase("Expired")) {

            holder.txtStatus.setBackground(context.getResources().getDrawable(R.drawable.btn_rounded_coner_red));
            holder.txtStatus.setText(prescriptionList.getStatus());
        }*/
    }

    @Override
    public int getItemViewType(int position) {
        return super.getItemViewType(position);
    }


    public interface OnItemClickLister {
        void itemClicked(View view, int position);
    }

  /*  @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int i) {

        holder.txtPrescriptionName.setText(list.get(i).getDrugName());
        holder.txtPatientName.setText(list.get(i).getPatientname());
        holder.txtExpiryDate.setText(list.get(i).getExpireDate());

        if (list.get(i).getStatus().equals("Redeemed")) {

            holder.txtStatus.setBackground(context.getResources().getDrawable(R.drawable.btn_rounded_coner_yellow));
            holder.txtStatus.setText(list.get(i).getStatus());

        } else if (list.get(i).getStatus().equals("Not Redeemed")) {

            holder.txtStatus.setBackground(context.getResources().getDrawable(R.drawable.btn_rounded_coner_green));
            holder.txtStatus.setText(list.get(i).getStatus());

        } else if (list.get(i).getStatus().equals("Expired")) {

            holder.txtStatus.setBackground(context.getResources().getDrawable(R.drawable.btn_rounded_coner_red));
            holder.txtStatus.setText(list.get(i).getStatus());
        }
    }

    @Override
    public int getItemCount() {
        return list.size();
    }*/

    public class MyViewHolder extends BaseRecyclerAdapter<MyViewHolder, PrescriptionList>.ViewHolder implements View.OnClickListener {
        @BindView(R.id.img_Pharmacy)
        AppCompatImageView imgPharmacy;
        @BindView(R.id.txt_Prescription_name)
        AppCompatTextView txtPrescriptionName;
        @BindView(R.id.txt_patient_name)
        AppCompatTextView txtPatientName;
        @BindView(R.id.txt_expiry_date)
        AppCompatTextView txtExpiryDate;
        @BindView(R.id.txt_status)
        AppCompatTextView txtStatus;
        @BindView(R.id.row)
        RelativeLayout row;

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
