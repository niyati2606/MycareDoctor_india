package com.mycaredoctor_india.dialog;

import android.app.Dialog;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.view.Window;
import android.widget.ImageView;
import android.widget.TextView;

import com.mycaredoctor_india.R;

public class AppUpdateDialog extends Dialog {
    private TextView tvTitle, tvDescription, tvUpdate;
    ImageView ivClose;

    private Context context;

    String title;
    String description;
    private boolean isCancelable;


    public AppUpdateDialog(Context context, String title, String description, boolean isCancelable) {
        super(context);
        // TODO Day selector
        this.context = context;
        this.title = title;
        this.description = description;
        this.isCancelable = isCancelable;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.view_app_update);

        tvTitle = findViewById(R.id.tvTitle);
        tvDescription = findViewById(R.id.tvMessage);
        tvUpdate = findViewById(R.id.tvUpdateNow);


        if (!TextUtils.isEmpty(title))
            tvTitle.setText(title);
        else
            tvTitle.setVisibility(View.GONE);


        if (!TextUtils.isEmpty(description))
            tvDescription.setText(description);
        else
            tvDescription.setVisibility(View.GONE);

        tvUpdate.setOnClickListener(view -> {
            // getPackageName() from Context or Activity object
            final String appPackageName = context.getPackageName();
            try {
                context.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=" + appPackageName)));
            } catch (ActivityNotFoundException activityNotFoundException) {
                context.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=" + appPackageName)));
            }
        });

    }
}