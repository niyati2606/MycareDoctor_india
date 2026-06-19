package com.mycaredoctor_india.dialog;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import androidx.appcompat.widget.AppCompatEditText;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.appcompat.widget.AppCompatTextView;
import android.view.View;
import android.view.Window;
import android.widget.Toast;

import com.mycaredoctor_india.R;
import com.mycaredoctor_india.util.AppUtils;
import com.mycaredoctor_india.util.MySharedPreferences;

import java.util.Objects;


public class TockenDialog extends Dialog {

    private Context mContext;

    public AppCompatTextView btnOk, txtID;
    public AppCompatImageView btn_copy, btn_share;

    public TockenDialog(Context context) {
        super(context);
        this.mContext = context;
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.dialog_tocken);
        View v = Objects.requireNonNull(getWindow()).getDecorView();
        v.setBackgroundResource(android.R.color.transparent);
        setCanceledOnTouchOutside(false);
        setCancelable(false);

        btnOk = findViewById(R.id.btn_ok);
        txtID = findViewById(R.id.txt_ID);
        btn_copy = findViewById(R.id.btn_copy);
        btn_share = findViewById(R.id.btn_share);

        txtID.setText(MySharedPreferences.getMySharedPreferences().getMyCareID());

        btnOk.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismiss();
            }
        });

        btn_copy.setOnClickListener(new View.OnClickListener() {
            @SuppressLint("ObsoleteSdkInt")
            @Override
            public void onClick(View v) {
                if(android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.HONEYCOMB) {
                    android.text.ClipboardManager clipboard = (android.text.ClipboardManager) getContext().getSystemService(Context.CLIPBOARD_SERVICE);
                    clipboard.setText(AppUtils.getText(txtID));
                } else {
                    android.content.ClipboardManager clipboard = (android.content.ClipboardManager) getContext().getSystemService(Context.CLIPBOARD_SERVICE);
                    android.content.ClipData clip = android.content.ClipData.newPlainText("Copied Text", AppUtils.getText(txtID));
                    clipboard.setPrimaryClip(clip);
                    Toast.makeText(getContext(), getContext().getString(R.string.copied_text) ,Toast.LENGTH_SHORT).show();
                }
            }
        });

        btn_share.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String sendShare = "Dr." +" "+MySharedPreferences.getMySharedPreferences().getDoctorName() + " MyCare ID : "+ AppUtils.getText(txtID);
                Intent sendIntent = new Intent();
                sendIntent.setAction(Intent.ACTION_SEND);
            //    sendIntent.putExtra(Intent.EXTRA_SUBJECT,sendShare);
                sendIntent.putExtra(Intent.EXTRA_TEXT,sendShare);
                sendIntent.setType("text/plain");
                getContext().startActivity(sendIntent);
                dismiss();
            }
        });
    }
}
