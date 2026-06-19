package com.mycaredoctor_india.adaptor;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.appcompat.widget.AppCompatTextView;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RelativeLayout;

import com.mycaredoctor_india.model.NotificationListResponse.NotificationList;
import com.mycaredoctor_india.R;
import com.mycaredoctor_india.onclick_listener.OnVideoCall;
import com.mycaredoctor_india.pagination.BaseRecyclerAdapter;
import com.mycaredoctor_india.pagination.LoadMoreRecyclerAdapter;

import java.util.ArrayList;
import java.util.Calendar;

import butterknife.BindView;
import butterknife.ButterKnife;


public class NotificationAdapter extends LoadMoreRecyclerAdapter<NotificationAdapter.MyViewHolder, NotificationList.Datum> {

    Context context;
    ArrayList<NotificationList.Datum> list;
    private OnItemClickLister onItemClickLister = null;
    private OnVideoCall deleteClick;

    public NotificationAdapter(Context context, ArrayList<NotificationList.Datum> list,OnVideoCall deleteClick) {
        super(list);
        this.context = context;
        this.list = list;
        this.deleteClick = deleteClick;
    }

 /*   @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        return new MyViewHolder(LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.item_notification,
                viewGroup, false));
    }*/

    public interface OnItemClickLister {
        void itemClicked(View view, int position);
    }
    public void setOnItemClickLister(NotificationAdapter.OnItemClickLister onItemClickLister) {
        this.onItemClickLister = onItemClickLister;
    }

    public void removeItem(int position) {
        deleteClick.onClick_VideoCall(position);
       /* list.remove(position);
        notifyItemRemoved(position);*/
    }

    @Override
    public int getItemViewType(int position) {
        return position;
    }

  /*  @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int i) {

        holder.txtNotification.setText(list.get(i).getDescription());
        holder.txtTime.setText(list.get(i).getDatetime());

    }*/

    @Override
    public MyViewHolder onCreateHolder(ViewGroup parent, int viewType) {
        return new MyViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_notification,
                parent, false));
    }

    @Override
    public void onBindHolder(MyViewHolder holder, int position) {

        NotificationList.Datum datum = getList().get(position);

        holder.txtNotification.setText(datum.getDescription());
        holder.txtTime.setText(datum.getDatetime());
        if (datum.getIs_read().equalsIgnoreCase("Y"))
        {
            holder.llItem.setBackgroundResource(R.color.white);

        }
    }

    private static String getMyPrettyDate(long neededTimeMilis, Context context) {
        Calendar nowTime = Calendar.getInstance();
        Calendar neededTime = Calendar.getInstance();
        neededTime.setTimeInMillis(neededTimeMilis);

        if ((neededTime.get(Calendar.YEAR) == nowTime.get(Calendar.YEAR))) {
            if ((neededTime.get(Calendar.MONTH) == nowTime.get(Calendar.MONTH))) {
                if (neededTime.get(Calendar.DATE) - nowTime.get(Calendar.DATE) == 1) {
//here return like "Tomorrow at 12:00"
                    return context.getString(R.string.tommorow);
                } else if (nowTime.get(Calendar.DATE) == neededTime.get(Calendar.DATE)) {
//here return like "Today at 12:00"
                    return context.getString(R.string.today);
                } else if (nowTime.get(Calendar.DATE) - neededTime.get(Calendar.DATE) == 1) {
//here return like "Yesterday at 12:00"
                    return context.getString(R.string.yesterday);
                } else {
//here return like "May 31, 12:00"
                    return android.text.format.DateFormat.format("dd-MMM-yyyy HH:mm", neededTime).toString();
                }
            } else {
//here return like "May 31, 12:00"
                return android.text.format.DateFormat.format("dd-MMM-yyyy HH:mm", neededTime).toString();
            }
        } else {
//here return like "May 31 2010, 12:00" - it's a different year we need to show it
            return android.text.format.DateFormat.format("dd-MMM-yyyy HH:mm", neededTime).toString();
        }
    }


    public class MyViewHolder extends  BaseRecyclerAdapter<NotificationAdapter.MyViewHolder,  NotificationList.Datum>.ViewHolder implements View.OnClickListener{
        @BindView(R.id.img_notification)
        AppCompatImageView imgNotification;
        @BindView(R.id.txt_notification)
        AppCompatTextView txtNotification;
        @BindView(R.id.txt_time)
        AppCompatTextView txtTime;
        @BindView(R.id.llItem)
        RelativeLayout llItem;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            ButterKnife.bind(this,itemView);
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
