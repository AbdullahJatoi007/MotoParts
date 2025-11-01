package com.baloch.motoparts.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.baloch.motoparts.R;
import com.baloch.motoparts.models.Transaction;  // ✅ CORRECT IMPORT from models package

import java.util.List;

public class TransactionAdapter extends RecyclerView.Adapter<TransactionAdapter.ViewHolder> {

    private List<Transaction> transactions;

    public TransactionAdapter(List<Transaction> transactions) {
        this.transactions = transactions;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_transaction, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        Transaction transaction = transactions.get(position);

        // Set transaction details
        holder.tvBillNumber.setText("Bill: " + transaction.getBillNumber());
        holder.tvDate.setText("Date: " + transaction.getDate());
        holder.tvTotal.setText("Total: Rs. " + String.format("%.2f", transaction.getTotalAmount()));
        holder.tvItems.setText("Items: " + transaction.getItems().size());
    }

    @Override
    public int getItemCount() {
        return transactions.size();
    }

    /**
     * ViewHolder class for RecyclerView
     */
    public static class ViewHolder extends RecyclerView.ViewHolder {
        public TextView tvBillNumber, tvDate, tvTotal, tvItems;

        public ViewHolder(View itemView) {
            super(itemView);
            tvBillNumber = itemView.findViewById(R.id.tv_trans_bill_no);
            tvDate = itemView.findViewById(R.id.tv_trans_date);
            tvTotal = itemView.findViewById(R.id.tv_trans_total);
            tvItems = itemView.findViewById(R.id.tv_trans_items);
        }
    }
}