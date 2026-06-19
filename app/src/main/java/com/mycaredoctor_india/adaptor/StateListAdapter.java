package com.mycaredoctor_india.adaptor;


import android.annotation.SuppressLint;
import android.content.Context;
import androidx.core.content.ContextCompat;
import androidx.appcompat.widget.AppCompatTextView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;

import com.mycaredoctor_india.model.StateResponse.StateList;
import com.mycaredoctor_india.R;
import com.mycaredoctor_india.onclick_listener.SendStateListItem;

import java.util.List;

public class StateListAdapter extends BaseAdapter {

    private  SendStateListItem sendStateListItem;
    private Context context;
    private List<StateList> stateList;

    public StateListAdapter(Context context, List<StateList> stateList) {
        this.context = context;
        this.stateList = stateList;
    }

    @Override
    public int getCount() {
        return stateList.size() + 1 ;
    }

    @Override
    public Object getItem(int position) {
        return null;
    }

    @Override
    public long getItemId(int position) {
        return 0;
    }

    public View getView(int position, View convertView, ViewGroup parent) {
        StateList list = null;
      try {
          if (position > 0) {
              list = stateList.get(position - 1);
          }
      }catch (Exception e)
      {}

        @SuppressLint("ViewHolder")
        View view = LayoutInflater.from(context).inflate(R.layout.spinner_list, parent, false);
        AppCompatTextView tvCatName = view.findViewById(R.id.tvSpinnerSecItem);

        if (position == 0) {
         //   tvCatName.setText(stateList.get(position).getName());
            tvCatName.setText(R.string.select_state);
            tvCatName.setEnabled(false);
            tvCatName.setClickable(false);
            tvCatName.setFocusable(false);
            tvCatName.setTextColor(ContextCompat.getColor(context, R.color.colorAccent));
        } else {
            if (list != null)
                tvCatName.setText(list.getName());
            tvCatName.setTextColor(ContextCompat.getColor(context, R.color.black));

        }
        return view;
    }

}
