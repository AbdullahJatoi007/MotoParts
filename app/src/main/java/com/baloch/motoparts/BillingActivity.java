package com.baloch.motoparts;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.baloch.motoparts.adapters.BillAdapter;
import com.baloch.motoparts.models.BillItem;
import com.baloch.motoparts.models.Part;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class BillingActivity extends AppCompatActivity {

    private DatabaseReference mDatabase;
    private AutoCompleteTextView etSearchPart;
    private EditText etQuantityInput;
    private RecyclerView rvBillItems;
    private BillAdapter billAdapter;
    private List<BillItem> billItems;
    private TextView tvTotal, tvBillNumber;
    private Button btnAddToBill, btnGenerateBill, btnClearBill;
    private List<Part> allParts;
    private ArrayAdapter<String> partAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_billing);

        /* PDF and Share permissions/storage logic commented out
           checkStoragePermission();
        */

        // Initialize Firebase Database
        mDatabase = FirebaseDatabase.getInstance("https://motoparts-5ec75-default-rtdb.asia-southeast1.firebasedatabase.app").getReference();

        // Initialize UI elements
        etSearchPart = findViewById(R.id.et_search_part);
        etQuantityInput = findViewById(R.id.et_quantity_input);
        rvBillItems = findViewById(R.id.rv_bill_items);
        tvTotal = findViewById(R.id.tv_total);
        tvBillNumber = findViewById(R.id.tv_bill_number);
        btnAddToBill = findViewById(R.id.btn_add_to_bill);
        btnGenerateBill = findViewById(R.id.btn_generate_bill); // This acts as "Save/Process Bill"
        btnClearBill = findViewById(R.id.btn_clear_bill);

        // Initialize lists
        billItems = new ArrayList<>();
        allParts = new ArrayList<>();

        // Setup AutoComplete adapter
        partAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, new ArrayList<>());
        etSearchPart.setAdapter(partAdapter);
        etSearchPart.setThreshold(1);

        // Setup RecyclerView
        billAdapter = new BillAdapter(billItems);
        billAdapter.setOnTotalChangedListener(this::updateTotal);
        rvBillItems.setLayoutManager(new LinearLayoutManager(this));
        rvBillItems.setAdapter(billAdapter);

        // Load all parts from Firebase
        loadParts();

        // Generate initial bill number
        generateBillNumber();

        // Button click listeners
        btnAddToBill.setOnClickListener(v -> addPartToBill());

        // SAVE BILL BUTTON
        btnGenerateBill.setOnClickListener(v -> openPrintBill());

        // CLEAR BUTTON
        btnClearBill.setOnClickListener(v -> clearBill());
    }

    // ===================== PERMISSION HANDLING REMOVED =====================
    /*
    private void checkStoragePermission() { ... }
    @Override
    public void onRequestPermissionsResult(...) { ... }
    */

    // ===================== MAIN BILLING LOGIC =====================

    private void loadParts() {
        mDatabase.child("parts").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                allParts.clear();
                List<String> partNames = new ArrayList<>();

                for (DataSnapshot partSnapshot : snapshot.getChildren()) {
                    Part part = partSnapshot.getValue(Part.class);
                    if (part != null) {
                        part.setPartId(partSnapshot.getKey());
                        allParts.add(part);
                        partNames.add(part.getName());
                    }
                }

                partAdapter.clear();
                partAdapter.addAll(partNames);
                partAdapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(DatabaseError error) {
                Toast.makeText(BillingActivity.this, "Failed to load parts", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void addPartToBill() {
        String searchQuery = etSearchPart.getText().toString().trim();
        String qtyStr = etQuantityInput.getText().toString().trim();

        if (searchQuery.isEmpty() || qtyStr.isEmpty()) {
            Toast.makeText(this, "Enter part name and quantity", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            int qty = Integer.parseInt(qtyStr);
            if (qty <= 0) {
                Toast.makeText(this, "Quantity must be greater than 0", Toast.LENGTH_SHORT).show();
                return;
            }

            for (Part part : allParts) {
                if (part.getName().equalsIgnoreCase(searchQuery)) {
                    if (part.getQuantity() < qty) {
                        Toast.makeText(this, "Only " + part.getQuantity() + " units available", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    BillItem item = new BillItem(
                            part.getPartId(),
                            part.getName(),
                            part.getWholesalePrice(),
                            qty,
                            part.getCategory(),
                            part.getBrand()
                    );

                    billItems.add(item);
                    billAdapter.notifyDataSetChanged();
                    updateTotal();

                    etSearchPart.setText("");
                    etQuantityInput.setText("");
                    return;
                }
            }
            Toast.makeText(this, "Part not found", Toast.LENGTH_SHORT).show();

        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid quantity", Toast.LENGTH_SHORT).show();
        }
    }

    // Logic to move to the next screen to save/process the transaction
    private void openPrintBill() {
        if (billItems.isEmpty()) {
            Toast.makeText(this, "Add items to bill first", Toast.LENGTH_SHORT).show();
            return;
        }

        Intent intent = new Intent(BillingActivity.this, PrintBillActivity.class);
        intent.putExtra("bill_items", new ArrayList<>(billItems));
        intent.putExtra("bill_number", tvBillNumber.getText().toString());
        startActivity(intent);
    }

    private void updateTotal() {
        double total = 0;
        for (BillItem item : billItems) {
            total += item.getFinalTotal();
        }
        tvTotal.setText("Total: Rs. " + String.format(Locale.US, "%.2f", total));
    }

    private void generateBillNumber() {
        String dateStr = new SimpleDateFormat("ddMMyy", Locale.US).format(new Date());
        long timestamp = System.currentTimeMillis() % 10000;
        String billNum = "BILL-" + dateStr + "-" + String.format("%04d", timestamp);
        tvBillNumber.setText("Bill #" + billNum);
    }

    private void clearBill() {
        billItems.clear();
        billAdapter.notifyDataSetChanged();
        generateBillNumber();
        tvTotal.setText("Total: Rs. 0.00");
        Toast.makeText(this, "Bill Cleared", Toast.LENGTH_SHORT).show();
    }
}