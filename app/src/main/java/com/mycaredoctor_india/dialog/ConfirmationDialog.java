package com.mycaredoctor_india.dialog;

import android.app.Dialog;
import android.content.Context;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.AppCompatTextView;
import android.view.View;
import android.view.Window;

import com.mycaredoctor_india.R;


import java.util.Objects;

public class ConfirmationDialog extends Dialog {


    public AppCompatTextView txtTitle;
   public AppCompatButton btnOk,btcancel;
    public ConfirmationDialog(Context context) {
        super(context);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.dialog_confirm);
        View v = Objects.requireNonNull(getWindow()).getDecorView();
        v.setBackgroundResource(android.R.color.transparent);
        setCanceledOnTouchOutside(false);
        setCancelable(false);

        btnOk = findViewById(R.id.btnOk);
        btcancel = findViewById(R.id.bt_cancel);
        txtTitle = findViewById(R.id.txt_title);



    }
}

