package com.baloch.motoparts;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.baloch.motoparts.adapters.BillHistoryAdapter;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class BillHistoryActivity extends AppCompatActivity {

    private RecyclerView rvBillHistory;
    private TextView tvNoData;
    private DatabaseReference mDatabase;
    private BillHistoryAdapter billAdapter;
    private List<BillRecord> billRecords;

    public static class BillRecord {
        public String billId;
        public String date;
        public int itemsUpdated;
        public int itemsCreated;
        public int totalItems;
        public String billName;

        public BillRecord() {}

        public BillRecord(String billId, String date, int itemsUpdated, int itemsCreated, int totalItems, String billName) {
            this.billId = billId;
            this.date = date;
            this.itemsUpdated = itemsUpdated;
            this.itemsCreated = itemsCreated;
            this.totalItems = totalItems;
            this.billName = billName;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bill_history);

        rvBillHistory = findViewById(R.id.rv_bill_history);
        tvNoData = findViewById(R.id.tv_no_data);

        mDatabase = FirebaseDatabase.getInstance("https://motoparts-5ec75-default-rtdb.asia-southeast1.firebasedatabase.app").getReference();

        billRecords = new ArrayList<>();
        billAdapter = new BillHistoryAdapter(billRecords);
        rvBillHistory.setLayoutManager(new LinearLayoutManager(this));
        rvBillHistory.setAdapter(billAdapter);

        loadBillHistory();
    }

    private void loadBillHistory() {
        mDatabase.child("bills").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                billRecords.clear();

                if (!snapshot.exists()) {
                    showNoData();
                    return;
                }

                for (DataSnapshot billSnapshot : snapshot.getChildren()) {
                    try {
                        BillRecord record = billSnapshot.getValue(BillRecord.class);
                        if (record != null) {
                            billRecords.add(record);
                        }
                    } catch (Exception e) {
                        android.util.Log.e("BillHistory", "Error parsing bill: " + e.getMessage());
                    }
                }

                // Sort by date (newest first)
                Collections.reverse(billRecords);
                billAdapter.notifyDataSetChanged();

                if (billRecords.isEmpty()) {
                    showNoData();
                } else {
                    tvNoData.setVisibility(TextView.GONE);
                    rvBillHistory.setVisibility(RecyclerView.VISIBLE);
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                Toast.makeText(BillHistoryActivity.this, "Error loading bills", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showNoData() {
        tvNoData.setText("No bills uploaded yet");
        rvBillHistory.setVisibility(RecyclerView.GONE);
        tvNoData.setVisibility(TextView.VISIBLE);
    }
}