package com.baloch.motoparts.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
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

        // Edit button click listener - NOW FUNCTIONAL
        holder.btnEdit.setOnClickListener(v -> showEditDialog(part));

        // Delete button click listener
        holder.btnDelete.setOnClickListener(v -> {
            new AlertDialog.Builder(context)
                    .setTitle("Delete Part")
                    .setMessage("Are you sure you want to delete " + part.getName() + "?")
                    .setPositiveButton("Delete", (dialog, which) -> deletePart(part))
                    .setNegativeButton("Cancel", null)
                    .show();
        });
    }

    /**
     * Show a dialog to edit part details and increase stock
     */
    private void showEditDialog(Part part) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle("Edit Part Details");

        // Inflate your existing dialog_add_part layout
        View view = LayoutInflater.from(context).inflate(R.layout.dialog_add_part, null);

        EditText etName = view.findViewById(R.id.et_part_name);
        EditText etCategory = view.findViewById(R.id.et_category);
        EditText etBrand = view.findViewById(R.id.et_brand);
        EditText etCostPrice = view.findViewById(R.id.et_cost_price);
        EditText etWholesalePrice = view.findViewById(R.id.et_wholesale_price);
        EditText etQuantity = view.findViewById(R.id.et_quantity);
        EditText etReorderLevel = view.findViewById(R.id.et_reorder_level);

        // Pre-fill the data
        etName.setText(part.getName());
        etCategory.setText(part.getCategory());
        etBrand.setText(part.getBrand());
        etCostPrice.setText(String.valueOf(part.getCostPrice()));
        etWholesalePrice.setText(String.valueOf(part.getWholesalePrice()));
        etQuantity.setText(String.valueOf(part.getQuantity()));
        etReorderLevel.setText(String.valueOf(part.getReorderLevel()));

        builder.setView(view)
                .setPositiveButton("Update", (dialog, id) -> {
                    try {
                        // Create a updated part object
                        part.setName(etName.getText().toString().trim());
                        part.setCategory(etCategory.getText().toString().trim());
                        part.setBrand(etBrand.getText().toString().trim());
                        part.setCostPrice(Double.parseDouble(etCostPrice.getText().toString()));
                        part.setWholesalePrice(Double.parseDouble(etWholesalePrice.getText().toString()));
                        part.setQuantity(Integer.parseInt(etQuantity.getText().toString()));
                        part.setReorderLevel(Integer.parseInt(etReorderLevel.getText().toString()));

                        // Save updated part back to Firebase
                        mDatabase.child("parts").child(part.getPartId()).setValue(part)
                                .addOnSuccessListener(aVoid -> Toast.makeText(context, "Inventory updated", Toast.LENGTH_SHORT).show())
                                .addOnFailureListener(e -> Toast.makeText(context, "Update failed", Toast.LENGTH_SHORT).show());

                    } catch (Exception e) {
                        Toast.makeText(context, "Error: Invalid data entered", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public int getItemCount() {
        return parts.size();
    }

    public void updateList(List<Part> newList) {
        this.parts = newList;
        notifyDataSetChanged();
    }

    private void deletePart(Part part) {
        mDatabase.child("parts").child(part.getPartId()).removeValue();
        Toast.makeText(context, "Part deleted", Toast.LENGTH_SHORT).show();
    }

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