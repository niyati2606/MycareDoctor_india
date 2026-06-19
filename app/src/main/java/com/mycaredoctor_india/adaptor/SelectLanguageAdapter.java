package com.mycaredoctor_india.adaptor;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RadioButton;
import android.widget.RelativeLayout;

import com.mikhaellopez.circularimageview.CircularImageView;
import com.mycaredoctor_india.model.LanguageResponse.Datum;
import com.mycaredoctor_india.R;
import com.mycaredoctor_india.onclick_listener.OnRadioBtnSelect;

import java.util.ArrayList;

import butterknife.BindView;
import butterknife.ButterKnife;

public class SelectLanguageAdapter extends RecyclerView.Adapter<SelectLanguageAdapter.MyViewHolder> {

    Context context;
    ArrayList<Datum> list;
    public int mSelectedItem = -1;
    private OnRadioBtnSelect btnSelect;


    public SelectLanguageAdapter(Context context, ArrayList<Datum> list,OnRadioBtnSelect btnSelect) {
        this.context = context;
        this.list = list;
        this.btnSelect = btnSelect;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        return new MyViewHolder(LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.item_select_language,
                viewGroup, false));
    }

    @Override
    public void onBindViewHolder(@NonNull final MyViewHolder holder, final int position) {

        holder.radioBtn.setChecked(position == mSelectedItem);
        holder.txtLng.setText(list.get(position).getLanguageName());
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
    public int getItemCount() {
        return list.size();
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {

        @BindView(R.id.img_Patient)
        CircularImageView imgPatient;
        @BindView(R.id.radioBtn)
        RadioButton radioBtn;
        @BindView(R.id.txt_lng)
        AppCompatTextView txtLng;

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
