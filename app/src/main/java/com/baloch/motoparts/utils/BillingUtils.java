// ===== BillingUtils.java - Helper class for billing operations =====
package com.baloch.motoparts.utils;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Environment;
import android.widget.Toast;

import com.baloch.motoparts.models.BillItem;
import com.baloch.motoparts.models.Transaction;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import com.itextpdf.kernel.colors.ColorConstants;

import java.io.File;
import java.io.IOException;

public class BillingUtils {

    /**
     * Generate PDF bill and save to device
     */
    public static String generatePdfBill(Context context, Transaction transaction, String shopName, String shopPhone) {
        try {
            // Create directory for bills
            File billsDir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS), "MotoParts_Bills");
            if (!billsDir.exists()) {
                billsDir.mkdirs();
            }

            // Create PDF file
            String fileName = transaction.getBillNumber() + ".pdf";
            File pdfFile = new File(billsDir, fileName);
            String filePath = pdfFile.getAbsolutePath();

            // Create PDF writer
            PdfWriter writer = new PdfWriter(filePath);
            PdfDocument pdfDoc = new PdfDocument(writer);
            Document document = new Document(pdfDoc);

            // Create bold font
            PdfFont boldFont = PdfFontFactory.createFont();
            PdfFont regularFont = PdfFontFactory.createFont();

            // ===== Header =====
            Paragraph header = new Paragraph(shopName)
                    .setFontSize(20)
                    .setFont(boldFont)
                    .setTextAlignment(TextAlignment.CENTER);
            document.add(header);

            Paragraph subHeader = new Paragraph("Motorcycle Parts - Invoice")
                    .setFontSize(14)
                    .setTextAlignment(TextAlignment.CENTER);
            document.add(subHeader);

            Paragraph shopInfo = new Paragraph("Phone: " + shopPhone)
                    .setFontSize(10)
                    .setTextAlignment(TextAlignment.CENTER)
                    .setMarginBottom(12);
            document.add(shopInfo);

            // ===== Bill Details =====
            Paragraph billDetails = new Paragraph()
                    .add("Bill Number: ").add(transaction.getBillNumber()).add("\n")
                    .add("Date: ").add(transaction.getDate()).add("\n")
                    .add("Customer: ").add(transaction.getCustomerName()).add("\n")
                    .setFontSize(11)
                    .setMarginBottom(12);
            document.add(billDetails);

            // ===== Items Table =====
            float[] columnWidths = {3, 2, 2, 2, 2};
            Table table = new Table(UnitValue.createPercentArray(columnWidths));
            table.setWidth(UnitValue.createPercentValue(100));
            table.setMarginBottom(12);

            // Table Headers
            table.addCell(createTableHeader("Item Name"));
            table.addCell(createTableHeader("Qty"));
            table.addCell(createTableHeader("Price"));
            table.addCell(createTableHeader("Discount"));
            table.addCell(createTableHeader("Total"));

            // Table Rows
            double subtotal = 0;
            double totalDiscount = 0;
            double totalTax = 0;

            for (BillItem item : transaction.getItems()) {
                table.addCell(item.getPartName());
                table.addCell(String.valueOf(item.getQuantity()));
                table.addCell("Rs. " + String.format("%.2f", item.getPrice()));
                table.addCell("Rs. " + String.format("%.2f", item.getDiscount()));
                table.addCell("Rs. " + String.format("%.2f", item.getFinalTotal()));

                subtotal += item.getSubtotal();
                totalDiscount += item.getDiscount();
                totalTax += item.getTax();
            }

            document.add(table);

            // ===== Summary =====
            Paragraph summary = new Paragraph()
                    .add("Subtotal: Rs. ").add(String.format("%.2f", subtotal)).add("\n")
                    .add("Discount: -Rs. ").add(String.format("%.2f", totalDiscount)).add("\n")
                    .add("Tax: +Rs. ").add(String.format("%.2f", totalTax)).add("\n")
                    .setMarginTop(12)
                    .setMarginBottom(12);
            document.add(summary);

            Paragraph total = new Paragraph("Total: Rs. " + String.format("%.2f", transaction.getTotalAmount()))
                    .setFontSize(14)
                    .setFont(boldFont)
                    .setTextAlignment(TextAlignment.RIGHT)
                    .setMarginBottom(16);
            document.add(total);

            // ===== Payment Section =====
            if (transaction.getCashReceived() > 0) {
                Paragraph payment = new Paragraph()
                        .add("Cash Received: Rs. ").add(String.format("%.2f", transaction.getCashReceived())).add("\n")
                        .add("Change: Rs. ").add(String.format("%.2f", transaction.getChangeAmount())).add("\n")
                        .setFontSize(11)
                        .setMarginBottom(12);
                document.add(payment);
            }

