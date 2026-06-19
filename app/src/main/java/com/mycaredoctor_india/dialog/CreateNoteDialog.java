package com.mycaredoctor_india.dialog;

import android.app.Dialog;
import android.content.Context;
import androidx.appcompat.widget.AppCompatEditText;
import androidx.appcompat.widget.AppCompatTextView;
import android.view.View;
import android.view.Window;

import com.mycaredoctor_india.R;

import java.util.Objects;


public class CreateNoteDialog extends Dialog {

    private Context context;

    public AppCompatEditText edtWriteNote;
    public AppCompatTextView btnWriteNote,btnCancel;

    public CreateNoteDialog(Context context) {
        super(context);
        this.context = context;
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.dialog_create_note);
        View v = Objects.requireNonNull(getWindow()).getDecorView();
        v.setBackgroundResource(android.R.color.transparent);
        setCanceledOnTouchOutside(false);
        setCancelable(false);

        edtWriteNote = findViewById(R.id.edt_write_note);
        btnWriteNote = findViewById(R.id.btn_write_note);
        btnCancel = findViewById(R.id.btn_cancel);

    }
}
