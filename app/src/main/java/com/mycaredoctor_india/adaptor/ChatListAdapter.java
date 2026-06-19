package com.mycaredoctor_india.adaptor;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.recyclerview.widget.RecyclerView;
import android.text.format.DateFormat;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.mycaredoctor_india.activity.ChatListActivity;
import com.mycaredoctor_india.chat.RecentList;
import com.mycaredoctor_india.R;

import java.util.ArrayList;
import java.util.Calendar;

import de.hdodenhof.circleimageview.CircleImageView;

public class ChatListAdapter extends RecyclerView.Adapter<ChatListAdapter.MyViewHolder> {

    Context context;
    ArrayList<RecentList> list;
    private OnItemClickLister onItemClickLister = null;
    ChatListActivity chatListActivity;

    public ChatListAdapter(Context context, ArrayList<RecentList> list,ChatListActivity chatListActivity) {
        this.context = context;
        this.list = list;
        this.chatListActivity=chatListActivity;
    }

    public interface OnItemClickLister {
        void itemClicked(View view, int position);
    }
    public void setOnItemClickLister(ChatListAdapter.OnItemClickLister onItemClickLister) {
        this.onItemClickLister = onItemClickLister;
    }


    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        return new MyViewHolder(LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.item_chat_list,
                viewGroup, false));
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder myViewHolder, int position) {

        RecentList recentChatModel = list.get(position);
        Glide.with(context).load(recentChatModel.getLogo()).into(myViewHolder.imgProfile);

        myViewHolder.imgProfile.setOnTouchListener(new View.OnTouchListener() {

            @Override
            public boolean onTouch(View v, MotionEvent event) {
                chatListActivity.opendilaog(recentChatModel.getLogo());
                return true;
            }
        });
        myViewHolder.txtName.setText(recentChatModel.getName());

        myViewHolder.txtMessage.setText(recentChatModel.getMessage());

        if (getMyPrettyDate(Long.parseLong(recentChatModel.getTimeStamp())).equals("Today")) {
            myViewHolder.tvDate.setText(recentChatModel.getTime());
        } else {
            myViewHolder.tvDate.setText(getMyPrettyDate(Long.parseLong(recentChatModel.getTimeStamp())));
        }

        if (recentChatModel.getCount() != null) {
            if (recentChatModel.getCount().equals("0")) {
                myViewHolder.tvCount.setVisibility(View.GONE);
            } else {
                myViewHolder.tvDate.setTextColor(ContextCompat.getColor(context, R.color.colorPrimary));
                myViewHolder.tvCount.setTextColor(ContextCompat.getColor(context, R.color.white));
                myViewHolder.tvCount.setText(recentChatModel.getCount());
            }
        } else {
            myViewHolder.tvCount.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public class MyViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {
        CircleImageView imgProfile;
        TextView txtName, txtMessage, tvDate, tvCount;

        MyViewHolder(@NonNull View itemView) {
            super(itemView);
            imgProfile = itemView.findViewById(R.id.img_profile);
            txtName = itemView.findViewById(R.id.txtName);
            txtMessage = itemView.findViewById(R.id.txtMessage);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvCount = itemView.findViewById(R.id.tvCount);
            itemView.setOnClickListener(this);
        }

        @Override
        public void onClick(View v) {
            if (onItemClickLister != null) {
                onItemClickLister.itemClicked(v, getAdapterPosition());
            }
        }
    }
    private static String getMyPrettyDate(long neededTimeMilis) {
        Calendar nowTime = Calendar.getInstance();
        Calendar neededTime = Calendar.getInstance();
        neededTime.setTimeInMillis(neededTimeMilis);

        if ((neededTime.get(Calendar.YEAR) == nowTime.get(Calendar.YEAR))) {
            if ((neededTime.get(Calendar.MONTH) == nowTime.get(Calendar.MONTH))) {
                if (neededTime.get(Calendar.DATE) - nowTime.get(Calendar.DATE) == 1) {
                    //here return like "Tomorrow at 12:00"
                    return "Tomorrow";
                } else if (nowTime.get(Calendar.DATE) == neededTime.get(Calendar.DATE)) {
                    //here return like "Today at 12:00"
                    return "Today";
                } else if (nowTime.get(Calendar.DATE) - neededTime.get(Calendar.DATE) == 1) {
                    //here return like "Yesterday at 12:00"
                    return "Yesterday";
                } else {
                    //here return like "May 31, 12:00"
                    return DateFormat.format("dd-MMM-yyyy", neededTime).toString();
                }
            } else {
                //here return like "May 31, 12:00"
                return DateFormat.format("dd-MMM-yyyy", neededTime).toString();
            }
        } else {
            //here return like "May 31 2010, 12:00" - it's a different year we need to show it
            return DateFormat.format("dd-MMM-yyyy", neededTime).toString();
        }
    }
}
