package com.baloch.motoparts.adapters;

import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.baloch.motoparts.R;
import com.baloch.motoparts.models.UploadBillItem;

import java.util.List;
import java.util.Locale;

public class UploadBillAdapter extends RecyclerView.Adapter<UploadBillAdapter.ViewHolder> {

    private List<UploadBillItem> items;

    public UploadBillAdapter(List<UploadBillItem> items) {
        this.items = items;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_upload_bill, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        UploadBillItem item = items.get(position);

        holder.tvPartName.setText(item.getPartName());
        if (holder.tvBrand != null) {
            holder.tvBrand.setText("Brand: " + item.getBrand());
        }
        if (holder.tvCategory != null) {
            holder.tvCategory.setText("Category: " + item.getCategory());
        }
        holder.etQuantity.setText(String.valueOf(item.getQuantity()));
        holder.etCostPrice.setText(String.format(Locale.US, "%.2f", item.getCostPrice()));

        // Quantity change listener
        holder.etQuantity.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (!s.toString().isEmpty()) {
                    try {
                        int qty = Integer.parseInt(s.toString());
                        item.setQuantity(qty);
                    } catch (NumberFormatException e) {
                        // Invalid input
                    }
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Cost price change listener
        holder.etCostPrice.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (!s.toString().isEmpty()) {
                    try {
                        double price = Double.parseDouble(s.toString());
                        item.setCostPrice(price);
                    } catch (NumberFormatException e) {
                        // Invalid input
                    }
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Remove button
        holder.btnRemove.setOnClickListener(v -> {
            items.remove(position);
            notifyDataSetChanged();
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvPartName, tvBrand, tvCategory;
        EditText etQuantity, etCostPrice;
        Button btnRemove;

        public ViewHolder(View itemView) {
            super(itemView);
            tvPartName = itemView.findViewById(R.id.tv_part_name);
            tvBrand = itemView.findViewById(R.id.tv_brand);
            tvCategory = itemView.findViewById(R.id.tv_category);
            etQuantity = itemView.findViewById(R.id.et_upload_quantity);
            etCostPrice = itemView.findViewById(R.id.et_cost_price);
            btnRemove = itemView.findViewById(R.id.btn_remove_upload_item);
        }
    }
}