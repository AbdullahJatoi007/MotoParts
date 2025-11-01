package com.baloch.motoparts;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.baloch.motoparts.adapters.PartsAdapter;
import com.baloch.motoparts.models.Part;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class InventoryActivity extends AppCompatActivity {

    private DatabaseReference mDatabase;
    private RecyclerView rvParts;
    private PartsAdapter adapter;
    private List<Part> partsList;
    private Button btnAddPart;
    private EditText etSearch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_inventory);

        // Initialize Firebase Database with correct region URL
        mDatabase = FirebaseDatabase.getInstance("https://motoparts-5ec75-default-rtdb.asia-southeast1.firebasedatabase.app").getReference();
        // Initialize UI elements
        rvParts = findViewById(R.id.rv_parts);
        btnAddPart = findViewById(R.id.btn_add_part);
        etSearch = findViewById(R.id.et_search);

        // Initialize parts list and adapter
        partsList = new ArrayList<>();
        adapter = new PartsAdapter(partsList, this, mDatabase);
        rvParts.setLayoutManager(new LinearLayoutManager(this));
        rvParts.setAdapter(adapter);

        // Load parts from Firebase
        loadParts();

        // Add New Part button click listener
        btnAddPart.setOnClickListener(v -> showAddPartDialog());

        // Search functionality
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterParts(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    /**
     * Load all parts from Firebase Realtime Database
     */
    private void loadParts() {
        mDatabase.child("parts").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                partsList.clear();
                for (DataSnapshot partSnapshot : snapshot.getChildren()) {
                    Part part = partSnapshot.getValue(Part.class);
                    if (part != null) {
                        part.setPartId(partSnapshot.getKey());
                        partsList.add(part);
                    }
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(DatabaseError error) {
                Toast.makeText(InventoryActivity.this, "Failed to load parts", Toast.LENGTH_SHORT).show();
            }
        });
    }

    /**
     * Filter parts based on search query
     * Searches by name, category, or brand
     */
    private void filterParts(String query) {
        List<Part> filtered = new ArrayList<>();
        for (Part part : partsList) {
            if (part.getName().toLowerCase().contains(query.toLowerCase()) ||
                    part.getCategory().toLowerCase().contains(query.toLowerCase()) ||
                    part.getBrand().toLowerCase().contains(query.toLowerCase())) {
                filtered.add(part);
            }
        }
        adapter.updateList(filtered);
    }

    /**
     * Show dialog to add a new part
     */
    private void showAddPartDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Add New Part");

        // Inflate dialog layout
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_add_part, null);

        // Get all EditText references
        EditText etName = view.findViewById(R.id.et_part_name);
        EditText etCategory = view.findViewById(R.id.et_category);
        EditText etBrand = view.findViewById(R.id.et_brand);
        EditText etCostPrice = view.findViewById(R.id.et_cost_price);
        EditText etWholesalePrice = view.findViewById(R.id.et_wholesale_price);
        EditText etQuantity = view.findViewById(R.id.et_quantity);
        EditText etReorderLevel = view.findViewById(R.id.et_reorder_level);

        builder.setView(view)
                .setPositiveButton("Add", (dialog, id) -> {
                    // Validate inputs
                    if (etName.getText().toString().isEmpty() ||
                            etCategory.getText().toString().isEmpty() ||
                            etBrand.getText().toString().isEmpty() ||
                            etCostPrice.getText().toString().isEmpty() ||
                            etWholesalePrice.getText().toString().isEmpty() ||
                            etQuantity.getText().toString().isEmpty() ||
                            etReorderLevel.getText().toString().isEmpty()) {
                        Toast.makeText(InventoryActivity.this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    // Generate unique ID for new part
                    String partId = mDatabase.child("parts").push().getKey();

                    // Create Part object
                    Part part = new Part(
                            partId,
                            etName.getText().toString(),
                            etCategory.getText().toString(),
                            etBrand.getText().toString(),
                            Double.parseDouble(etCostPrice.getText().toString()),
                            Double.parseDouble(etWholesalePrice.getText().toString()),
                            Integer.parseInt(etQuantity.getText().toString()),
                            Integer.parseInt(etReorderLevel.getText().toString())
                    );

                    // Save to Firebase
                    mDatabase.child("parts").child(partId).setValue(part);
                    Toast.makeText(InventoryActivity.this, "Part added successfully", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}