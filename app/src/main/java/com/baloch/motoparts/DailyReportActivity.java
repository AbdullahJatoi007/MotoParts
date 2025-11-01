package com.baloch.motoparts;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.baloch.motoparts.adapters.SalesHistoryAdapter;
import com.baloch.motoparts.models.Transaction;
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

public class DailyReportActivity extends AppCompatActivity {

    private RecyclerView rvDailySales;
    private TextView tvDailyDate, tvDailySalesTotal, tvDailySalesCount, tvAverageSale;
    private SalesHistoryAdapter adapter;
    private List<Transaction> todayTransactions;
    private DatabaseReference mDatabase;
    private String todayDate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_daily_report);

        mDatabase = FirebaseDatabase.getInstance(
                "https://motoparts-5ec75-default-rtdb.asia-southeast1.firebasedatabase.app").getReference();

        // Get today's date
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy", Locale.US);
        todayDate = dateFormat.format(new Date());

        rvDailySales = findViewById(R.id.rv_daily_sales);
        tvDailyDate = findViewById(R.id.tv_daily_date);
        tvDailySalesTotal = findViewById(R.id.tv_daily_sales_total);
        tvDailySalesCount = findViewById(R.id.tv_daily_sales_count);
        tvAverageSale = findViewById(R.id.tv_average_sale);

        tvDailyDate.setText("Date: " + todayDate);

        todayTransactions = new ArrayList<>();
        adapter = new SalesHistoryAdapter(todayTransactions);
        rvDailySales.setLayoutManager(new LinearLayoutManager(this));
        rvDailySales.setAdapter(adapter);

        loadTodaysSales();
    }

    /**
     * Load today's sales from Firebase
     */
    private void loadTodaysSales() {
        mDatabase.child("transactions").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                todayTransactions.clear();

                for (DataSnapshot txnSnapshot : snapshot.getChildren()) {
                    Transaction transaction = txnSnapshot.getValue(Transaction.class);
                    if (transaction != null) {
                        // Check if transaction date matches today's date
                        if (transaction.getDate() != null &&
                                transaction.getDate().contains(todayDate)) {
                            todayTransactions.add(transaction);
                        }
                    }
                }

                adapter.notifyDataSetChanged();
                calculateDailyStatistics();
            }

            @Override
            public void onCancelled(DatabaseError error) {
                Toast.makeText(DailyReportActivity.this,
                        "Error loading sales: " + error.getMessage(),
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    /**
     * Calculate and display daily statistics
     */
    private void calculateDailyStatistics() {
        if (todayTransactions.isEmpty()) {
            tvDailySalesTotal.setText("Rs. 0.00");
            tvDailySalesCount.setText("0");
            tvAverageSale.setText("Rs. 0.00");
            return;
        }

        double totalDailySales = 0;
        for (Transaction txn : todayTransactions) {
            totalDailySales += txn.getTotalAmount();
        }

        double averageSale = totalDailySales / todayTransactions.size();

        tvDailySalesTotal.setText("Rs. " + String.format("%.2f", totalDailySales));
        tvDailySalesCount.setText(String.valueOf(todayTransactions.size()));
        tvAverageSale.setText("Rs. " + String.format("%.2f", averageSale));
    }
}