            // ===== Footer =====
            Paragraph footer = new Paragraph("Thank You for Your Business!")
                    .setFontSize(10)
                    .setTextAlignment(TextAlignment.CENTER);
            document.add(footer);

            document.close();

            Toast.makeText(context, "PDF saved: " + filePath, Toast.LENGTH_SHORT).show();
            return filePath;

        } catch (Exception e) {
            Toast.makeText(context, "Error generating PDF: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Create table header cell with background color
     */
    private static com.itextpdf.layout.element.Cell createTableHeader(String text) {
        try {
            PdfFont boldFont = PdfFontFactory.createFont();
            return new com.itextpdf.layout.element.Cell()
                    .add(new Paragraph(text).setFont(boldFont).setFontColor(ColorConstants.WHITE))
                    .setBackgroundColor(ColorConstants.BLACK)
                    .setTextAlignment(TextAlignment.CENTER);
        } catch (IOException e) {
            return new com.itextpdf.layout.element.Cell()
                    .add(new Paragraph(text).setFontColor(ColorConstants.WHITE))
                    .setBackgroundColor(ColorConstants.BLACK)
                    .setTextAlignment(TextAlignment.CENTER);
        }
    }

    /**
     * Share bill via email, WhatsApp, etc.
     */
    public static void shareBill(Context context, String filePath, String billNumber) {
        try {
            File file = new File(filePath);
            Uri fileUri = androidx.core.content.FileProvider.getUriForFile(context,
                    context.getApplicationContext().getPackageName() + ".provider", file);

            Intent shareIntent = new Intent();
            shareIntent.setAction(Intent.ACTION_SEND);
            shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Bill: " + billNumber);
            shareIntent.putExtra(Intent.EXTRA_TEXT, "Please find attached the bill for your purchase.");
            shareIntent.putExtra(Intent.EXTRA_STREAM, fileUri);
            shareIntent.setType("application/pdf");
            shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

            context.startActivity(Intent.createChooser(shareIntent, "Share Bill via"));

        } catch (Exception e) {
            Toast.makeText(context, "Error sharing bill: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
    }

    /**
     * Print bill via printer
     */
    public static void printBill(Context context, String filePath) {
        try {
            File file = new File(filePath);
            Uri fileUri = androidx.core.content.FileProvider.getUriForFile(context,
                    context.getApplicationContext().getPackageName() + ".provider", file);

            Intent printIntent = new Intent("android.intent.action.PRINT");
            printIntent.setDataAndType(fileUri, "application/pdf");
            printIntent.setFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

            context.startActivity(printIntent);

        } catch (Exception e) {
            Toast.makeText(context, "Error printing bill: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
    }

    /**
     * Get formatted bill summary text
     */
    public static String getBillSummary(Transaction transaction) {
        double subtotal = 0;
        double totalDiscount = 0;
        double totalTax = 0;

        for (BillItem item : transaction.getItems()) {
            subtotal += item.getSubtotal();
            totalDiscount += item.getDiscount();
            totalTax += item.getTax();
        }

        return "Bill #: " + transaction.getBillNumber() + "\n" +
                "Date: " + transaction.getDate() + "\n" +
                "Items: " + transaction.getItems().size() + "\n" +
                "Subtotal: Rs. " + String.format("%.2f", subtotal) + "\n" +
                "Discount: Rs. " + String.format("%.2f", totalDiscount) + "\n" +
                "Tax: Rs. " + String.format("%.2f", totalTax) + "\n" +
                "Total: Rs. " + String.format("%.2f", transaction.getTotalAmount());
    }

    /**
     * Get bill text for SMS/WhatsApp
     */
    public static String getBillTextForShare(Transaction transaction, String shopName) {
        StringBuilder text = new StringBuilder();
        text.append("*").append(shopName).append(" - Invoice*\n\n");
        text.append("Bill #: ").append(transaction.getBillNumber()).append("\n");
        text.append("Date: ").append(transaction.getDate()).append("\n\n");

        text.append("*Items:*\n");
        for (BillItem item : transaction.getItems()) {
            text.append("• ").append(item.getPartName()).append("\n");
            text.append("  Qty: ").append(item.getQuantity()).append(" x Rs.")
                    .append(String.format("%.2f", item.getPrice())).append("\n");
            text.append("  Total: Rs.").append(String.format("%.2f", item.getFinalTotal())).append("\n\n");
        }

        text.append("*Total Amount: Rs.").append(String.format("%.2f", transaction.getTotalAmount())).append("*\n\n");
        text.append("Thank you for your business!");

        return text.toString();
    }
}