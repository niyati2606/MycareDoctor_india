package com.mycaredoctor_india.adaptor;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.mycaredoctor_india.R;
import com.mycaredoctor_india.model.VideoListResponse;

import java.util.ArrayList;

import butterknife.BindView;
import butterknife.ButterKnife;

public class VideoListAdaptor extends RecyclerView.Adapter<VideoListAdaptor.MyViewHolder> {

    private final ArrayList<VideoListResponse.Datum> list;
    Context context;

    private OnItemClickLister onItemClickLister = null;

    public VideoListAdaptor(Context context, ArrayList<VideoListResponse.Datum> list) {
        this.context = context;
        this.list = list;
    }


    public interface OnItemClickLister {
        void itemClicked(View view, int position);
    }

    public void setOnItemClickLister(OnItemClickLister onItemClickLister) {
        this.onItemClickLister = onItemClickLister;
    }

    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {

        return new MyViewHolder(LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.item_videolist,
                viewGroup, false));
    }

    @Override
    public void onBindViewHolder(@NonNull final MyViewHolder holder, final int position) {

        holder.txt_status.setText(list.get(position).getCallStatus());
        holder.txt_date_time.setText(list.get(position).getDateTime());
    }


    @Override
    public int getItemCount() {

        return list.size();
    }

    public class MyViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {
        @BindView(R.id.txt_date_time)
        AppCompatTextView txt_date_time;

        @BindView(R.id.txt_status)
        AppCompatTextView txt_status;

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
