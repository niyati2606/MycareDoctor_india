package com.mycaredoctor_india.adaptor;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatTextView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.mycaredoctor_india.model.HospitalResponse.HospitalList;
import com.mycaredoctor_india.R;
import com.mycaredoctor_india.pagination.BaseRecyclerAdapter;
import com.mycaredoctor_india.pagination.LoadMoreRecyclerAdapter;

import java.util.ArrayList;

import butterknife.BindView;
import butterknife.ButterKnife;

public class HospitalAdapter extends LoadMoreRecyclerAdapter<HospitalAdapter.MyViewHolder, HospitalList> {

    Context context;
    ArrayList<HospitalList> list;

    private OnItemClickLister onItemClickLister = null;

    public HospitalAdapter(Context context, ArrayList<HospitalList> list) {
        super(list);
        this.context = context;
        this.list = list;
    }

    @Override
    public MyViewHolder onCreateHolder(ViewGroup parent, int viewType) {
        return new MyViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_hospital,
                parent, false));
    }

    @Override
    public void onBindHolder(MyViewHolder holder, int position) {

        HospitalList hospitalList = getList().get(position);
        holder.txtHospitalName.setText(hospitalList.getHospitalName());
        holder.txtAddress.setText(hospitalList.getHospitalAddress());
    }

    public interface OnItemClickLister {
        void itemClicked(View view, int position);
    }

    public void setOnItemClickLister(OnItemClickLister onItemClickLister) {
        this.onItemClickLister = onItemClickLister;
    }

    @Override
    public int getItemViewType(int position) {
        return super.getItemViewType(position);
    }


   /* @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        return new MyViewHolder(LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.item_hospital,
                viewGroup, false));
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int i) {

        holder.txtHospitalName.setText(list.get(i).getHospitalName());
        holder. txtAddress.setText(list.get(i).getHospitalAddress());

    }

    @Override
    public int getItemCount() {
        return list.size();
    }
*/


    public class MyViewHolder extends  BaseRecyclerAdapter<HospitalAdapter.MyViewHolder, HospitalList>.ViewHolder implements View.OnClickListener {
        @BindView(R.id.txt_hospital_name)
        AppCompatTextView txtHospitalName;
        @BindView(R.id.txt_address)
        AppCompatTextView txtAddress;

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
