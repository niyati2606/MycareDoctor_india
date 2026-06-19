package com.mycaredoctor_india.adaptor;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatTextView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RadioButton;
import android.widget.RelativeLayout;

import com.bumptech.glide.Glide;
import com.mikhaellopez.circularimageview.CircularImageView;
import com.mycaredoctor_india.model.AcceptPatientResponse;
import com.mycaredoctor_india.R;
import com.mycaredoctor_india.onclick_listener.OnRadioBtnSelect;
import com.mycaredoctor_india.pagination.BaseRecyclerAdapter;
import com.mycaredoctor_india.pagination.LoadMoreRecyclerAdapter;

import java.util.ArrayList;

import butterknife.BindView;
import butterknife.ButterKnife;

public class SelectPatientAdapter extends LoadMoreRecyclerAdapter<SelectPatientAdapter.MyViewHolder,AcceptPatientResponse.Datum> {

    Context context;
    public int mSelectedItem = -1;
    private OnRadioBtnSelect btnSelect;

    public SelectPatientAdapter(Context context, ArrayList<AcceptPatientResponse.Datum> list,OnRadioBtnSelect btnSelect) {
        super(list);
        this.context = context;
        this.btnSelect = btnSelect;
    }


    @Override
    public MyViewHolder onCreateHolder(ViewGroup parent, int viewType) {
        return new MyViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_select_patient,
                parent, false));
    }

    @Override
    public int getItemViewType(int position) {
        return super.getItemViewType(position);
    }

    @Override
    public void onBindHolder(final MyViewHolder holder, final int position) {
        AcceptPatientResponse.Datum patientList = getList().get(position);

        holder.radioBtn.setChecked(position == mSelectedItem);
        holder.txtPatientName.setText(patientList.getName());
        holder.txtPatientPhoneNo.setText(patientList.getMobile());

        Glide.with(context)
                .load(patientList.getImage())
                .into(holder.imgPatient);
        holder.radioBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mSelectedItem = holder.getAdapterPosition();
                notifyDataSetChanged();
                btnSelect.onClick_Radio(position);
            }
        });
    }



    public class MyViewHolder extends BaseRecyclerAdapter<SelectPatientAdapter.MyViewHolder, AcceptPatientResponse>.ViewHolder {

        @BindView(R.id.img_Patient)
        CircularImageView imgPatient;
        @BindView(R.id.radioBtn)
        RadioButton radioBtn;
        @BindView(R.id.txt_patient_name)
        AppCompatTextView txtPatientName;
        @BindView(R.id.txt_patient_phone_no)
        AppCompatTextView txtPatientPhoneNo;
        @BindView(R.id.row)
        RelativeLayout row;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            ButterKnife.bind(this, itemView);


        }
    }
}
