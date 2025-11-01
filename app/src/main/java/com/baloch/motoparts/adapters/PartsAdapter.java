package com.baloch.motoparts.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.recyclerview.widget.RecyclerView;

import com.baloch.motoparts.R;
import com.baloch.motoparts.models.Part;
import com.google.firebase.database.DatabaseReference;

import java.util.List;

public class PartsAdapter extends RecyclerView.Adapter<PartsAdapter.ViewHolder> {

    private List<Part> parts;
    private Context context;
    private DatabaseReference mDatabase;

    public PartsAdapter(List<Part> parts, Context context, DatabaseReference mDatabase) {
        this.parts = parts;
        this.context = context;
        this.mDatabase = mDatabase;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_part, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        Part part = parts.get(position);

        // Set part details
        holder.tvName.setText(part.getName());
        holder.tvCategory.setText("Category: " + part.getCategory());
        holder.tvBrand.setText("Brand: " + part.getBrand());
        holder.tvPrice.setText("Price: Rs. " + part.getWholesalePrice());
        holder.tvQuantity.setText("Stock: " + part.getQuantity());

        // Change text color to red if stock is low
        if (part.getQuantity() <= part.getReorderLevel()) {
            holder.tvQuantity.setTextColor(0xFFFF0000);
        } else {
            holder.tvQuantity.setTextColor(0xFF666666);
        }

        // Edit button click listener
        holder.btnEdit.setOnClickListener(v -> {
            Toast.makeText(context, "Edit feature coming soon", Toast.LENGTH_SHORT).show();
        });

        // Delete button click listener
        holder.btnDelete.setOnClickListener(v -> deletePart(part));
    }

    @Override
    public int getItemCount() {
        return parts.size();
    }

    /**
     * Update the list when filtering
     */
    public void updateList(List<Part> newList) {
        this.parts = newList;
        notifyDataSetChanged();
    }

    /**
     * Delete part from Firebase
     */
    private void deletePart(Part part) {
        mDatabase.child("parts").child(part.getPartId()).removeValue();
        Toast.makeText(context, "Part deleted", Toast.LENGTH_SHORT).show();
    }

    /**
     * ViewHolder class for RecyclerView
     */
    public static class ViewHolder extends RecyclerView.ViewHolder {
        public TextView tvName, tvCategory, tvBrand, tvPrice, tvQuantity;
        public Button btnEdit, btnDelete;

        public ViewHolder(View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tv_part_name);
            tvCategory = itemView.findViewById(R.id.tv_category);
            tvBrand = itemView.findViewById(R.id.tv_brand);
            tvPrice = itemView.findViewById(R.id.tv_price);
            tvQuantity = itemView.findViewById(R.id.tv_quantity);
            btnEdit = itemView.findViewById(R.id.btn_edit);
            btnDelete = itemView.findViewById(R.id.btn_delete);
        }
    }
}