package com.mycaredoctor_india.adaptor;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatRadioButton;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RadioButton;
import android.widget.TextView;

import com.mycaredoctor_india.R;
import com.mycaredoctor_india.model.Hospital_ListResponse;
import com.mycaredoctor_india.onclick_listener.OnRadioBtnSelect;

import java.util.ArrayList;
import java.util.List;

import butterknife.BindView;
import butterknife.ButterKnife;

public class SelectHospitalAdaptor extends RecyclerView.Adapter<SelectHospitalAdaptor.MyViewHolder> {


    private final OnRadioBtnSelect onRadioBtnSelect;
    private Context context;
    private List<Hospital_ListResponse.Datum> list;
    private RadioButton selectedRadioButton;

    private int lastSelectedPosition = -1;

    public static String hospital_id = "";

    String path;

    public SelectHospitalAdaptor(Context context, ArrayList<Hospital_ListResponse.Datum> list, OnRadioBtnSelect onRadioBtnSelect) {
        this.context = context;
        this.list = list;
        this.onRadioBtnSelect = onRadioBtnSelect;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        return new MyViewHolder(LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.item_hospital_select,
                viewGroup, false));
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, final int position) {
        RadioButton radioButton = holder.radio_select;
        holder.txt_file_name.setText(list.get(position).getHospitalName());


/*        if(MySharedPreferences.getMySharedPreferences().getHospitalId().equals(list.get(position).getId())){
            holder.radio_select.setChecked(true);
        }
        else
            holder.radio_select.setChecked(false);*/
     //holder.radio_select.setChecked(lastSelectedPosition == position);

        radioButton.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {

                // Set unchecked all other elements in the list, so to display only one selected radio button at a time
                for (Hospital_ListResponse.Datum model : list)
                    model.setChecked(false);

                // Set "checked" the model associated to the clicked radio button
                list.get(position).setChecked(true);

                // If current view (RadioButton) differs from previous selected radio button, then uncheck selectedRadioButton
                if (null != selectedRadioButton && !v.equals(selectedRadioButton))
                    selectedRadioButton.setChecked(false);

                // Replace the previous selected radio button with the current (clicked) one, and "check" it
                selectedRadioButton = (RadioButton) v;
                selectedRadioButton.setChecked(true);
                path = list.get(position).getFilepath();
                onRadioBtnSelect.onClick_Radio(position);

            }
        });
    }

    @Override
    public int getItemViewType(int position) {
        return position;
    }


    @Override
    public int getItemCount() {
        return list.size();
    }


    public class MyViewHolder extends RecyclerView.ViewHolder {

        @BindView(R.id.txt_file_name)
        TextView txt_file_name;
        @BindView(R.id.radio_select)
        AppCompatRadioButton radio_select;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            ButterKnife.bind(this, itemView);

         /*   radio_select.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    lastSelectedPosition = getAdapterPosition();
                    notifyDataSetChanged();
                    hospital_id = list.get(lastSelectedPosition).getId();
                }
            });*/
        }
    }


}


