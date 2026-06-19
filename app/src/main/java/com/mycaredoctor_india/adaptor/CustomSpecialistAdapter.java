package com.mycaredoctor_india.adaptor;

import android.annotation.SuppressLint;
import android.content.Context;
import androidx.core.content.ContextCompat;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.mycaredoctor_india.R;

public class CustomSpecialistAdapter extends BaseAdapter {
    Context context;
    String[] list;
    LayoutInflater inflter;

    public CustomSpecialistAdapter(Context applicationContext, String[] list) {
        this.context = applicationContext;
        this.list = list;
        inflter = (LayoutInflater.from(applicationContext));
    }

    @Override
    public int getCount() {
        return list.length;
    }

    @Override
    public Object getItem(int i) {
        return null;
    }

    @Override
    public long getItemId(int i) {
        return 0;
    }

    @SuppressLint("ViewHolder")
    @Override
    public View getView(int i, View view, ViewGroup viewGroup) {
        if (i > 0) {
           // list.get(i-1);
        }
        view = inflter.inflate(R.layout.spinner_custom_layout, null);
        TextView names = view.findViewById(R.id.textView);

        if (i == 0) {
            names.setText("Select Specialist");
            names.setEnabled(false);
            names.setClickable(false);
            names.setFocusable(false);
            names.setTextColor(ContextCompat.getColor(context, R.color.lightgrey));
        } else {
            if (list[i] != null)
                names.setText(list[i]);
            names.setTextColor(ContextCompat.getColor(context, R.color.lightgrey));
        }

        return view;
    }
}