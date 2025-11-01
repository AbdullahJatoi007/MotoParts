package com.baloch.motoparts.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.baloch.motoparts.BillHistoryActivity;
import com.baloch.motoparts.R;

import java.util.List;

public class BillHistoryAdapter extends RecyclerView.Adapter<BillHistoryAdapter.ViewHolder> {

    private List<BillHistoryActivity.BillRecord> bills;

    public BillHistoryAdapter(List<BillHistoryActivity.BillRecord> bills) {
        this.bills = bills;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_bill_history, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        BillHistoryActivity.BillRecord bill = bills.get(position);

        holder.tvDate.setText("📅 " + bill.date);
        holder.tvBillName.setText("📄 " + bill.billName);
        holder.tvTotalItems.setText("Total: " + bill.totalItems + " items");
        holder.tvUpdated.setText("✓ Updated: " + bill.itemsUpdated);
        holder.tvCreated.setText("+ Created: " + bill.itemsCreated);
    }

    @Override
    public int getItemCount() {
        return bills.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvDate, tvBillName, tvTotalItems, tvUpdated, tvCreated;

        public ViewHolder(View itemView) {
            super(itemView);
            tvDate = itemView.findViewById(R.id.tv_bill_date);
            tvBillName = itemView.findViewById(R.id.tv_bill_name);
            tvTotalItems = itemView.findViewById(R.id.tv_total_items);
            tvUpdated = itemView.findViewById(R.id.tv_updated_count);
            tvCreated = itemView.findViewById(R.id.tv_created_count);
        }
    }
}