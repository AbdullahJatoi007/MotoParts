package com.baloch.motoparts;

import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View; // Added
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.baloch.motoparts.adapters.UploadBillAdapter;
import com.baloch.motoparts.helpers.BillImageOCRHelper;
import com.baloch.motoparts.helpers.PermissionsHelper;
import com.baloch.motoparts.models.Part;
import com.baloch.motoparts.models.UploadBillItem;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.itextpdf.kernel.pdf.PdfReader;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.canvas.parser.PdfTextExtractor;

import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class BillUploadActivity extends AppCompatActivity {

    private static final int PICK_IMAGE_REQUEST = 1;
    private static final int PICK_PDF_REQUEST = 2;
    private static final int CAMERA_REQUEST = 3;

    private ImageView ivBillImage;
    private Button btnPickImage, btnPickPDF, btnCameraScan, btnProcessBill, btnAddItem, btnClearFile; // Added btnClearFile
    private EditText etPartName, etQuantity, etCostPrice, etBrand, etCategory;
    private RecyclerView rvBillItems;
    private TextView tvBillStatus;

    private DatabaseReference mDatabase;
    private UploadBillAdapter uploadBillAdapter;
    private List<UploadBillItem> uploadBillItems;
    private Uri selectedFileUri;
    private String currentBillName = "";
    private BillImageOCRHelper ocrHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bill_upload);

        mDatabase = FirebaseDatabase.getInstance("https://motoparts-5ec75-default-rtdb.asia-southeast1.firebasedatabase.app").getReference();

        ivBillImage = findViewById(R.id.iv_bill_image);
        btnPickImage = findViewById(R.id.btn_pick_image);
        btnPickPDF = findViewById(R.id.btn_pick_pdf);
        btnCameraScan = findViewById(R.id.btn_camera_scan);
        btnProcessBill = findViewById(R.id.btn_process_bill);
        btnAddItem = findViewById(R.id.btn_add_item);
        btnClearFile = findViewById(R.id.btn_clear_file); // Initialize the X button

        etPartName = findViewById(R.id.et_part_name);
        etQuantity = findViewById(R.id.et_quantity);
        etCostPrice = findViewById(R.id.et_cost_price);
        etBrand = findViewById(R.id.et_brand);
        etCategory = findViewById(R.id.et_category);

        rvBillItems = findViewById(R.id.rv_upload_bill_items);
        tvBillStatus = findViewById(R.id.tv_bill_status);

        uploadBillItems = new ArrayList<>();
        uploadBillAdapter = new UploadBillAdapter(uploadBillItems);
        rvBillItems.setLayoutManager(new LinearLayoutManager(this));
        rvBillItems.setAdapter(uploadBillAdapter);

        ocrHelper = new BillImageOCRHelper(this);

        btnPickImage.setOnClickListener(v -> pickImageFile());
        btnPickPDF.setOnClickListener(v -> pickPdfFile());
        btnCameraScan.setOnClickListener(v -> openCamera());
        btnAddItem.setOnClickListener(v -> addItemManually());
        btnProcessBill.setOnClickListener(v -> processBill());

        // Listener for the Cross (Clear) button
        btnClearFile.setOnClickListener(v -> clearBillSelection());
    }

    /**
     * Logic to clear the selected image/PDF and associated data
     */
    private void clearBillSelection() {
        ivBillImage.setImageResource(0);
        selectedFileUri = null;
        currentBillName = "";
        uploadBillItems.clear();
        uploadBillAdapter.notifyDataSetChanged();
        tvBillStatus.setText("Ready to upload");
        btnClearFile.setVisibility(View.GONE); // Hide the X button
        Toast.makeText(this, "Cleared", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PermissionsHelper.CAMERA_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                openCamera();
            } else {
                Toast.makeText(this, "Camera permission denied", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void pickImageFile() {
        Intent intent = new Intent(Intent.ACTION_PICK);
        intent.setType("image/*");
        startActivityForResult(intent, PICK_IMAGE_REQUEST);
    }

    private void pickPdfFile() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("application/pdf");
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        try {
            startActivityForResult(Intent.createChooser(intent, "Select PDF"), PICK_PDF_REQUEST);
        } catch (android.content.ActivityNotFoundException ex) {
            Toast.makeText(this, "Please install a file manager app", Toast.LENGTH_SHORT).show();
        }
    }

    private void openCamera() {
        if (PermissionsHelper.isCameraPermissionGranted(this)) {
            Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            if (cameraIntent.resolveActivity(getPackageManager()) != null) {
                startActivityForResult(cameraIntent, CAMERA_REQUEST);
            } else {
                Toast.makeText(this, "Camera not available", Toast.LENGTH_SHORT).show();
            }
        } else {
            PermissionsHelper.requestCameraPermission(this);
            Toast.makeText(this, "Please allow camera permission", Toast.LENGTH_SHORT).show();
        }
    }

    private void addItemManually() {
        String partName = etPartName.getText().toString().trim();
        String quantityStr = etQuantity.getText().toString().trim();
        String costPriceStr = etCostPrice.getText().toString().trim();
        String brand = etBrand.getText().toString().trim();
        String category = etCategory.getText().toString().trim();

        if (partName.isEmpty() || quantityStr.isEmpty() || costPriceStr.isEmpty() || brand.isEmpty() || category.isEmpty()) {
            Toast.makeText(this, "Fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            int qty = Integer.parseInt(quantityStr);
            double price = Double.parseDouble(costPriceStr);
            if (qty <= 0 || price <= 0) {
                Toast.makeText(this, "Quantity and price must be greater than 0", Toast.LENGTH_SHORT).show();
                return;
            }

            UploadBillItem item = new UploadBillItem(partName, qty, price, category, brand);
            uploadBillItems.add(item);
            uploadBillAdapter.notifyDataSetChanged();

            etPartName.setText("");
            etQuantity.setText("");
            etCostPrice.setText("");
            tvBillStatus.setText("Items added: " + uploadBillItems.size());
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid quantity or price", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == RESULT_OK && data != null) {
            // Show cross button whenever a file is successfully picked
            btnClearFile.setVisibility(View.VISIBLE);

            if (requestCode == PICK_IMAGE_REQUEST) {
                selectedFileUri = data.getData();
                ivBillImage.setImageURI(selectedFileUri);
                tvBillStatus.setText("Extracting text from image...");
                extractTextFromImage(selectedFileUri);

            } else if (requestCode == PICK_PDF_REQUEST) {
                selectedFileUri = data.getData();
                if (selectedFileUri != null) {
                    currentBillName = "Bill_" + System.currentTimeMillis();
                    tvBillStatus.setText("Extracting PDF...");
                    // Note: You might want to show a PDF icon in ivBillImage here
                    ivBillImage.setImageResource(android.R.drawable.picture_frame);
                    extractPdfItems(selectedFileUri);
                }

            } else if (requestCode == CAMERA_REQUEST) {
                Bitmap photoBitmap = (Bitmap) data.getExtras().get("data");
                if (photoBitmap != null) {
                    ivBillImage.setImageBitmap(photoBitmap);
                    tvBillStatus.setText("Extracting text from camera photo...");
                    extractTextFromBitmap(photoBitmap);
                }
            }
        }
    }

    private void extractTextFromImage(Uri imageUri) {
        ocrHelper.extractTextFromImage(imageUri, new BillImageOCRHelper.OCRCallback() {
            @Override
            public void onOCRSuccess(String extractedText) {
                parseAndAddItems(extractedText);
                tvBillStatus.setText("✓ Image extracted: " + uploadBillItems.size() + " items found");
            }

            @Override
            public void onOCRError(String errorMessage) {
                tvBillStatus.setText("Error: " + errorMessage);
            }
        });
    }

    private void extractTextFromBitmap(Bitmap bitmap) {
        ocrHelper.extractTextFromBitmap(bitmap, new BillImageOCRHelper.OCRCallback() {
            @Override
            public void onOCRSuccess(String extractedText) {
                parseAndAddItems(extractedText);
                tvBillStatus.setText("✓ Photo extracted: " + uploadBillItems.size() + " items found");
            }

            @Override
            public void onOCRError(String errorMessage) {
                tvBillStatus.setText("Error: " + errorMessage);
            }
        });
    }

    private void extractPdfItems(Uri pdfUri) {
        try {
            InputStream inputStream = getContentResolver().openInputStream(pdfUri);
            PdfReader reader = new PdfReader(inputStream);
            PdfDocument pdfDoc = new PdfDocument(reader);
            StringBuilder fullText = new StringBuilder();
            for (int i = 1; i <= pdfDoc.getNumberOfPages(); i++) {
                fullText.append(PdfTextExtractor.getTextFromPage(pdfDoc.getPage(i))).append("\n");
            }
            pdfDoc.close();
            reader.close();
            inputStream.close();
            parseAndAddItems(fullText.toString());
            tvBillStatus.setText("✓ PDF extracted: " + uploadBillItems.size() + " items found");
        } catch (Exception e) {
            tvBillStatus.setText("Error: " + e.getMessage());
        }
    }

    private void parseAndAddItems(String text) {
        String[] lines = text.split("\n");
        Pattern numberPattern = Pattern.compile("\\d+(\\.\\d{1,2})?");
        for (String line : lines) {
            line = line.trim();
            if (line.isEmpty() || line.length() < 5) continue;
            String lowerLine = line.toLowerCase();
            if (lowerLine.contains("total") || lowerLine.contains("invoice") || lowerLine.contains("qty"))
                continue;

            try {
                Matcher matcher = numberPattern.matcher(line);
                List<Double> numbers = new ArrayList<>();
                while (matcher.find()) {
                    numbers.add(Double.parseDouble(matcher.group()));
                }

                if (numbers.size() >= 2) {
                    String partName = line.replaceAll("\\d+(\\.\\d{1,2})?\\s*", " ").trim();
                    int quantity = (int) Math.round(numbers.get(0));
                    double costPrice = numbers.get(1);
                    if (costPrice < 10 || quantity <= 0) continue;

                    uploadBillItems.add(new UploadBillItem(partName, quantity, costPrice, "General", "Unknown"));
                    uploadBillAdapter.notifyDataSetChanged();
                }
            } catch (Exception ignored) {
            }
        }
    }

    private void processBill() {
        if (uploadBillItems.isEmpty()) {
            Toast.makeText(this, "Add items to bill first", Toast.LENGTH_SHORT).show();
            return;
        }
        tvBillStatus.setText("Processing...");
        updateInventoryFromBill();
    }

    private void updateInventoryFromBill() {
        mDatabase.child("parts").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                int itemsUpdated = 0, itemsCreated = 0;
                for (UploadBillItem uploadItem : uploadBillItems) {
                    boolean partFound = false;
                    for (DataSnapshot partSnapshot : snapshot.getChildren()) {
                        Part existingPart = partSnapshot.getValue(Part.class);
                        if (existingPart != null && existingPart.getName() != null &&
                                existingPart.getName().equalsIgnoreCase(uploadItem.getPartName())) {
                            existingPart.setQuantity(existingPart.getQuantity() + uploadItem.getQuantity());
                            existingPart.setCostPrice(uploadItem.getCostPrice());
                            existingPart.setWholesalePrice(uploadItem.getCostPrice() * 1.3);
                            mDatabase.child("parts").child(partSnapshot.getKey()).setValue(existingPart);
                            itemsUpdated++;
                            partFound = true;
                            break;
                        }
                    }
                    if (!partFound) {
                        createNewPart(uploadItem);
                        itemsCreated++;
                    }
                }
                saveBillRecord(itemsUpdated, itemsCreated);
                Toast.makeText(BillUploadActivity.this, "Inventory Updated Successfully", Toast.LENGTH_LONG).show();
                clearBill();
            }

            @Override
            public void onCancelled(DatabaseError error) {
                tvBillStatus.setText("✗ Error");
            }
        });
    }

    private void saveBillRecord(int updated, int created) {
        String billId = mDatabase.child("bills").push().getKey();
        String date = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss", Locale.US).format(new Date());
        java.util.Map<String, Object> billData = new java.util.HashMap<>();
        billData.put("billId", billId);
        billData.put("date", date);
        billData.put("itemsUpdated", updated);
        billData.put("itemsCreated", created);
        billData.put("totalItems", uploadBillItems.size());
        if (billId != null) mDatabase.child("bills").child(billId).setValue(billData);
    }

    private void createNewPart(UploadBillItem uploadItem) {
        String partId = mDatabase.child("parts").push().getKey();
        Part newPart = new Part();
        newPart.setPartId(partId);
        newPart.setName(uploadItem.getPartName());
        newPart.setBrand(uploadItem.getBrand());
        newPart.setCategory(uploadItem.getCategory());
        newPart.setQuantity(uploadItem.getQuantity());
        newPart.setCostPrice(uploadItem.getCostPrice());
        newPart.setWholesalePrice(uploadItem.getCostPrice() * 1.3);
        newPart.setReorderLevel(5);
        if (partId != null) mDatabase.child("parts").child(partId).setValue(newPart);
    }

    private void clearBill() {
        uploadBillItems.clear();
        uploadBillAdapter.notifyDataSetChanged();
        etBrand.setText("");
        etCategory.setText("");
        etPartName.setText("");
        etQuantity.setText("");
        etCostPrice.setText("");
        ivBillImage.setImageResource(0);
        selectedFileUri = null;
        btnClearFile.setVisibility(View.GONE); // Hide X button on full success
        tvBillStatus.setText("Ready to upload new bill");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (ocrHelper != null) ocrHelper.cleanup();
    }
}