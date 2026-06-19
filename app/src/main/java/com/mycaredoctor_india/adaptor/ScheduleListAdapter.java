package com.mycaredoctor_india.adaptor;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.recyclerview.widget.RecyclerView;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.mycaredoctor_india.dialog.Cardwallet;
import com.mycaredoctor_india.model.AppointmentListResponse.AppointmentList;
import com.mycaredoctor_india.R;
import com.mycaredoctor_india.activity.MakeAnAppoimentActivity;
import com.mycaredoctor_india.onclick_listener.OnMenuselection;
import com.mycaredoctor_india.util.AppUtils;
import com.mycaredoctor_india.util.MySharedPreferences;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.StringTokenizer;

import butterknife.BindView;
import butterknife.ButterKnife;

import static com.mycaredoctor_india.util.AppUtils.ConvertDateToMM;

public class ScheduleListAdapter extends RecyclerView.Adapter<ScheduleListAdapter.MyViewHolder> {

    private final OnMenuselection onMenuselection;
    Context context;
    ArrayList<AppointmentList> list;
    private OnItemClickLister onItemClickLister = null;
    private final String TAG = "ScheduleListAdapter";
    Date date2, date1, date3;
    Cardwallet cardwallet;
    String id = String.valueOf(MySharedPreferences.getMySharedPreferences().getDoctorID());

    public ScheduleListAdapter(Context context, ArrayList<AppointmentList> list, OnMenuselection onMenuselection) {
        this.context = context;
        this.list = list;
        this.onMenuselection = onMenuselection;
    }

    public interface OnItemClickLister {
        void itemClicked(View view, int position);
    }

