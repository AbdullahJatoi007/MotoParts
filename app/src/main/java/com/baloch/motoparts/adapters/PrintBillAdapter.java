package com.baloch.motoparts.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.baloch.motoparts.R;
import com.baloch.motoparts.models.BillItem;

import java.util.List;
import java.util.Locale;

public class PrintBillAdapter extends RecyclerView.Adapter<PrintBillAdapter.ViewHolder> {

    private List<BillItem> items;

    public PrintBillAdapter(List<BillItem> items) {
        this.items = items;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_print_bill, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        BillItem item = items.get(position);

        holder.tvItemName.setText(item.getPartName());
        holder.tvQuantity.setText(String.valueOf(item.getQuantity()));
        holder.tvPrice.setText("Rs. " + String.format(Locale.US, "%.2f", item.getPrice()));
        holder.tvTotal.setText("Rs. " + String.format(Locale.US, "%.2f", item.getFinalTotal()));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvItemName, tvQuantity, tvPrice, tvTotal;

        public ViewHolder(View itemView) {
            super(itemView);
            tvItemName = itemView.findViewById(R.id.tv_item_name);
            tvQuantity = itemView.findViewById(R.id.tv_item_qty);
            tvPrice = itemView.findViewById(R.id.tv_item_price);
            tvTotal = itemView.findViewById(R.id.tv_item_total);
        }
    }
}