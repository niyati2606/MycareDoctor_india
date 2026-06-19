package com.mycaredoctor_india.dialog;

import android.app.Dialog;
import android.content.Context;
import androidx.appcompat.widget.AppCompatEditText;
import androidx.appcompat.widget.AppCompatTextView;
import android.view.View;
import android.view.Window;

import com.mycaredoctor_india.R;

import java.util.Objects;


public class EditNoteDialog extends Dialog {

    private Context context;

    public AppCompatEditText edtNote;
    public AppCompatTextView btnSubmit,btnCancel;

    public EditNoteDialog(Context context) {
        super(context);
        this.context = context;
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.dialog_edit_note);
        View v = Objects.requireNonNull(getWindow()).getDecorView();
        v.setBackgroundResource(android.R.color.transparent);
        setCanceledOnTouchOutside(false);
        setCancelable(false);

        edtNote = findViewById(R.id.edt_note);
        btnSubmit = findViewById(R.id.btn_submit);
        btnCancel = findViewById(R.id.btn_cancel);

    }
}
