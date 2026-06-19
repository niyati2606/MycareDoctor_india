package com.mycaredoctor_india.dialog;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.view.View;
import android.view.Window;

import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.AppCompatEditText;
import androidx.appcompat.widget.AppCompatTextView;

import com.mycaredoctor_india.R;

import java.util.Objects;

public class CommentDialog extends Dialog {
    private Context context;

    public AppCompatEditText et_comments;
    public AppCompatTextView txt_title;
    public AppCompatButton btnOk, btn_cancel;

    public CommentDialog(Context context) {
        super(context);
        this.context = context;
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.dialog_comment);
        View v = Objects.requireNonNull(getWindow()).getDecorView();
        v.setBackgroundResource(android.R.color.transparent);
        setCanceledOnTouchOutside(false);
        setCancelable(false);

        et_comments = findViewById(R.id.et_comments);
        btnOk = findViewById(R.id.btnOk);
        btn_cancel = findViewById(R.id.btn_cancel);
        txt_title = findViewById(R.id.txt_title);

    }
}
