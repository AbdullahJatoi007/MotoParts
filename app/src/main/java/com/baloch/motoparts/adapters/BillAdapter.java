package com.baloch.motoparts.adapters;

import android.text.TextWatcher;
import android.text.Editable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.baloch.motoparts.R;
import com.baloch.motoparts.models.BillItem;

import java.util.List;
import java.util.Locale;

public class BillAdapter extends RecyclerView.Adapter<BillAdapter.ViewHolder> {

    private List<BillItem> items;
    private OnTotalChangedListener onTotalChangedListener;

    public BillAdapter(List<BillItem> items) {
        this.items = items;
    }

    /**
     * Interface to notify when total changes
     */
    public interface OnTotalChangedListener {
        void onTotalChanged();
    }

    public void setOnTotalChangedListener(OnTotalChangedListener listener) {
        this.onTotalChangedListener = listener;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_bill, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        BillItem item = items.get(position);

        // Set part details
        holder.tvPartName.setText(item.getPartName());
        holder.tvPrice.setText("Rs. " + item.getPrice());
        holder.etQuantity.setText(String.valueOf(item.getQuantity()));

        // Update total display
        updateItemTotal(holder);

        // Quantity change listener
        holder.etQuantity.removeTextChangedListener(holder.textWatcher);
        holder.textWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (!s.toString().isEmpty()) {
                    try {
                        int qty = Integer.parseInt(s.toString());
                        item.setQuantity(qty);
                        updateItemTotal(holder);
                        if (onTotalChangedListener != null) {
                            onTotalChangedListener.onTotalChanged();
                        }
                    } catch (NumberFormatException e) {
                        // Invalid input
                    }
                }
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        };
        holder.etQuantity.addTextChangedListener(holder.textWatcher);

        // Remove button click listener
        holder.btnRemove.setOnClickListener(v -> {
            items.remove(position);
            notifyDataSetChanged();
            if (onTotalChangedListener != null) {
                onTotalChangedListener.onTotalChanged();
            }
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    /**
     * Update the total amount display for an item
     */
    private void updateItemTotal(ViewHolder holder) {
        double total = holder.etQuantity.getText().toString().isEmpty() ? 0 :
                Double.parseDouble(holder.etQuantity.getText().toString()) *
                        Double.parseDouble(holder.tvPrice.getText().toString().replace("Rs. ", ""));
        holder.tvTotal.setText("Total: Rs. " + String.format(Locale.US, "%.2f", total));
    }

    /**
     * ViewHolder class for RecyclerView
     */
    public static class ViewHolder extends RecyclerView.ViewHolder {
        public TextView tvPartName, tvPrice, tvTotal;
        public EditText etQuantity;
        public Button btnRemove;
        public TextWatcher textWatcher;

        public ViewHolder(View itemView) {
            super(itemView);
            tvPartName = itemView.findViewById(R.id.tv_bill_part_name);
            tvPrice = itemView.findViewById(R.id.tv_bill_price);
            tvTotal = itemView.findViewById(R.id.tv_bill_total);
            etQuantity = itemView.findViewById(R.id.et_bill_quantity);
            btnRemove = itemView.findViewById(R.id.btn_remove_item);
        }
    }
}