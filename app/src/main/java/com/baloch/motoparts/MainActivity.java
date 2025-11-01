package com.baloch.motoparts;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";
    private DatabaseReference mDatabase;
    private TextView tvLowStockCount, tvTotalParts;
    private Button btnInventory, btnBilling, btnHistory, btnUploadBill, btnViewHistory,
            btnSalesHistory, btnDailyReport;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize Firebase Database with correct region URL
        mDatabase = FirebaseDatabase.getInstance("https://motoparts-5ec75-default-rtdb.asia-southeast1.firebasedatabase.app").getReference();

        Log.d(TAG, "Firebase initialized: " + mDatabase);

        // Initialize UI elements
        tvLowStockCount = findViewById(R.id.tv_low_stock);
        tvTotalParts = findViewById(R.id.tv_total_parts);
        btnInventory = findViewById(R.id.btn_inventory);
        btnBilling = findViewById(R.id.btn_billing);
        btnHistory = findViewById(R.id.btn_history);
        btnUploadBill = findViewById(R.id.btn_upload_bill);
        btnViewHistory = findViewById(R.id.btn_view_history);
        btnSalesHistory = findViewById(R.id.btn_sales_history);
        btnDailyReport = findViewById(R.id.btn_daily_report);

        // Load dashboard data from Firebase
        loadDashboardData();

        // Set button click listeners to navigate to other activities
        btnInventory.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, InventoryActivity.class)));
        btnBilling.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, BillingActivity.class)));
        btnHistory.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, TransactionHistoryActivity.class)));
        btnUploadBill.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, BillUploadActivity.class)));
        btnViewHistory.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, BillHistoryActivity.class)));
        btnSalesHistory.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, SalesHistoryActivity.class)));
        btnDailyReport.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, DailyReportActivity.class)));
        tvLowStockCount.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, LowStockActivity.class)));
    }

    /**
     * Load dashboard data from Firebase
     * Shows total parts count and low stock items count
     */
    private void loadDashboardData() {
        Log.d(TAG, "loadDashboardData called");

        mDatabase.child("parts").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                Log.d(TAG, "onDataChange called");
                Log.d(TAG, "Snapshot exists: " + snapshot.exists());
                Log.d(TAG, "Children count: " + snapshot.getChildrenCount());

                int totalParts = 0;
                int lowStockCount = 0;

                // Loop through all parts in Firebase
                for (DataSnapshot partSnapshot : snapshot.getChildren()) {
                    Log.d(TAG, "Processing part: " + partSnapshot.getKey());

                    com.baloch.motoparts.models.Part part = partSnapshot.getValue(com.baloch.motoparts.models.Part.class);
                    if (part != null) {
                        totalParts++;
                        Log.d(TAG, "Part: " + part.getName() + ", Quantity: " + part.getQuantity() + ", ReorderLevel: " + part.getReorderLevel());

                        // If quantity is less than or equal to reorder level, count as low stock
                        if (part.getQuantity() <= part.getReorderLevel()) {
                            lowStockCount++;
                        }
                    }
                }

                Log.d(TAG, "Total Parts: " + totalParts + ", Low Stock: " + lowStockCount);

                // Update UI with counts
                tvTotalParts.setText("Total Parts: " + totalParts);
                tvLowStockCount.setText("Low Stock: " + lowStockCount);
            }

            @Override
            public void onCancelled(DatabaseError error) {
                Log.e(TAG, "Database error: " + error.getMessage());
            }
        });
    }
}