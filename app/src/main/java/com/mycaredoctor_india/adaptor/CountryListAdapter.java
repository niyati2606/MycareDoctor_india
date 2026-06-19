package com.mycaredoctor_india.adaptor;


import android.annotation.SuppressLint;
import android.content.Context;
import androidx.core.content.ContextCompat;
import androidx.appcompat.widget.AppCompatTextView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;


import com.mycaredoctor_india.model.CountryResponse.CountryList;
import com.mycaredoctor_india.R;


import java.util.List;

public class CountryListAdapter extends BaseAdapter {

    private Context context;
    private List<CountryList> countryList;

    public CountryListAdapter(Context context, List<CountryList> countryList) {
        this.context = context;
        this.countryList = countryList;
    }

    @Override
    public int getCount() {
        return countryList.size() +1 ;
    }

    @Override
    public Object getItem(int position) {
        return countryList.get(position);
    }

    @Override
    public long getItemId(int position) {
        return 0;
    }

    public View getView(int position, View convertView, ViewGroup parent) {
        CountryList list = null;
        if (position > 0) {
            list = countryList.get(position - 1);
        }
        @SuppressLint("ViewHolder")
        View view = LayoutInflater.from(context).inflate(R.layout.spinner_list, parent, false);
        AppCompatTextView tvCatName = view.findViewById(R.id.tvSpinnerSecItem);

        if (position == 0) {
         //   tvCatName.setText(countryList.get(position).getName());
            tvCatName.setText(R.string.select_country);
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
