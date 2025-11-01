package com.baloch.motoparts.helpers;

import android.content.Context;
import android.net.Uri;
import android.os.CancellationSignal;
import android.os.ParcelFileDescriptor;
import android.print.PageRange;
import android.print.PrintAttributes;
import android.print.PrintDocumentAdapter;
import android.print.PrintDocumentInfo;
import android.print.PrintManager;
import android.widget.Toast;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;

public class DirectPrinterHelper {

    /**
     * Print PDF file using Android Print Framework
     * Works with HP printers and most other network printers
     */
    public static void printPdfDirect(Context context, String pdfFilePath, String jobName) {
        try {
            PrintManager printManager = (PrintManager) context.getSystemService(Context.PRINT_SERVICE);

            if (printManager != null) {
                PrintDocumentAdapter adapter = new PrintDocumentAdapter() {
                    @Override
                    public void onLayout(PrintAttributes oldAttributes, PrintAttributes newAttributes,
                                         CancellationSignal cancellationSignal, LayoutResultCallback callback,
                                         android.os.Bundle extras) {
                        if (cancellationSignal.isCanceled()) {
                            callback.onLayoutCancelled();
                            return;
                        }

                        PrintDocumentInfo info = new PrintDocumentInfo.Builder(jobName)
                                .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                                .build();

                        callback.onLayoutFinished(info, true);
                    }

                    @Override
                    public void onWrite(PageRange[] pages, ParcelFileDescriptor destination,
                                        CancellationSignal cancellationSignal, WriteResultCallback callback) {
                        try {
                            // Copy PDF file to destination
                            File pdfFile = new File(pdfFilePath);

                            if (!pdfFile.exists()) {
                                callback.onWriteFailed("PDF file not found: " + pdfFilePath);
                                return;
                            }

                            FileInputStream inputStream = new FileInputStream(pdfFile);
                            FileOutputStream outputStream = new FileOutputStream(destination.getFileDescriptor());

                            byte[] buffer = new byte[1024];
                            int bytesRead;

                            while ((bytesRead = inputStream.read(buffer)) != -1) {
                                if (cancellationSignal.isCanceled()) {
                                    callback.onWriteCancelled();
                                    inputStream.close();
                                    outputStream.close();
                                    return;
                                }
                                outputStream.write(buffer, 0, bytesRead);
                            }

                            outputStream.flush();
                            outputStream.close();
                            inputStream.close();

                            callback.onWriteFinished(pages);

                        } catch (IOException e) {
                            callback.onWriteFailed("Error writing PDF: " + e.getMessage());
                        }
                    }
                };

                // Start print job
                printManager.print(jobName, adapter, new PrintAttributes.Builder().build());
                Toast.makeText(context, "Print dialog opened. Select your HP printer.", Toast.LENGTH_LONG).show();

            } else {
                Toast.makeText(context, "Print service not available", Toast.LENGTH_SHORT).show();
            }

        } catch (Exception e) {
            Toast.makeText(context, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Alternative: Using Android's built-in PDF printer
     */
    public static void printPdfSimple(Context context, String pdfFilePath) {
        try {
            File pdfFile = new File(pdfFilePath);

            if (!pdfFile.exists()) {
                Toast.makeText(context, "PDF file not found", Toast.LENGTH_SHORT).show();
                return;
            }

            PrintManager printManager = (PrintManager) context.getSystemService(Context.PRINT_SERVICE);

            if (printManager != null) {
                // Use default print adapter
                String jobName = "Bill_" + System.currentTimeMillis();
                printManager.print(jobName, new SimplePdfAdapter(pdfFilePath),
                        new PrintAttributes.Builder().build());
            }

        } catch (Exception e) {
            Toast.makeText(context, "Printing error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Simple PDF print adapter
     */
    private static class SimplePdfAdapter extends PrintDocumentAdapter {
        private String filePath;

        public SimplePdfAdapter(String filePath) {
            this.filePath = filePath;
        }

        @Override
        public void onLayout(PrintAttributes oldAttributes, PrintAttributes newAttributes,
                             CancellationSignal cancellationSignal, LayoutResultCallback callback,
                             android.os.Bundle extras) {
            if (cancellationSignal.isCanceled()) {
                callback.onLayoutCancelled();
                return;
            }

            PrintDocumentInfo info = new PrintDocumentInfo.Builder("document")
                    .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                    .build();

            callback.onLayoutFinished(info, true);
        }

        @Override
        public void onWrite(PageRange[] pages, ParcelFileDescriptor destination,
                            CancellationSignal cancellationSignal, WriteResultCallback callback) {
            try {
                FileInputStream in = new FileInputStream(filePath);
                FileOutputStream out = new FileOutputStream(destination.getFileDescriptor());

                byte[] buf = new byte[16384];
                int bytesRead;

                while ((bytesRead = in.read(buf)) > 0) {
                    out.write(buf, 0, bytesRead);
                }

                in.close();
                out.close();

                callback.onWriteFinished(pages);

            } catch (IOException e) {
                callback.onWriteFailed(e.toString());
            }
        }
    }
}