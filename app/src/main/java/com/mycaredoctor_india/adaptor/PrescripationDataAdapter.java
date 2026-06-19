package com.mycaredoctor_india.adaptor;

import android.content.Context;
import android.content.Intent;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.recyclerview.widget.RecyclerView;

import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RelativeLayout;

import com.mycaredoctor_india.R;
import com.mycaredoctor_india.activity.FullImageActivity;
import com.mycaredoctor_india.activity.WebViewActivity;
import com.mycaredoctor_india.model.PrescripationDataResponse.CategoryList;

import java.util.List;

import butterknife.BindView;
import butterknife.ButterKnife;

public class PrescripationDataAdapter extends RecyclerView.Adapter<PrescripationDataAdapter.MyViewHolder> {

    Context context;
    List<CategoryList> categoryList;
    boolean clicked = false;
    private PrescriptionAdapter.OnItemClickLister onItemClickLister = null;


    public PrescripationDataAdapter(Context context, List<CategoryList> categoryList) {

        this.context = context;
        this.categoryList = categoryList;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int viewType) {
        View itemView = LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.item_prescription, viewGroup, false);
        return new MyViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int i) {

        CategoryList category = categoryList.get(i);
        holder.txtPrescriptionName.setText(category.getPatientname());
        holder.txtPatientName.setText(category.getStartDate());
        holder.txtExpiryDate.setText(category.getExpireDate());

        holder.llItem.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (category.getType().equalsIgnoreCase("pdf")) {
                    Intent intent = new Intent();
                    intent.setDataAndType(Uri.parse(categoryList.get(i).getFilepath()), "application/pdf");
                    Intent chooserIntent = Intent.createChooser(intent, "Open Report");
                    chooserIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    context.startActivity(chooserIntent);

                }
                else {
                    Intent intent = new Intent(context, FullImageActivity.class);
                    intent.putExtra("URL", categoryList.get(i).getFilepath());
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    context.startActivity(intent);
                }
                }
        });
    }

    @Override
    public int getItemCount() {
        return categoryList.size();
    }

    @Override
    public int getItemViewType(int position) {
        return super.getItemViewType(position);
    }

    public void setOnItemClickLister(PrescriptionAdapter.OnItemClickLister onItemClickLister) {

        this.onItemClickLister = onItemClickLister;
    }

    public class MyViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {

        @BindView(R.id.txt_status)
        AppCompatTextView txtStatus;
        @BindView(R.id.txt_Prescription_name)
        AppCompatTextView txtPrescriptionName;
        @BindView(R.id.txt_patient)
        AppCompatTextView txtPatient;
        @BindView(R.id.txt_patient_name)
        AppCompatTextView txtPatientName;
        @BindView(R.id.txt_expiry)
        AppCompatTextView txtExpiry;
        @BindView(R.id.txt_expiry_date)
        AppCompatTextView txtExpiryDate;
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
