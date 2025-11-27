package com.example.tagaato;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class CoinProfileAdapter extends RecyclerView.Adapter<CoinProfileAdapter.PaymentViewHolder> {

    private List<Coinprofilemodel> payments;

    public CoinProfileAdapter(List<Coinprofilemodel> payments) {
        this.payments = payments;
    }

    @NonNull
    @Override
    public PaymentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_payment, parent, false);
        return new PaymentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PaymentViewHolder holder, int position) {
        Coinprofilemodel payment = payments.get(position);

        // Display package name or coin change amount
        holder.number.setText(payment.getAmount());

        // Display date and time separately if available
        holder.date.setText(payment.getDate());
        holder.time.setText(payment.getTime());
    }

    @Override
    public int getItemCount() {
        return payments.size();
    }

    public static class PaymentViewHolder extends RecyclerView.ViewHolder {
        TextView number, date, time;

        public PaymentViewHolder(@NonNull View itemView) {
            super(itemView);
            number = itemView.findViewById(R.id.number);
            date = itemView.findViewById(R.id.date);
            time = itemView.findViewById(R.id.time);
        }
    }
}
