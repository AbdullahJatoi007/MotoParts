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

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class SalesHistoryActivity extends AppCompatActivity {

    private RecyclerView rvSalesHistory;
    private TextView tvTotalSales, tvTotalTransactions, tvAverageTransaction;
    private SalesHistoryAdapter adapter;
    private List<Transaction> transactions;
    private DatabaseReference mDatabase;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sales_history);

        mDatabase = FirebaseDatabase.getInstance(
                "https://motoparts-5ec75-default-rtdb.asia-southeast1.firebasedatabase.app").getReference();

        rvSalesHistory = findViewById(R.id.rv_sales_history);
        tvTotalSales = findViewById(R.id.tv_total_sales);
        tvTotalTransactions = findViewById(R.id.tv_total_transactions);
        tvAverageTransaction = findViewById(R.id.tv_average_transaction);

        transactions = new ArrayList<>();
        adapter = new SalesHistoryAdapter(transactions);
        rvSalesHistory.setLayoutManager(new LinearLayoutManager(this));
        rvSalesHistory.setAdapter(adapter);

        loadSalesHistory();
    }

    /**
     * Load all sales/transactions from Firebase
     */
    private void loadSalesHistory() {
        mDatabase.child("transactions").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                transactions.clear();

                for (DataSnapshot txnSnapshot : snapshot.getChildren()) {
                    Transaction transaction = txnSnapshot.getValue(Transaction.class);
                    if (transaction != null) {
                        transactions.add(transaction);
                    }
                }

                // Sort by date (newest first)
                Collections.reverse(transactions);
                adapter.notifyDataSetChanged();

                // Calculate and display statistics
                calculateStatistics();
            }

            @Override
            public void onCancelled(DatabaseError error) {
                Toast.makeText(SalesHistoryActivity.this,
                        "Error loading sales: " + error.getMessage(),
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    /**
     * Calculate and display sales statistics
     */
    private void calculateStatistics() {
        if (transactions.isEmpty()) {
            tvTotalSales.setText("Rs. 0.00");
            tvTotalTransactions.setText("0");
            tvAverageTransaction.setText("Rs. 0.00");
            return;
        }

        double totalSales = 0;
        for (Transaction txn : transactions) {
            totalSales += txn.getTotalAmount();
        }

        double averageTransaction = totalSales / transactions.size();

        tvTotalSales.setText("Rs. " + String.format("%.2f", totalSales));
        tvTotalTransactions.setText(String.valueOf(transactions.size()));
        tvAverageTransaction.setText("Rs. " + String.format("%.2f", averageTransaction));
    }
}