package com.mycaredoctor_india.dialog;

import android.app.Dialog;
import android.content.Context;
import androidx.appcompat.widget.AppCompatTextView;
import android.view.View;
import android.view.Window;

import com.mycaredoctor_india.R;


import java.util.Objects;

public class ActionDialog extends Dialog {

    private Context context;

    public AppCompatTextView txt_group,txt_single,txt_cancel;

    public ActionDialog(Context context) {
        super(context);
        this.context = context;
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.dialog_action);
        View v = Objects.requireNonNull(getWindow()).getDecorView();
        v.setBackgroundResource(android.R.color.transparent);
        setCanceledOnTouchOutside(false);
        setCancelable(false);
        txt_group = findViewById(R.id.txt_group);
        txt_single = findViewById(R.id.txt_single);
        txt_cancel = findViewById(R.id.txt_cancel);

 txt_cancel.setOnClickListener(new View.OnClickListener() {
     @Override
     public void onClick(View v) {
         dismiss();
     }
 });

    }
}
