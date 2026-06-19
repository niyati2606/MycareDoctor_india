package com.mycaredoctor_india.adaptor;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.appcompat.widget.AppCompatTextView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RadioButton;
import android.widget.RelativeLayout;

import com.mikhaellopez.circularimageview.CircularImageView;
import com.mycaredoctor_india.model.PharmacyResponse.PharmacyList;
import com.mycaredoctor_india.R;
import com.mycaredoctor_india.onclick_listener.OnRadioBtnSelect;
import com.mycaredoctor_india.pagination.BaseRecyclerAdapter;
import com.mycaredoctor_india.pagination.LoadMoreRecyclerAdapter;

import java.util.ArrayList;

import butterknife.BindView;
import butterknife.ButterKnife;

public class SelectPharmacyAdapter extends LoadMoreRecyclerAdapter<SelectPharmacyAdapter.MyViewHolder, PharmacyList> {

    Context context;
    public int mSelectedItem = -1;
    private OnRadioBtnSelect btnSelect;

    public SelectPharmacyAdapter(Context context, ArrayList<PharmacyList> list, OnRadioBtnSelect btnSelect) {
        super(list);
        this.context = context;
        this.btnSelect = btnSelect;
    }

    @Override
    public MyViewHolder onCreateHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_select_pharmacy, parent, false);
        return new MyViewHolder(view);
    }

    @Override
    public void onBindHolder(final MyViewHolder holder, final int position) {

        PharmacyList pharmacyList = getList().get(position);
        holder.radioBtn.setChecked(position == mSelectedItem);

        holder.txtPharmacyName.setText(pharmacyList.getName());
        holder.txtAddress.setText(pharmacyList.getAddress());

        holder.radioBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mSelectedItem = holder.getAdapterPosition();
                notifyDataSetChanged();
                btnSelect.onClick_Radio(position);
            }
        });
    }

    @Override
    public int getItemViewType(int position) {
        return super.getItemViewType(position);
    }


    /* @NonNull
     @Override
     public MyViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
         return new MyViewHolder(LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.item_select_pharmacy,
                 viewGroup, false));
     }
 */
   /* @Override
    public void onBindViewHolder(@NonNull final MyViewHolder holder, final int i) {

        holder.radioBtn.setChecked(i == mSelectedItem);

        holder.txtPharmacyName.setText(list.get(i).getName());
        holder.txtAddress.setText(list.get(i).getAddress());

        holder.radioBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mSelectedItem = holder.getAdapterPosition();
                notifyDataSetChanged();
                btnSelect.onClick_Radio(i);

            }
        });

    }

    @Override
    public int getItemCount() {
        return list.size();
    }
*/
    public class MyViewHolder extends BaseRecyclerAdapter<SelectPharmacyAdapter.MyViewHolder, PharmacyList>.ViewHolder {
        @BindView(R.id.img_Pharmacy)
        CircularImageView imgPharmacy;
        @BindView(R.id.radioBtn)
        RadioButton radioBtn;
        @BindView(R.id.txt_pharmacy_name)
        AppCompatTextView txtPharmacyName;
        @BindView(R.id.txt_address)
        AppCompatTextView txtAddress;
        @BindView(R.id.img)
        AppCompatImageView img;
        @BindView(R.id.row)
        RelativeLayout row;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            ButterKnife.bind(this, itemView);

            View.OnClickListener clickListener = new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    mSelectedItem = getAdapterPosition();
                    notifyDataSetChanged();
                }
            };
            radioBtn.setOnClickListener(clickListener);
        }
    }
}
