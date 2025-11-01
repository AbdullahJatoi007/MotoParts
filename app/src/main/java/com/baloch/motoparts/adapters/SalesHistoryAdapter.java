package com.baloch.motoparts.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.baloch.motoparts.R;
import com.baloch.motoparts.models.Transaction;

import java.util.List;
import java.util.Locale;

public class SalesHistoryAdapter extends RecyclerView.Adapter<SalesHistoryAdapter.ViewHolder> {

    private List<Transaction> transactions;

    public SalesHistoryAdapter(List<Transaction> transactions) {
        this.transactions = transactions;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_sales_history, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        Transaction transaction = transactions.get(position);

        holder.tvBillNumber.setText("Bill #: " + transaction.getBillNumber());
        holder.tvCustomerName.setText("Customer: " + transaction.getCustomerName());
        holder.tvDate.setText("Date: " + transaction.getDate());
        holder.tvTotalAmount.setText("Rs. " + String.format(Locale.US, "%.2f", transaction.getTotalAmount()));
        holder.tvItems.setText("Items: " + transaction.getItems().size());

        // Show cash received if available
        if (transaction.getCashReceived() > 0) {
            holder.tvCashDetails.setText(
                    "Cash: Rs. " + String.format(Locale.US, "%.2f", transaction.getCashReceived()) +
                            " | Change: Rs. " + String.format(Locale.US, "%.2f", transaction.getChangeAmount())
            );
            holder.tvCashDetails.setVisibility(View.VISIBLE);
        } else {
            holder.tvCashDetails.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return transactions.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvBillNumber, tvCustomerName, tvDate, tvTotalAmount, tvItems, tvCashDetails;

        public ViewHolder(View itemView) {
            super(itemView);
            tvBillNumber = itemView.findViewById(R.id.tv_bill_number);
            tvCustomerName = itemView.findViewById(R.id.tv_customer_name);
            tvDate = itemView.findViewById(R.id.tv_date);
            tvTotalAmount = itemView.findViewById(R.id.tv_total_amount);
            tvItems = itemView.findViewById(R.id.tv_items);
            tvCashDetails = itemView.findViewById(R.id.tv_cash_details);
        }
    }
}