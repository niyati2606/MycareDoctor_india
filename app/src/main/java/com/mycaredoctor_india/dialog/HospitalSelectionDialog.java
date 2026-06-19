package com.mycaredoctor_india.dialog;

import android.app.Dialog;
import android.content.Context;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.recyclerview.widget.RecyclerView;
import android.view.View;
import android.view.Window;


import com.mycaredoctor_india.R;

import java.util.Objects;


public class HospitalSelectionDialog extends Dialog {

    private Context context;

    public RecyclerView lstHospital;
    public AppCompatTextView btnCancel ,btnSubmit ,txtNoData;

    public HospitalSelectionDialog(Context context) {
        super(context);
        this.context = context;
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.dialog_hospital_selection);
        View v = Objects.requireNonNull(getWindow()).getDecorView();
        v.setBackgroundResource(android.R.color.transparent);
        setCanceledOnTouchOutside(false);
        setCancelable(false);

        lstHospital = findViewById(R.id.lstHospital);
        btnCancel = findViewById(R.id.btn_cancel);
        btnSubmit = findViewById(R.id.btn_submit);
        txtNoData = findViewById(R.id.txt_no_data);

    }
}
