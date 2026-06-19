package com.mycaredoctor_india.dialog;

import android.app.Dialog;
import android.content.Context;
import android.view.View;
import android.view.Window;

import androidx.appcompat.widget.AppCompatImageView;


import com.mycaredoctor_india.R;

import java.util.Objects;

public class DoctorProfileDialog extends Dialog {
    public AppCompatImageView imagecamera;


    public DoctorProfileDialog(Context context) {
        super(context);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.dialogprofile);
        View v = Objects.requireNonNull(getWindow()).getDecorView();
        v.setBackgroundResource(android.R.color.transparent);
        setCanceledOnTouchOutside(true);
        setCancelable(true);

        imagecamera = findViewById(R.id.imagecamera);

    }
}
