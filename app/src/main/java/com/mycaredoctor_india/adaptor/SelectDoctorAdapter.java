package com.mycaredoctor_india.adaptor;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RelativeLayout;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.mikhaellopez.circularimageview.CircularImageView;
import com.mycaredoctor_india.R;
import com.mycaredoctor_india.activity.SelectDoctorActivity;
import com.mycaredoctor_india.model.SelectDoctorResponse.SelectDoctorList;
import com.mycaredoctor_india.video_calling.activity.MultiPartyActivity;

import java.util.ArrayList;

import butterknife.BindView;
import butterknife.ButterKnife;

public class SelectDoctorAdapter extends RecyclerView.Adapter<SelectDoctorAdapter.MyViewHolder> {

    Context context;
    ArrayList<SelectDoctorList> list;
    private SelectDoctorAdapter.OnItemClickLister onItemClickLister = null;
    SelectDoctorActivity selectDoctorActivity;
    MultiPartyActivity multiPartyActivity;
    String activity;

    public SelectDoctorAdapter(Context context, ArrayList<SelectDoctorList> list, SelectDoctorActivity selectDoctorActivity, MultiPartyActivity multiPartyActivity, String activity) {
        this.context = context;
        this.list = list;
        this.selectDoctorActivity = selectDoctorActivity;
        this.multiPartyActivity = multiPartyActivity;
        this.activity = activity;
    }


    public void setOnItemClickLister(SelectDoctorAdapter.OnItemClickLister onItemClickLister) {
        this.onItemClickLister = onItemClickLister;
    }

    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int i) {
        return new MyViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_select_doctor,
                parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {
        //   SelectDoctorList selectDoctorList = getList().get(position);
        holder.txtDoctorName.setText(list.get(position).getName());
        holder.txtExpertise.setText(list.get(position).getExpertise());
        if (list.get(position).getHospital_name_new() != null) {
            if (list.get(position).getHospital_name_new().length() > 0)
                holder.txt_hospital_name.setText(list.get(position).getHospital_name_new());
            else
                holder.txt_hospital_name.setVisibility(View.GONE);
        } else
            holder.txt_hospital_name.setVisibility(View.GONE);
        Glide.with(context)
                .load(list.get(position).getImage())
                .into(holder.imgDoctor);
        holder.imgDoctor.setOnTouchListener((view, motionEvent) -> {
            if (activity.equals("Multipart")){
                multiPartyActivity.opendilaog(list.get(position).getImage());
            }else {
                selectDoctorActivity.opendilaog(list.get(position).getImage());
            }
            return true;
        });
    }

    @Override
    public int getItemCount() {

        return list.size();
    }

    public interface OnItemClickLister {
        void itemClicked(View view, int position);
    }

    @Override
    public int getItemViewType(int position) {
        return super.getItemViewType(position);
    }


    public class MyViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {

        @BindView(R.id.img_doctor)
        CircularImageView imgDoctor;
        @BindView(R.id.txt_doctor_name)
        AppCompatTextView txtDoctorName;
        @BindView(R.id.txt_expertise)
        AppCompatTextView txtExpertise;
        @BindView(R.id.txt_hospital_name)
        AppCompatTextView txt_hospital_name;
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
