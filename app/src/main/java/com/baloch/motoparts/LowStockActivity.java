package com.baloch.motoparts;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.baloch.motoparts.adapters.LowStockAdapter;
import com.baloch.motoparts.models.Part;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class LowStockActivity extends AppCompatActivity {

    private RecyclerView rvLowStock;
    private TextView tvNoData, tvLowStockCount;
    private DatabaseReference mDatabase;
    private LowStockAdapter lowStockAdapter;
    private List<Part> lowStockParts;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_low_stock);

        rvLowStock = findViewById(R.id.rv_low_stock);
        tvNoData = findViewById(R.id.tv_no_data);
        tvLowStockCount = findViewById(R.id.tv_low_stock_count);

        mDatabase = FirebaseDatabase.getInstance("https://motoparts-5ec75-default-rtdb.asia-southeast1.firebasedatabase.app").getReference();

        lowStockParts = new ArrayList<>();
        lowStockAdapter = new LowStockAdapter(lowStockParts);
        rvLowStock.setLayoutManager(new LinearLayoutManager(this));
        rvLowStock.setAdapter(lowStockAdapter);

        loadLowStockParts();
    }

    private void loadLowStockParts() {
        mDatabase.child("parts").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                lowStockParts.clear();

                for (DataSnapshot partSnapshot : snapshot.getChildren()) {
                    Part part = partSnapshot.getValue(Part.class);
                    if (part != null) {
                        // Check if quantity is less than or equal to reorder level
                        if (part.getQuantity() <= part.getReorderLevel()) {
                            lowStockParts.add(part);
                        }
                    }
                }

                lowStockAdapter.notifyDataSetChanged();

                if (lowStockParts.isEmpty()) {
                    tvNoData.setText("✓ No low stock items");
                    rvLowStock.setVisibility(RecyclerView.GONE);
                    tvNoData.setVisibility(TextView.VISIBLE);
                    tvLowStockCount.setText("Low Stock: 0 items");
                } else {
                    tvNoData.setVisibility(TextView.GONE);
                    rvLowStock.setVisibility(RecyclerView.VISIBLE);
                    tvLowStockCount.setText("Low Stock: " + lowStockParts.size() + " items");
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                Toast.makeText(LowStockActivity.this, "Error loading parts", Toast.LENGTH_SHORT).show();
            }
        });
    }
}