package com.mycaredoctor_india.adaptor;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatButton;

import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.mikhaellopez.circularimageview.CircularImageView;
import com.mycaredoctor_india.activity.MyPatientsActivity;
import com.mycaredoctor_india.model.PatientListResponse.PatientList;
import com.mycaredoctor_india.R;
import com.mycaredoctor_india.dialog.Cardwallet;
import com.mycaredoctor_india.onclick_listener.OnClickvalue;
import com.mycaredoctor_india.pagination.BaseRecyclerAdapter;
import com.mycaredoctor_india.pagination.LoadMoreRecyclerAdapter;

import java.util.ArrayList;
import java.util.Date;

import butterknife.BindView;
import butterknife.ButterKnife;
import de.hdodenhof.circleimageview.CircleImageView;


public class MyPatientsAdapter extends LoadMoreRecyclerAdapter<MyPatientsAdapter.MyViewHolder, PatientList> {

    private static final String TAG = "MyPatientsAdapter";
    private ArrayList<PatientList> arlist;
    private Context context;
    private OnItemClickLister onItemClickLister = null;
    private OnClickvalue onClickvalue;
    Date date2, date1, date3;
    PatientList patientList;
    MyPatientsActivity myPatientsActivity;
    Cardwallet cardwallet;


    public MyPatientsAdapter(Context context, ArrayList<PatientList> arlist, OnClickvalue onClickvalue, MyPatientsActivity myPatientsActivity) {
        super(arlist);
        this.context = context;
        this.arlist = arlist;
        this.onClickvalue = onClickvalue;
        this.myPatientsActivity=myPatientsActivity;
    }


    public void setOnItemClickLister(OnItemClickLister onItemClickLister) {
        this.onItemClickLister = onItemClickLister;
    }

    public interface OnItemClickLister {
        void itemClicked(View view, int position);
    }


    @Override
    public MyViewHolder onCreateHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_raw_mypatients, parent, false);
        MyViewHolder myViewHolder = new MyViewHolder(view);
        return myViewHolder;
    }

    @Override
    public void onBindHolder(MyViewHolder myViewHolder, final int position) {
        patientList = getList().get(position);
        cardwallet = new Cardwallet(context);
        myViewHolder.txt_name.setText(patientList.getName());
        myViewHolder.txt_number.setText(patientList.getMobile());

        Glide.with(context)
                .load(patientList.getImage())
                .into(myViewHolder.iv_contactdp);

        myViewHolder.iv_contactdp.setOnTouchListener(new View.OnTouchListener() {

            @Override
            public boolean onTouch(View v, MotionEvent event) {
                myPatientsActivity.opendilaog(getList().get(position).getImage());
                return true;
            }
        });

        //check status
        if (patientList.getStatus().equals("Accept")) {
            myViewHolder.layout_accept_reject.setVisibility(View.GONE);
        } else if (patientList.getStatus().equals("Reject")) {
            myViewHolder.layout_accept_reject.setVisibility(View.GONE);
            myViewHolder.layout_reject.setVisibility(View.VISIBLE);
        }
        myViewHolder.btn_Accept.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onClickvalue.onclick(position, "Accept");
            }
        });
        myViewHolder.btn_Reject.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onClickvalue.onclick(position, "reject");
            }
        });


    }


    @Override
    public int getItemViewType(int position) {
        return super.getItemViewType(position);
    }


    public class MyViewHolder extends BaseRecyclerAdapter<MyPatientsAdapter.MyViewHolder, PatientList>.ViewHolder implements View.OnClickListener {
        CircularImageView iv_contactdp;
        TextView txt_name, txt_number;
        @BindView(R.id.layout_accept_reject)
        LinearLayout layout_accept_reject;
        @BindView(R.id.layout_reject)
        LinearLayout layout_reject;
        @BindView(R.id.btn_Accept)
        AppCompatButton btn_Accept;
        @BindView(R.id.btn_Reject)
        AppCompatButton btn_Reject;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            itemView.setOnClickListener(this);
            ButterKnife.bind(this, itemView);
            txt_number = itemView.findViewById(R.id.txt_number);
            txt_name = itemView.findViewById(R.id.txt_name);
            iv_contactdp = itemView.findViewById(R.id.iv_contactdp);
        }

        @Override
        public void onClick(View v) {
            if (onItemClickLister != null) {
                onItemClickLister.itemClicked(v, getAdapterPosition());
            }
        }
    }
}
