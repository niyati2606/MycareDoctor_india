package com.mycaredoctor_india.adaptor;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.mycaredoctor_india.R;

import java.util.ArrayList;
import java.util.List;

public class MedicaldataAdapter extends RecyclerView.Adapter<MedicaldataAdapter.MyViewHolder> {

    private Context context;
    private List<String> list = new ArrayList<>();
    int i;


    public MedicaldataAdapter( Context context1,List<String> list) {
        this.list = list;
        this.context = context1;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_medicallayout, parent, false);
        return new MyViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, final int position) {

        holder.txt_medical.setText(list.get(position));

    }

    @Override
    public int getItemCount() {
        return list.size();
    }


    public class MyViewHolder extends RecyclerView.ViewHolder {

        private TextView txt_medical;

        public MyViewHolder(View itemView) {
            super(itemView);

            txt_medical = (TextView) itemView.findViewById(R.id.txt_medical);
        }

    }
}

