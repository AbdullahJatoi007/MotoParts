package com.baloch.motoparts;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.baloch.motoparts.models.Part; // Ensure this points to your Part model
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";
    private DatabaseReference mDatabase;
    private TextView tvLowStockCount, tvTotalParts;
    private SwipeRefreshLayout swipeRefreshLayout;
    private Button btnInventory, btnBilling, btnHistory, btnUploadBill, btnViewHistory,
            btnSalesHistory, btnDailyReport;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        mDatabase = FirebaseDatabase.getInstance("https://motoparts-5ec75-default-rtdb.asia-southeast1.firebasedatabase.app").getReference();

        swipeRefreshLayout = findViewById(R.id.swipeRefreshLayout);
        tvLowStockCount = findViewById(R.id.tv_low_stock);
        tvTotalParts = findViewById(R.id.tv_total_parts);

        // Buttons
        btnInventory = findViewById(R.id.btn_inventory);
        btnBilling = findViewById(R.id.btn_billing);
        btnHistory = findViewById(R.id.btn_history);
        btnUploadBill = findViewById(R.id.btn_upload_bill);
        btnViewHistory = findViewById(R.id.btn_view_history);
        btnSalesHistory = findViewById(R.id.btn_sales_history);
        btnDailyReport = findViewById(R.id.btn_daily_report);

        swipeRefreshLayout.setOnRefreshListener(this::loadDashboardData);

        // Navigation Listeners
        btnInventory.setOnClickListener(v -> startActivity(new Intent(this, InventoryActivity.class)));
        btnBilling.setOnClickListener(v -> startActivity(new Intent(this, BillingActivity.class)));
        btnHistory.setOnClickListener(v -> startActivity(new Intent(this, TransactionHistoryActivity.class)));
        btnUploadBill.setOnClickListener(v -> startActivity(new Intent(this, BillUploadActivity.class)));
        btnViewHistory.setOnClickListener(v -> startActivity(new Intent(this, BillHistoryActivity.class)));
        btnSalesHistory.setOnClickListener(v -> startActivity(new Intent(this, SalesHistoryActivity.class)));
        btnDailyReport.setOnClickListener(v -> startActivity(new Intent(this, DailyReportActivity.class)));
        tvLowStockCount.setOnClickListener(v -> startActivity(new Intent(this, LowStockActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        // This forces the dashboard to refresh every time you return to this screen
        loadDashboardData();
    }

    private void loadDashboardData() {
        mDatabase.child("parts").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                int totalParts = 0;
                int lowStockCount = 0;

                for (DataSnapshot partSnapshot : snapshot.getChildren()) {
                    Part part = partSnapshot.getValue(Part.class);
                    if (part != null) {
                        totalParts++;
                        // If reorder level is 0, we assume a default of 5 for safety
                        int limit = part.getReorderLevel() > 0 ? part.getReorderLevel() : 5;
                        if (part.getQuantity() <= limit) {
                            lowStockCount++;
                        }
                    }
                }

                // Update UI on the main thread
                final int finalTotal = totalParts;
                final int finalLow = lowStockCount;
                runOnUiThread(() -> {
                    tvTotalParts.setText("Total Parts: " + finalTotal);
                    tvLowStockCount.setText("Low Stock: " + finalLow);
                    if (swipeRefreshLayout.isRefreshing()) {
                        swipeRefreshLayout.setRefreshing(false);
                    }
                });
            }

            @Override
            public void onCancelled(DatabaseError error) {
                if (swipeRefreshLayout.isRefreshing()) {
                    swipeRefreshLayout.setRefreshing(false);
                }
                Log.e(TAG, "Firebase Error: " + error.getMessage());
            }
        });
    }
}