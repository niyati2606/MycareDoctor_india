package com.mycaredoctor_india.adaptor;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatTextView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;


import com.mycaredoctor_india.model.AppointmentListResponse.AppointmentList;
import com.mycaredoctor_india.R;
import com.mycaredoctor_india.pagination.BaseRecyclerAdapter;
import com.mycaredoctor_india.pagination.LoadMoreRecyclerAdapter;

import java.util.ArrayList;

import butterknife.BindView;
import butterknife.ButterKnife;
public class ScheduleListAdapterPagination extends LoadMoreRecyclerAdapter<ScheduleListAdapterPagination.MyViewHolder,AppointmentList> {

    Context context;
    ArrayList<AppointmentList> list;
    private OnItemClickLister onItemClickLister = null;


    public ScheduleListAdapterPagination(Context context, ArrayList<AppointmentList> list) {
        super(list);
        this.context = context;

    }

    public interface OnItemClickLister {
        void itemClicked(View view, int position);
    }

    public void setOnItemClickLister(ScheduleListAdapterPagination.OnItemClickLister onItemClickLister) {
        this.onItemClickLister = onItemClickLister;
    }

   /* public MyViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {

        return new MyViewHolder(LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.item_schedule_list,
                viewGroup, false));
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int i) {
        holder.txtPatientName.setText(list.get(i).getPatientName());
        holder.txtAddress.setText(list.get(i).getPatientAddress());
        holder.txtTime.setText(list.get(i).getAppointmentTime());

        if (list.get(i).getStatus().equals("Approved")){
            holder.btnConfirmed.setVisibility(View.VISIBLE);
            holder.btnPending.setVisibility(View.GONE);
        }else if (list.get(i).getStatus().equals("Pending")){
            holder.btnPending.setVisibility(View.VISIBLE);
            holder.btnConfirmed.setVisibility(View.GONE);
        }
    }*/

    @Override
    public MyViewHolder onCreateHolder(ViewGroup parent, int viewType) {
        return new MyViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_schedule_list,
                parent, false));
    }


    @Override
    public int getItemViewType(int position) {
        return super.getItemViewType(position);
    }


    @Override
    public void onBindHolder(MyViewHolder holder, int position) {

        AppointmentList appointmentList = getList().get(position);
        holder.txtPatientName.setText(appointmentList.getPatientName());
        holder.txtAddress.setText(appointmentList.getPatientAddress());
        holder.txtTime.setText(appointmentList.getAppointmentTime());

        if (appointmentList.getStatus().equals("Approved")){
            holder.btnConfirmed.setVisibility(View.VISIBLE);
            holder.btnPending.setVisibility(View.GONE);
        }else if (appointmentList.getStatus().equals("Pending")){
            holder.btnPending.setVisibility(View.VISIBLE);
            holder.btnConfirmed.setVisibility(View.GONE);
        }
    }


    public class MyViewHolder extends BaseRecyclerAdapter<ScheduleListAdapterPagination.MyViewHolder, AppointmentList>.ViewHolder implements View.OnClickListener {
        @BindView(R.id.txt_patient_name)
        AppCompatTextView txtPatientName;
        @BindView(R.id.txt_time)
        AppCompatTextView txtTime;
        @BindView(R.id.txt_address)
        AppCompatTextView txtAddress;
        @BindView(R.id.btn_pending)
        AppCompatTextView btnPending;
        @BindView(R.id.btn_confirmed)
        AppCompatTextView btnConfirmed;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            ButterKnife.bind(this, itemView);
            itemView.setOnClickListener(this);
            btnPending.setVisibility(View.GONE);
            btnConfirmed.setVisibility(View.GONE);
        }

        @Override
        public void onClick(View v) {
            if (onItemClickLister != null) {
                onItemClickLister.itemClicked(v, getAdapterPosition());
            }
        }
    }
}
