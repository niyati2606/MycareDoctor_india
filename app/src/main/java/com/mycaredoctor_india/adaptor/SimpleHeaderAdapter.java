package com.mycaredoctor_india.adaptor;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.mycaredoctor_india.R;
import com.mycaredoctor_india.model.SurgicalModel;

import java.util.List;

public class SimpleHeaderAdapter extends RecyclerView.Adapter<SimpleHeaderAdapter.MyViewHolder> {

    private Context context;
    private List<SurgicalModel> stringArrayList;


    public SimpleHeaderAdapter(Context context1, List<SurgicalModel> strings) {
        this.context = context1;
        this.stringArrayList = strings;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext()).inflate(R.layout.layout_header, parent, false);
        return new MyViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {
        SurgicalModel surgicalModel = stringArrayList.get(position);
        if (position == 0) {
            holder.txtDate.setBackgroundResource(R.drawable.table_header_cell_bg);
            holder.txtBodyPart.setBackgroundResource(R.drawable.table_header_cell_bg);
            holder.txtResoun.setBackgroundResource(R.drawable.table_header_cell_bg);

            holder.txtDate.setTextColor(ContextCompat.getColor(context,R.color.white));
            holder.txtBodyPart.setTextColor(ContextCompat.getColor(context,R.color.white));
            holder.txtResoun.setTextColor(ContextCompat.getColor(context,R.color.white));
        } else {
            holder.txtDate.setBackgroundResource(R.drawable.table_content_cell_bg);
            holder.txtBodyPart.setBackgroundResource(R.drawable.table_content_cell_bg);
            holder.txtResoun.setBackgroundResource(R.drawable.table_content_cell_bg);
        }
        holder.txtDate.setText(surgicalModel.getSurgicalDate());
        holder.txtResoun.setText(surgicalModel.getSurgicalReson());
        holder.txtBodyPart.setText(surgicalModel.getSurgicalBody());
    }

    @Override
    public int getItemCount() {
        return stringArrayList.size();
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {
        TextView txtDate, txtBodyPart, txtResoun;

        public MyViewHolder(View itemView) {
            super(itemView);
            txtDate = itemView.findViewById(R.id.txtDate);
            txtBodyPart = itemView.findViewById(R.id.txtBodyPart);
            txtResoun = itemView.findViewById(R.id.txtResoun);
        }
    }

    @Override
    public int getItemViewType(int position) {
        return position;
    }
}
