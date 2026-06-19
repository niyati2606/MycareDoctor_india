package com.mycaredoctor_india.adaptor;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;


import com.mycaredoctor_india.model.WalletResponse.Transaction;
import com.mycaredoctor_india.R;

import java.util.ArrayList;

import butterknife.BindView;
import butterknife.ButterKnife;

public class PaymentAdapter extends RecyclerView.Adapter<PaymentAdapter.MyViewHolder> {

    Context context;
    ArrayList<Transaction> list;

    public PaymentAdapter(Context context, ArrayList<Transaction> list){

        this.context=context;
        this.list=list;

    }
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {

        return new MyViewHolder(LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.item_payment,
                viewGroup, false));
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int i) {
      //  holder.imgArrow.setImageResource(list.get(i).getImage());

        if (list.get(i).getTransectinType().equalsIgnoreCase("CR")){
            holder.txtPaymentName.setText("Received from"+" "+list.get(i).getName());
        }else
            holder.txtPaymentName.setText(list.get(i).getName());

        holder.txtPrice.setText("₹"+list.get(i).getTransactionAmount());
        holder.txtPaymentDate.setText(list.get(i).getCreated());

    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {

        @BindView(R.id.img_arrow)
        AppCompatImageView imgArrow;
        @BindView(R.id.txt_price)
        AppCompatTextView txtPrice;
        @BindView(R.id.txt_payment_name)
        AppCompatTextView txtPaymentName;
        @BindView(R.id.txt_payment_date)
        AppCompatTextView txtPaymentDate;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            ButterKnife.bind(this,itemView);

        }
    }
}
