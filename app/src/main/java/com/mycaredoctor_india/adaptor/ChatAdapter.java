package com.mycaredoctor_india.adaptor;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import android.text.Html;
import android.text.format.DateFormat;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.mikhaellopez.circularimageview.CircularImageView;
import com.mycaredoctor_india.model.ChatModel;
import com.mycaredoctor_india.R;
import com.mycaredoctor_india.util.MySharedPreferences;


import java.util.ArrayList;
import java.util.Calendar;

public class ChatAdapter extends RecyclerView.Adapter<ChatAdapter.MyViewHolder> {

    private final String patient_image;
    Context context;
    ArrayList<ChatModel> list;
    private static final int MSG_TYPE_LEFT = 0;
    private static final int MSG_TYPE_RIGHT = 1;
    private static final int RIGHT_MSG_DOC = 4;
    private static final int LEFT_MSG_DOC = 5;

    private OnItemClickLister onItemClickLister = null;

    public ChatAdapter(Context context, ArrayList<ChatModel> list, String patient_image) {
        this.context = context;
        this.list = list;
        this.patient_image=patient_image;
    }

    public interface OnItemClickLister {
        void itemClicked(View view, int position);
    }

    public void setOnItemClickLister(OnItemClickLister onItemClickLister) {
        this.onItemClickLister = onItemClickLister;
    }


    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int viewType) {
        if (viewType == MSG_TYPE_RIGHT) {
            return new MyViewHolder(LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.itemc_chat_left,
                    viewGroup, false));
        } else if (viewType==MSG_TYPE_LEFT){
            return new MyViewHolder(LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.item_chat_right,
                    viewGroup, false));
        }
        else if (viewType == RIGHT_MSG_DOC) {
            View view = LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.item_message_right_doc, viewGroup, false);
            return new MyViewHolder(view);
        } else {
            View view = LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.item_message_left_doc, viewGroup, false);
             return new  MyViewHolder(view);
        }

    }
    @Override
    public int getItemViewType(int position) {
        ChatModel model = list.get(position);
        //document viewtype left or right
        if (model.getFile() != null) {
            if (list.get(position).getSender_id().equals(MySharedPreferences.getMySharedPreferences().getDoctorID())) {
                return RIGHT_MSG_DOC;
            } else {
                return LEFT_MSG_DOC;
            }
        }
        //message view type left or right
        else if (list.get(position).getSender_id().equals(""+MySharedPreferences.getMySharedPreferences().getDoctorID())) {
            return MSG_TYPE_LEFT;
        } else {
            return MSG_TYPE_RIGHT;
        }
    }
    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {

        holder.txtTime.setText(list.get(position).getTime());
        if (list.get(position).getFile() != null) {

            holder.txtDocument.setText(list.get(position).getFile().getName_file());
        }
        else {
            holder.txtMessage.setText(Html.fromHtml(list.get(position).getMessage()
                    + " &#160;&#160;&#160;&#160;&#160;&#160;&#160;&#160;&#160;&#160;&#160;&#160;" +
                    "&#160;&#160;&#160;&#160;&#160;&#160;&#160;"));
        }


        if (list.get(position).isIsseen()) {
            holder.imgTick.setImageDrawable(context.getResources().getDrawable(R.drawable.message_got_read_receipt_from_target));

        } else {
            holder.imgTick.setImageDrawable(context.getResources().getDrawable(R.drawable.ic_one_tick));

        }    if (list.get(position).getSender_id().equals(""+MySharedPreferences.getMySharedPreferences().getDoctorID())) {
            Glide.with(context).load(MySharedPreferences.getMySharedPreferences().getUserProfilePic()).into(holder.imgProfilePic);
        }
        else
        {
            Glide.with(context).load(patient_image).into(holder.imgProfilePic);
        }
        holder.txtDate.setText(getMyPrettyDate(Long.parseLong(list.get(position).getTimeStamp())));
        if (position > 0) {
            if (getMyPrettyDate(Long.parseLong(list.get(position).getTimeStamp())).equalsIgnoreCase(getMyPrettyDate(Long.parseLong(list.get(position - 1).getTimeStamp())))) {
                holder.txtDate.setVisibility(View.GONE);
            } else {
                holder.txtDate.setVisibility(View.VISIBLE);
            }
        } else {
            holder.txtDate.setVisibility(View.VISIBLE);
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
    @Override
    public int getItemCount() {
        return list.size();
    }

    public class MyViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {
        CircularImageView imgProfilePic;
        TextView txtMessage;
        TextView txtTime;
        ImageView imgTick;
        TextView txtDate;
        TextView txtDocument;
        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            txtDocument = itemView.findViewById(R.id.txtDoc);
            imgProfilePic=itemView.findViewById(R.id.img_Profile_pic);
            txtMessage=itemView.findViewById(R.id.txt_message);
            txtTime=itemView.findViewById(R.id.txt_time);
            imgTick=itemView.findViewById(R.id.img_tick);
            txtDate=itemView.findViewById(R.id.txtDate);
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
