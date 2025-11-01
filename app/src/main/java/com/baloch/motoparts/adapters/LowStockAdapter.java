package com.baloch.motoparts.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.baloch.motoparts.R;
import com.baloch.motoparts.models.Part;

import java.util.List;

public class LowStockAdapter extends RecyclerView.Adapter<LowStockAdapter.ViewHolder> {

    private List<Part> parts;

    public LowStockAdapter(List<Part> parts) {
        this.parts = parts;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_low_stock, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        Part part = parts.get(position);

        holder.tvPartName.setText(part.getName());
        holder.tvBrand.setText("Brand: " + part.getBrand());
        holder.tvCategory.setText("Category: " + part.getCategory());
        holder.tvCurrentStock.setText("Current: " + part.getQuantity());
        holder.tvReorderLevel.setText("Reorder: " + part.getReorderLevel());

        // Show warning if stock is critically low
        int shortage = part.getReorderLevel() - part.getQuantity();
        holder.tvShortage.setText("⚠ Shortage: " + shortage + " units");

        if (shortage > part.getReorderLevel() / 2) {
            holder.tvShortage.setTextColor(0xFFDD0000); // Red for critical
        } else {
            holder.tvShortage.setTextColor(0xFFFF9800); // Orange for warning
        }
    }

    @Override
    public int getItemCount() {
        return parts.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvPartName, tvBrand, tvCategory, tvCurrentStock, tvReorderLevel, tvShortage;

        public ViewHolder(View itemView) {
            super(itemView);
            tvPartName = itemView.findViewById(R.id.tv_part_name);
            tvBrand = itemView.findViewById(R.id.tv_brand);
            tvCategory = itemView.findViewById(R.id.tv_category);
            tvCurrentStock = itemView.findViewById(R.id.tv_current_stock);
            tvReorderLevel = itemView.findViewById(R.id.tv_reorder_level);
            tvShortage = itemView.findViewById(R.id.tv_shortage);
        }
    }
}