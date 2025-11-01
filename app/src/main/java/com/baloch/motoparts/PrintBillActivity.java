package com.baloch.motoparts;

import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.baloch.motoparts.adapters.PrintBillAdapter;
import com.baloch.motoparts.helpers.DirectPrinterHelper;
import com.baloch.motoparts.helpers.PermissionsHelper;
import com.baloch.motoparts.models.BillItem;
import com.baloch.motoparts.models.Transaction;
import com.baloch.motoparts.utils.BillingUtils;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class PrintBillActivity extends AppCompatActivity {

    private TextView tvInvoiceNumber, tvInvoiceDate, tvInvoiceTime;
    private EditText etCustomerName, etCashReceived;
    private TextView tvSubtotal, tvDiscount, tvTax, tvTotalAmount, tvChange;
    private RecyclerView rvBillItems;
    private Button btnPrintBill, btnShareBill, btnSaveBill;

    private PrintBillAdapter billAdapter;
    private List<BillItem> billItems;
    private double subtotal = 0;
    private double discount = 0;
    private double tax = 0;
    private double totalAmount = 0;

    private static final String SHOP_NAME = "BALOCH AUTOS";
    private static final String SHOP_LOCATION = "Hingorja, Sukkur";
    private static final String SHOP_PHONE = "03001234567";

    private DatabaseReference mDatabase;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_print_bill);

        mDatabase = FirebaseDatabase.getInstance(
                "https://motoparts-5ec75-default-rtdb.asia-southeast1.firebasedatabase.app").getReference();

        // Initialize views
        tvInvoiceNumber = findViewById(R.id.tv_invoice_number);
        tvInvoiceDate = findViewById(R.id.tv_invoice_date);
        tvInvoiceTime = findViewById(R.id.tv_invoice_time);
        etCustomerName = findViewById(R.id.et_customer_name);
        etCashReceived = findViewById(R.id.et_cash_received);
        tvSubtotal = findViewById(R.id.tv_subtotal);
        tvDiscount = findViewById(R.id.tv_discount);
        tvTax = findViewById(R.id.tv_tax);
        tvTotalAmount = findViewById(R.id.tv_total_amount);
        tvChange = findViewById(R.id.tv_change);
        rvBillItems = findViewById(R.id.rv_bill_items);
        btnPrintBill = findViewById(R.id.btn_print_bill);
        btnShareBill = findViewById(R.id.btn_share_bill);
        btnSaveBill = findViewById(R.id.btn_save_bill);

        // Initialize bill items
        billItems = new ArrayList<>();
        billAdapter = new PrintBillAdapter(billItems);
        rvBillItems.setLayoutManager(new LinearLayoutManager(this));
        rvBillItems.setAdapter(billAdapter);

        // Get data from intent
        getIntentData();

        // Set invoice details
        setInvoiceDetails();

        // Set up cash received listener
        etCashReceived.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                calculateChange();
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {}
        });

        // Button listeners
        btnPrintBill.setOnClickListener(v -> handlePrintBill());
        btnShareBill.setOnClickListener(v -> shareBill());
        btnSaveBill.setOnClickListener(v -> saveBill());
    }

    private void getIntentData() {
        Intent intent = getIntent();

        if (intent.hasExtra("bill_items")) {
            billItems = (List<BillItem>) intent.getSerializableExtra("bill_items");
            if (billItems == null) billItems = new ArrayList<>();
        }

        if (intent.hasExtra("customer_name")) {
            etCustomerName.setText(intent.getStringExtra("customer_name"));
        }

        billAdapter.notifyDataSetChanged();
        calculateBillTotals();
    }

    private void setInvoiceDetails() {
        String invoiceNum = "INV-" + System.currentTimeMillis() % 100000;
        tvInvoiceNumber.setText(invoiceNum);

        SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy", Locale.US);
        SimpleDateFormat timeFormat = new SimpleDateFormat("hh:mm a", Locale.US);

        tvInvoiceDate.setText(dateFormat.format(new Date()));
        tvInvoiceTime.setText(timeFormat.format(new Date()));
    }

    private void calculateBillTotals() {
        subtotal = 0;
        discount = 0;
        tax = 0;

        for (BillItem item : billItems) {
            subtotal += item.getSubtotal();
            discount += item.getDiscount();
            tax += item.getTax();
        }

        totalAmount = subtotal - discount + tax;

        tvSubtotal.setText("Rs. " + String.format(Locale.US, "%.2f", subtotal));
        tvDiscount.setText("-Rs. " + String.format(Locale.US, "%.2f", discount));
        tvTax.setText("+Rs. " + String.format(Locale.US, "%.2f", tax));
        tvTotalAmount.setText("Rs. " + String.format(Locale.US, "%.2f", totalAmount));
    }

    private void calculateChange() {
        String cashStr = etCashReceived.getText().toString();

        if (cashStr.isEmpty()) {
            tvChange.setText("Rs. 0.00");
            return;
        }

        try {
            double cashReceived = Double.parseDouble(cashStr);
            double change = cashReceived - totalAmount;

            if (change < 0) {
                tvChange.setText("Rs. " + String.format(Locale.US, "%.2f", change) + " (Due)");
                tvChange.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
            } else {
                tvChange.setText("Rs. " + String.format(Locale.US, "%.2f", change));
                tvChange.setTextColor(getResources().getColor(android.R.color.holo_blue_dark));
            }
        } catch (NumberFormatException e) {
            tvChange.setText("Rs. 0.00");
        }
    }

    /**
     * Handle print bill - For USB Printer (HP LaserJet P1102)
     */
    private void handlePrintBill() {
        if (billItems.isEmpty()) {
            Toast.makeText(this, "No items in bill", Toast.LENGTH_SHORT).show();
            return;
        }

        // Check storage permission
        if (PermissionsHelper.isStoragePermissionGranted(this)) {
            printBill();
        } else {
            PermissionsHelper.requestStoragePermission(this);
            Toast.makeText(this, "Please allow storage permission", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Print bill - Saves PDF and shows options
     */
    private void printBill() {
        try {
            Transaction transaction = createTransaction();

            // Set customer details
            String customerName = etCustomerName.getText().toString().trim();
            if (customerName.isEmpty()) {
                customerName = "Walk-in Customer";
            }
            transaction.setCustomerName(customerName);

            // Set cash received and change
            String cashStr = etCashReceived.getText().toString().trim();
            double cashReceived = 0;
            double changeAmount = 0;

            if (!cashStr.isEmpty()) {
                try {
                    cashReceived = Double.parseDouble(cashStr);
                    changeAmount = cashReceived - totalAmount;
                } catch (NumberFormatException e) {
                    cashReceived = 0;
                    changeAmount = 0;
                }
            }

            transaction.setCashReceived(cashReceived);
            transaction.setChangeAmount(changeAmount);

            String pdfPath = BillingUtils.generatePdfBill(this, transaction, SHOP_NAME, SHOP_PHONE);

            if (pdfPath != null) {
                String jobName = "Bill-" + tvInvoiceNumber.getText().toString();

                // Show options dialog
                showPrintOptionsDialog(pdfPath, jobName);
            } else {
                Toast.makeText(this, "Failed to generate PDF", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Show print options (for USB printer setup)
     */
    private void showPrintOptionsDialog(String pdfPath, String jobName) {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        builder.setTitle("Print Options")
                .setMessage("PDF Bill created successfully!\n\nPath: Documents/MotoParts_Bills/\n\n" +
                        "For USB Printer:\n" +
                        "1. Connect printer to computer\n" +
                        "2. Transfer PDF to computer\n" +
                        "3. Print from computer")
                .setPositiveButton("Share PDF", (dialog, which) -> {
                    sharePdfFile(pdfPath, jobName);
                })
                .setNegativeButton("Save Only", (dialog, which) -> {
                    Toast.makeText(PrintBillActivity.this,
                            "PDF saved to Documents/MotoParts_Bills/",
                            Toast.LENGTH_LONG).show();
                })
                .setNeutralButton("Open File Manager", (dialog, which) -> {
                    openFileManager();
                })
                .show();
    }

    /**
     * Share PDF file via email, WhatsApp, etc.
     */
    private void sharePdfFile(String pdfPath, String jobName) {
        try {
            File file = new File(pdfPath);
            android.net.Uri fileUri = androidx.core.content.FileProvider.getUriForFile(this,
                    getApplicationContext().getPackageName() + ".provider", file);

            Intent shareIntent = new Intent();
            shareIntent.setAction(Intent.ACTION_SEND);
            shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Bill: " + jobName);
            shareIntent.putExtra(Intent.EXTRA_TEXT, "Please find the bill PDF attached");
            shareIntent.putExtra(Intent.EXTRA_STREAM, fileUri);
            shareIntent.setType("application/pdf");
            shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

            startActivity(Intent.createChooser(shareIntent, "Share Bill PDF via"));
            Toast.makeText(this, "Sharing bill...", Toast.LENGTH_SHORT).show();

        } catch (Exception e) {
            Toast.makeText(this, "Error sharing: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Open file manager to access saved bills
     */
    private void openFileManager() {
        try {
            Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
            intent.setType("*/*");
            intent.putExtra("android.content.extra.SHOW_ADVANCED", true);
            startActivity(Intent.createChooser(intent, "Open File Manager"));
        } catch (Exception e) {
            Toast.makeText(this, "File manager not available", Toast.LENGTH_SHORT).show();
        }
    }



    private void shareBill() {
        if (billItems.isEmpty()) {
            Toast.makeText(this, "No items in bill", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            Transaction transaction = createTransaction();
            String billText = BillingUtils.getBillTextForShare(transaction, SHOP_NAME);

            Intent shareIntent = new Intent();
            shareIntent.setAction(Intent.ACTION_SEND);
            shareIntent.putExtra(Intent.EXTRA_TEXT, billText);
            shareIntent.setType("text/plain");

            startActivity(Intent.createChooser(shareIntent, "Share Bill via"));
            Toast.makeText(this, "Bill shared successfully", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, "Error sharing bill: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void saveBill() {
        if (billItems.isEmpty()) {
            Toast.makeText(this, "No items in bill", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            // Update inventory
            updateInventory();

            // Create transaction for database
            String transactionId = "TXN-" + System.currentTimeMillis();
            String date = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(new Date());

            Transaction transaction = new Transaction(
                    transactionId,
                    new ArrayList<>(billItems),
                    totalAmount,
                    date,
                    tvInvoiceNumber.getText().toString()
            );

            mDatabase.child("transactions").child(transactionId).setValue(transaction)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(PrintBillActivity.this, "Bill saved successfully", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(PrintBillActivity.this, "Error saving bill: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });

        } catch (Exception e) {
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void updateInventory() {
        for (final BillItem item : billItems) {
            mDatabase.child("parts").child(item.getPartId())
                    .addListenerForSingleValueEvent(new ValueEventListener() {
                        @Override
                        public void onDataChange(DataSnapshot snapshot) {
                            com.baloch.motoparts.models.Part part = snapshot.getValue(com.baloch.motoparts.models.Part.class);
                            if (part != null) {
                                int newQty = part.getQuantity() - item.getQuantity();
                                if (newQty < 0) {
                                    Toast.makeText(PrintBillActivity.this,
                                            "Warning: " + part.getName() + " quantity went negative",
                                            Toast.LENGTH_SHORT).show();
                                    newQty = 0;
                                }
                                part.setQuantity(newQty);
                                mDatabase.child("parts").child(item.getPartId()).setValue(part);
                            }
                        }

                        @Override
                        public void onCancelled(DatabaseError error) {
                            Toast.makeText(PrintBillActivity.this,
                                    "Error updating inventory: " + error.getMessage(),
                                    Toast.LENGTH_SHORT).show();
                        }
                    });
        }
    }

    private Transaction createTransaction() {
        String customerName = etCustomerName.getText().toString();
        if (customerName.isEmpty()) {
            customerName = "Walk-in Customer";
        }

        String transactionId = "TXN-" + System.currentTimeMillis();
        String invoiceNum = tvInvoiceNumber.getText().toString();
        String date = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss", Locale.US).format(new Date());

        Transaction transaction = new Transaction(
                transactionId,
                new ArrayList<>(billItems),
                totalAmount,
                date,
                invoiceNum
        );

        return transaction;
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == PermissionsHelper.STORAGE_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                printBill();
            } else {
                Toast.makeText(this, "Storage permission denied", Toast.LENGTH_SHORT).show();
            }
        }
    }
}