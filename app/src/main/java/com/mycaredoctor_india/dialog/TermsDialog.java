package com.mycaredoctor_india.dialog;

import android.app.Dialog;
import android.content.Context;
import androidx.appcompat.widget.AppCompatEditText;
import androidx.appcompat.widget.AppCompatTextView;
import android.view.View;
import android.view.Window;

import com.mycaredoctor_india.R;

import java.util.Objects;


public class TermsDialog extends Dialog {

    private Context context;

    public AppCompatTextView btnOk,txtTitle,txtTerms;

    public TermsDialog(Context context) {
        super(context);
        this.context = context;
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.dilog_terms);
        View v = Objects.requireNonNull(getWindow()).getDecorView();
        v.setBackgroundResource(android.R.color.transparent);
        setCanceledOnTouchOutside(true);
        setCancelable(true);

        btnOk = findViewById(R.id.btnOk);
        txtTitle = findViewById(R.id.txt_title);
        txtTerms = findViewById(R.id.txt_terms);

        btnOk.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismiss();
            }
        });


    }
}
