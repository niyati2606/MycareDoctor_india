package com.mycaredoctor_india.dialog;

import android.app.Dialog;
import android.content.Context;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.LinearLayout;

import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.AppCompatEditText;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.recyclerview.widget.RecyclerView;

import com.mycaredoctor_india.R;

import java.util.Objects;

public class EprescriptionDialog extends Dialog {
    private Context context;

    public AppCompatEditText et_comments;
    public AppCompatTextView txt_title,txt_starttime,txt_end;
    public AppCompatButton btnOk, btn_cancel;
    public LinearLayout li_enddate,li_startdate;
    public AppCompatImageView ivplus;
    public RecyclerView recycle_medicine;
    public EprescriptionDialog(Context context) {
        super(context);
        this.context = context;
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.dialog_eprescription);
        View v = Objects.requireNonNull(getWindow()).getDecorView();
       // dialog.getWindow().setFlags(LayoutParams.FLAG_FULLSCREEN, LayoutParams.FLAG_FULLSCREEN);

        v.setBackgroundResource(android.R.color.transparent);
        setCanceledOnTouchOutside(false);
        setCancelable(false);
        et_comments = findViewById(R.id.et_comments);
        recycle_medicine=findViewById(R.id.recycle_medicine);
        btnOk = findViewById(R.id.btnOk);
        btn_cancel = findViewById(R.id.btn_cancel);
        txt_title = findViewById(R.id.txt_title);
        txt_starttime= findViewById(R.id.txt_starttime);
        txt_end=findViewById(R.id.txt_end);
        ivplus=findViewById(R.id.ivplus);
        li_enddate=findViewById(R.id.li_enddate);
        li_startdate=findViewById(R.id.li_startdate);
    }
}

