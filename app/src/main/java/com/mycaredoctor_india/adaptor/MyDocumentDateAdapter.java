package com.mycaredoctor_india.adaptor;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.mycaredoctor_india.R;
import com.mycaredoctor_india.model.DocumentDataListResponse.DocumentDataList;
import com.mycaredoctor_india.model.DocumentDataListResponse.DocumentListModel;

import java.util.ArrayList;
import java.util.List;

import butterknife.BindView;
import butterknife.ButterKnife;

public class MyDocumentDateAdapter extends RecyclerView.Adapter<MyDocumentDateAdapter.MyViewHolder> {

    private final WebView webview;
    private final LinearLayout li_webvie;
    private final LinearLayout layout_document;
    private final int backflag;
    private final AppCompatTextView txtHeaderTitle;
    private final AppCompatImageView ivBackArrow;
    Context context;
    List<DocumentListModel.Datum> data;
    boolean clicked = false;

    public MyDocumentDateAdapter(Context context, List<DocumentListModel.Datum> history_list, WebView webview, LinearLayout li_webvie, LinearLayout layout_document, int backflag, AppCompatTextView txtHeaderTitle, AppCompatImageView ivBackArrow) {

        this.context = context;
        this.data = history_list;
        this.webview = webview;
        this.li_webvie = li_webvie;
        this.layout_document = layout_document;
        this.backflag = backflag;
        this.txtHeaderTitle = txtHeaderTitle;
        this.ivBackArrow = ivBackArrow;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int viewType) {
        View itemView = LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.row_prescripation, viewGroup, false);
        return new MyViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int i) {

        DocumentListModel.Datum documentlist = data.get(i);
        holder.txtDate.setText(documentlist.getDate());

        holder.layoutDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (clicked) {
                    clicked = false;
                    holder.rcvPrescripationData.setVisibility(View.GONE);
                    holder.imgPlus.setVisibility(View.VISIBLE);
                    holder.imgRemove.setVisibility(View.GONE);

                } else {
                    clicked = true;
                    data.get(i).getCategory();
                    holder.rcvPrescripationData.setLayoutManager(new LinearLayoutManager(context));
                    holder.documentAdapter = new MyDocumentAdapter(context, (ArrayList<DocumentDataList>) data.get(i).getCategory(), webview, li_webvie, layout_document,backflag,txtHeaderTitle,ivBackArrow);
                    holder.rcvPrescripationData.setAdapter(holder.documentAdapter);
                    holder.imgPlus.setVisibility(View.GONE);
                    holder.imgRemove.setVisibility(View.VISIBLE);
                    holder.rcvPrescripationData.setVisibility(View.VISIBLE);

                }
            }
        });
        holder.imgPlus.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (clicked) {
                    clicked = false;
                    holder.rcvPrescripationData.setVisibility(View.GONE);
                    holder.imgPlus.setVisibility(View.VISIBLE);
                    holder.imgRemove.setVisibility(View.GONE);

                } else {
                    clicked = true;
                    data.get(i).getCategory();
                    holder.rcvPrescripationData.setLayoutManager(new LinearLayoutManager(context));
                    holder.documentAdapter = new MyDocumentAdapter(context, (ArrayList<DocumentDataList>) data.get(i).getCategory(), webview, li_webvie, layout_document, backflag, txtHeaderTitle, ivBackArrow);
                    holder.rcvPrescripationData.setAdapter(holder.documentAdapter);
                    holder.imgPlus.setVisibility(View.GONE);
                    holder.imgRemove.setVisibility(View.VISIBLE);
                    holder.rcvPrescripationData.setVisibility(View.VISIBLE);

                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return data.size();
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {

        @BindView(R.id.txt_date)
        TextView txtDate;
        @BindView(R.id.img_plus)
        ImageView imgPlus;
        @BindView(R.id.img_remove)
        ImageView imgRemove;
        @BindView(R.id.layout_date)
        LinearLayout layoutDate;
        @BindView(R.id.rcv_prescripation_data)
        RecyclerView rcvPrescripationData;
        @BindView(R.id.row)
        RelativeLayout row;
        MyDocumentAdapter documentAdapter;


        public MyViewHolder(@NonNull View itemView) {
            super(itemView);

            ButterKnife.bind(this, itemView);
        }
    }
}