    public void setOnItemClickLister(ScheduleListAdapter.OnItemClickLister onItemClickLister) {
        this.onItemClickLister = onItemClickLister;
    }

    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {

        return new MyViewHolder(LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.item_schedule_list,
                viewGroup, false));
    }

    @SuppressLint("NewApi")
    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int i) {
        cardwallet = new Cardwallet(context);
        holder.txtPatientName.setText(list.get(i).getPatientName());
        holder.txtAddress.setText(list.get(i).getPatientAddress());
        holder.txtTime.setText(list.get(i).getAppointmentTime());
        holder.txt_roomname.setText("RoomName: " + list.get(i).getComment());
        if (list.get(i).getCancel_comment().length()>0) {
            holder.txt_cancel_coment.setVisibility(View.VISIBLE);
            holder.txt_cancel_coment.setText("Reason: " + list.get(i).getCancel_comment());
        }
        String strDateTime = list.get(i).getAppointmentDatetime();

        StringTokenizer tokens = new StringTokenizer(strDateTime, " ");
        String strDate = tokens.nextToken();

        String update_date = ConvertDateToMM(strDate);

        holder.txtDate.setText(update_date);

        if (list.get(i).getConferanceCall().equalsIgnoreCase("Y")) {
            holder.txt_conference.setVisibility(View.VISIBLE);
            holder.txt_conference.setText("Conference Call with :" + " " + "Dr" + " " +list.get(i).getConferance_doctor_name());
        } else {
            holder.txt_conference.setVisibility(View.GONE);
        }
        if (list.get(i).getStatus().equalsIgnoreCase("Cancelled")) {
            holder.btnCancel.setVisibility(View.VISIBLE);
            holder.btnConfirmed.setVisibility(View.GONE);
            holder.btnApprove.setVisibility(View.GONE);
            holder.btnCancel.setVisibility(View.VISIBLE);
        } else {
            if (list.get(i).getConferanceCall().equalsIgnoreCase("Y") && list.get(i).getConferanceUserId().equalsIgnoreCase(id)) {
                if (MySharedPreferences.getMySharedPreferences().getAccositedType().equalsIgnoreCase("Hospital")) {
                    //  if (list.get(i).getConf_hospital_id().equalsIgnoreCase("")) {
                    if (list.get(i).getHospital_appoinment_conf_status().equalsIgnoreCase("Approved")) {
                        holder.btnConfirmed.setVisibility(View.GONE);
                        holder.btnApprove.setVisibility(View.VISIBLE);
                        holder.btnPending.setVisibility(View.GONE);
                        holder.iv_video.setVisibility(View.VISIBLE);
                        holder.iv_chat.setVisibility(View.VISIBLE);
                    } else if (list.get(i).getHospital_appoinment_conf_status().equalsIgnoreCase("Pending")) {
                        holder.btnPending.setVisibility(View.VISIBLE);
                        holder.btnConfirmed.setVisibility(View.VISIBLE);
                        holder.btnApprove.setVisibility(View.GONE);

                    } else if (list.get(i).getHospital_appoinment_conf_status().equalsIgnoreCase("Reject")) {
                        holder.btnCancel.setVisibility(View.VISIBLE);
                        holder.btnConfirmed.setVisibility(View.GONE);
                        holder.btnApprove.setVisibility(View.GONE);

                    } else if (list.get(i).getHospital_appoinment_conf_status().equalsIgnoreCase("canceled")) {
                        holder.btnCancel.setVisibility(View.VISIBLE);
                        holder.btnConfirmed.setVisibility(View.GONE);
                        holder.btnApprove.setVisibility(View.GONE);
                        holder.btnCancel.setVisibility(View.VISIBLE);
                    } else if (list.get(i).getHospital_appoinment_conf_status().equalsIgnoreCase("Done")) {
                        holder.btnComplete.setVisibility(View.VISIBLE);
                        holder.btnConfirmed.setVisibility(View.GONE);
                        holder.btnApprove.setVisibility(View.GONE);
                    }

                } else {
                    if (list.get(i).getConferdoctorstatus().equalsIgnoreCase("Approved")) {
                        holder.btnConfirmed.setVisibility(View.GONE);
                        holder.btnApprove.setVisibility(View.VISIBLE);
                        holder.btnPending.setVisibility(View.GONE);
                        holder.iv_video.setVisibility(View.VISIBLE);
                        holder.iv_chat.setVisibility(View.VISIBLE);
                    } else if (list.get(i).getConferdoctorstatus().equalsIgnoreCase("Pending")) {
                        holder.btnPending.setVisibility(View.VISIBLE);
                        holder.btnConfirmed.setVisibility(View.VISIBLE);
                        holder.btnApprove.setVisibility(View.GONE);
                    } else if (list.get(i).getConferdoctorstatus().equalsIgnoreCase("Reject")) {
                        holder.btnCancel.setVisibility(View.VISIBLE);
                        holder.btnConfirmed.setVisibility(View.GONE);
                        holder.btnApprove.setVisibility(View.GONE);

                    } else if (list.get(i).getConferdoctorstatus().equalsIgnoreCase("canceled")) {
                        holder.btnCancel.setVisibility(View.VISIBLE);
                        holder.btnConfirmed.setVisibility(View.GONE);
                        holder.btnApprove.setVisibility(View.GONE);
//            holder.btnCancel.setText("canceled");
                        holder.btnCancel.setVisibility(View.VISIBLE);
                    } else if (list.get(i).getConferdoctorstatus().equalsIgnoreCase("Done")) {
                        holder.btnComplete.setVisibility(View.VISIBLE);
                        holder.btnConfirmed.setVisibility(View.GONE);
                        holder.btnApprove.setVisibility(View.GONE);
                    }

                }


            } else {
                if (MySharedPreferences.getMySharedPreferences().getAccositedType().equalsIgnoreCase("Hospital")) {
                    if (list.get(i).getHospital_appoinment_status().equalsIgnoreCase("Approved")) {
                        holder.btnConfirmed.setVisibility(View.GONE);
                        holder.btnApprove.setVisibility(View.VISIBLE);
                        holder.btnPending.setVisibility(View.GONE);
                        holder.iv_video.setVisibility(View.VISIBLE);
                        holder.iv_chat.setVisibility(View.VISIBLE);


                    } else if (list.get(i).getHospital_appoinment_status().equalsIgnoreCase("Pending")) {
                        holder.btnPending.setVisibility(View.VISIBLE);
                        holder.btnConfirmed.setVisibility(View.VISIBLE);
                        holder.btnApprove.setVisibility(View.GONE);

                    } else if (list.get(i).getHospital_appoinment_status().equalsIgnoreCase("Reject")) {
                        holder.btnCancel.setVisibility(View.VISIBLE);
                        holder.btnConfirmed.setVisibility(View.GONE);
                        holder.btnApprove.setVisibility(View.GONE);

                    } else if (list.get(i).getHospital_appoinment_status().equalsIgnoreCase("canceled")) {
                        holder.btnCancel.setVisibility(View.VISIBLE);
                        holder.btnConfirmed.setVisibility(View.GONE);
                        holder.btnApprove.setVisibility(View.GONE);
                        holder.btnCancel.setVisibility(View.VISIBLE);
                    } else if (list.get(i).getHospital_appoinment_status().equalsIgnoreCase("Done")) {
                        holder.btnComplete.setVisibility(View.VISIBLE);
                        holder.btnConfirmed.setVisibility(View.GONE);
                        holder.btnApprove.setVisibility(View.GONE);
                    }

                } else {

                    if (list.get(i).getStatus().equalsIgnoreCase("Approved")) {
                        holder.btnConfirmed.setVisibility(View.GONE);
                        holder.btnApprove.setVisibility(View.VISIBLE);
                        holder.btnPending.setVisibility(View.GONE);
                        holder.iv_video.setVisibility(View.VISIBLE);
                        holder.iv_chat.setVisibility(View.VISIBLE);


                    } else if (list.get(i).getStatus().equalsIgnoreCase("Pending")) {
                        holder.btnPending.setVisibility(View.VISIBLE);
                        holder.btnConfirmed.setVisibility(View.VISIBLE);
                        holder.btnApprove.setVisibility(View.GONE);

                    } else if (list.get(i).getStatus().equalsIgnoreCase("Reject")) {
                        holder.btnCancel.setVisibility(View.VISIBLE);
                        holder.btnConfirmed.setVisibility(View.GONE);
                        holder.btnApprove.setVisibility(View.GONE);

                    } else if (list.get(i).getStatus().equalsIgnoreCase("canceled")) {
                        holder.btnCancel.setVisibility(View.VISIBLE);
                        holder.btnConfirmed.setVisibility(View.GONE);
                        holder.btnApprove.setVisibility(View.GONE);
                        holder.btnCancel.setVisibility(View.VISIBLE);
                    } else if (list.get(i).getStatus().equalsIgnoreCase("Done")) {
                        holder.btnComplete.setVisibility(View.VISIBLE);
                        holder.btnConfirmed.setVisibility(View.GONE);
                        holder.btnApprove.setVisibility(View.GONE);
                    }
                }
            }
        }
        holder.btnConfirmed.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (MySharedPreferences.getMySharedPreferences().getAccositedType().equalsIgnoreCase("Hospital")) {
                    if (list.get(i).getConferanceUserId().equalsIgnoreCase(id)) {
                        if (list.get(i).getConf_hospital_id().equalsIgnoreCase("")) {
                            if (list.get(i).getHospital_appoinment_status().equals("Pending")) {
                                view.getContext().startActivity(new Intent(context, MakeAnAppoimentActivity.class)
                                        .putExtra("NAME", list.get(i).getPatientName())
                                        .putExtra("DATE_TIME", list.get(i).getAppointmentDatetime())
                                        .putExtra("COMMENT", list.get(i).getComment())
                                        .putExtra("CONFERENCE_HOSPITAL_ID", list.get(i).getConf_hospital_id())
                                        .putExtra("HOSPITAL_ID", list.get(i).getHospital_id())
                                        .putExtra("Conference_call", list.get(i).getConferanceCall())
                                        .putExtra("Paymentid", list.get(i).getPayment_id())
                                        .putExtra("Conference_user_id", list.get(i).getConferanceUserId())
                                        .putExtra("ID", list.get(i).getId()));
                                AppUtils.startFromRightToLeft(context);
                            }

                        } else {
                            if (list.get(i).getHospital_appoinment_conf_status().equals("Pending")) {
                                view.getContext().startActivity(new Intent(context, MakeAnAppoimentActivity.class)
                                        .putExtra("NAME", list.get(i).getPatientName())
                                        .putExtra("DATE_TIME", list.get(i).getAppointmentDatetime())
                                        .putExtra("COMMENT", list.get(i).getComment())
                                        .putExtra("Paymentid", list.get(i).getPayment_id())
                                        .putExtra("Conference_call", list.get(i).getConferanceCall())
                                        .putExtra("Conference_user_id", list.get(i).getConferanceUserId())
                                        .putExtra("ID", list.get(i).getId())
                                        .putExtra("CONFERENCE_HOSPITAL_ID", list.get(i).getConf_hospital_id())
                                        .putExtra("HOSPITAL_ID", list.get(i).getHospital_id()));

                                AppUtils.startFromRightToLeft(context);
                            }
                        }
                    } else {
                        if (list.get(i).getHospital_appoinment_status().equals("Pending")) {
                            view.getContext().startActivity(new Intent(context, MakeAnAppoimentActivity.class)
                                    .putExtra("NAME", list.get(i).getPatientName())
                                    .putExtra("DATE_TIME", list.get(i).getAppointmentDatetime())
                                    .putExtra("COMMENT", list.get(i).getComment())
                                    .putExtra("Conference_call", list.get(i).getConferanceCall())
                                    .putExtra("CONFERENCE_HOSPITAL_ID", list.get(i).getConf_hospital_id())
                                    .putExtra("Paymentid", list.get(i).getPayment_id())
                                    .putExtra("HOSPITAL_ID", list.get(i).getHospital_id())
                                    .putExtra("Conference_user_id", list.get(i).getConferanceUserId())
                                    .putExtra("ID", list.get(i).getId()));
                            AppUtils.startFromRightToLeft(context);
                        }

                    }
                } else {
                    if (list.get(i).getConferanceUserId().equalsIgnoreCase(id)) {
                        if (list.get(i).getConferdoctorstatus().equals("Pending")) {
                            view.getContext().startActivity(new Intent(context, MakeAnAppoimentActivity.class)
                                    .putExtra("NAME", list.get(i).getPatientName())
                                    .putExtra("DATE_TIME", list.get(i).getAppointmentDatetime())
                                    .putExtra("COMMENT", list.get(i).getComment())
                                    .putExtra("Paymentid", list.get(i).getPayment_id())
                                    .putExtra("Conference_call", list.get(i).getConferanceCall())
                                    .putExtra("Conference_user_id", list.get(i).getConferanceUserId())
                                    .putExtra("ID", list.get(i).getId())
                                    .putExtra("CONFERENCE_HOSPITAL_ID", list.get(i).getConf_hospital_id())
                                    .putExtra("HOSPITAL_ID", list.get(i).getHospital_id()));

                            AppUtils.startFromRightToLeft(context);
                        }

                    } else {
                        if (list.get(i).getStatus().equals("Pending")) {
                            view.getContext().startActivity(new Intent(context, MakeAnAppoimentActivity.class)
                                    .putExtra("NAME", list.get(i).getPatientName())
                                    .putExtra("DATE_TIME", list.get(i).getAppointmentDatetime())
                                    .putExtra("COMMENT", list.get(i).getComment())
                                    .putExtra("Conference_call", list.get(i).getConferanceCall())
                                    .putExtra("Conference_user_id", list.get(i).getConferanceUserId())
                                    .putExtra("Paymentid", list.get(i).getPayment_id())
                                    .putExtra("CONFERENCE_HOSPITAL_ID", list.get(i).getConf_hospital_id())
                                    .putExtra("HOSPITAL_ID", list.get(i).getHospital_id())
                                    .putExtra("ID", list.get(i).getId()));
                            AppUtils.startFromRightToLeft(context);
                        }

                    }
                }
            }
        });
        holder.iv_chat.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onMenuselection.onClick_Radio(i, "Chat");
            }
        });
        holder.iv_video.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
            //      onMenuselection.onClick_Radio(i,"Video");
               datedifference(i);
            }
        });
    }

    private void datedifference(int position) {
        int a = 0;
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String currentDateandTime = sdf.format(new Date());
        date2 = null;
        try {
            date2 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse(currentDateandTime);
            date2.getMinutes();

        } catch (ParseException e) {
            e.printStackTrace();
        }
        String sDate1 = list.get(position).getAppointmentDatetime();
        date1 = null;
        try {
            date1 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse(sDate1);
        } catch (ParseException e) {
            e.printStackTrace();
        }
        String sDate3 = list.get(position).getNewtime();
        date3 = null;
        try {
            date3 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse(sDate3);

        } catch (ParseException e) {
            e.printStackTrace();
        }

        if (date2.getTime() >= date1.getTime() && date2.getTime() <= date3.getTime()) {
            onMenuselection.onClick_Radio(position, "video");
        } else {
            cardwallet.txtTitle.setText("Time");
            cardwallet.txtTerms.setText("Video call will active on " + list.get(position).getAppointmentDatetime());
            cardwallet.btnOk.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    cardwallet.dismiss();
                }
            });
            cardwallet.show();
        }

    }


    @Override
    public int getItemCount() {
        return list.size();
    }


    public class MyViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {
        @BindView(R.id.txt_patient_name)
        AppCompatTextView txtPatientName;
        @BindView(R.id.txt_time)
        AppCompatTextView txtTime;
        @BindView(R.id.txt_address)
        AppCompatTextView txtAddress;
        @BindView(R.id.btn_pending)
        AppCompatTextView btnPending;
        @BindView(R.id.iv_video)
        AppCompatImageView iv_video;
        @BindView(R.id.iv_chat)
        AppCompatImageView iv_chat;
        @BindView(R.id.btn_cancel)
        AppCompatTextView btnCancel;
        @BindView(R.id.btn_confirmed)
        AppCompatTextView btnConfirmed;
        @BindView(R.id.btn_complete)
        AppCompatTextView btnComplete;
        @BindView(R.id.btn_approve)
        AppCompatTextView btnApprove;
        @BindView(R.id.txt_date)
        AppCompatTextView txtDate;
        @BindView(R.id.txt_roomname)
        AppCompatTextView txt_roomname;
        @BindView(R.id.txt_conference)
        AppCompatTextView txt_conference;
        @BindView(R.id.txt_cancel_coment)
        AppCompatTextView txt_cancel_coment;


        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            ButterKnife.bind(this, itemView);
            itemView.setOnClickListener(this);
            btnPending.setVisibility(View.GONE);
            btnConfirmed.setVisibility(View.GONE);
        }

        @Override
        public void onClick(View v) {
            if (onItemClickLister != null) {
                onItemClickLister.itemClicked(v, getAdapterPosition());
            }
        }
    }
}
