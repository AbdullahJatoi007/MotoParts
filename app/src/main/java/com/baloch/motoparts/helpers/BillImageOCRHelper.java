package com.baloch.motoparts.helpers;

import android.content.Context;
import android.graphics.Bitmap;
import android.net.Uri;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.Text;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.TextRecognizer;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;

import java.io.IOException;

public class BillImageOCRHelper {

    private Context context;
    private TextRecognizer recognizer;
    private OCRCallback callback;

    public interface OCRCallback {
        void onOCRSuccess(String extractedText);
        void onOCRError(String errorMessage);
    }

    public BillImageOCRHelper(Context context) {
        this.context = context;
        // Initialize ML Kit Text Recognizer
        this.recognizer = TextRecognition.getClient(new TextRecognizerOptions.Builder().build());
    }

    /**
     * Extract text from image URI
     */
    public void extractTextFromImage(Uri imageUri, OCRCallback callback) {
        this.callback = callback;

        try {
            InputImage image = InputImage.fromFilePath(context, imageUri);
            processImage(image);
        } catch (IOException e) {
            callback.onOCRError("Error loading image: " + e.getMessage());
        }
    }

    /**
     * Extract text from Bitmap (for camera capture)
     */
    public void extractTextFromBitmap(Bitmap bitmap, OCRCallback callback) {
        this.callback = callback;

        try {
            InputImage image = InputImage.fromBitmap(bitmap, 0);
            processImage(image);
        } catch (IllegalArgumentException e) {
            callback.onOCRError("Error processing bitmap: " + e.getMessage());
        }
    }

    /**
     * Process image and extract text
     */
    private void processImage(InputImage image) {
        recognizer.process(image)
                .addOnSuccessListener(result -> {
                    String extractedText = result.getText();

                    if (extractedText.isEmpty()) {
                        callback.onOCRError("No text found in image");
                    } else {
                        callback.onOCRSuccess(extractedText);
                    }
                })
                .addOnFailureListener(e -> {
                    callback.onOCRError("OCR Failed: " + e.getMessage());
                })
                .addOnCompleteListener(task -> {
                    // Clean up
                });
    }

    /**
     * Release resources
     */
    public void cleanup() {
        if (recognizer != null) {
            try {
                recognizer.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}