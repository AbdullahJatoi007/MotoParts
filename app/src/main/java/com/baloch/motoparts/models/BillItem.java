package com.baloch.motoparts.models;

import java.io.Serializable;

public class BillItem implements Serializable {
    private String partId;
    private String partName;
    private double price;           // Wholesale price per unit
    private int quantity;
    private double totalPrice;      // Total for this item (price * quantity)
    private double discount;        // Discount amount
    private double tax;             // Tax amount
    private String category;        // Part category
    private String brand;           // Part brand

    // Empty constructor (required by Firebase)
    public BillItem() {
    }

    // Basic constructor (original)
    public BillItem(String partId, String partName, double price, int quantity) {
        this.partId = partId;
        this.partName = partName;
        this.price = price;
        this.quantity = quantity;
        this.totalPrice = price * quantity;
        this.discount = 0;
        this.tax = 0;
        this.category = "";
        this.brand = "";
    }

    // Extended constructor with category and brand
    public BillItem(String partId, String partName, double price, int quantity,
                    String category, String brand) {
        this.partId = partId;
        this.partName = partName;
        this.price = price;
        this.quantity = quantity;
        this.totalPrice = price * quantity;
        this.discount = 0;
        this.tax = 0;
        this.category = category;
        this.brand = brand;
    }

    // Full constructor with all parameters
    public BillItem(String partId, String partName, double price, int quantity,
                    String category, String brand, double discount, double tax) {
        this.partId = partId;
        this.partName = partName;
        this.price = price;
        this.quantity = quantity;
        this.totalPrice = price * quantity;
        this.discount = discount;
        this.tax = tax;
        this.category = category;
        this.brand = brand;
    }

    // ===== Getters and Setters =====

    public String getPartId() {
        return partId;
    }

    public void setPartId(String partId) {
        this.partId = partId;
    }

    public String getPartName() {
        return partName;
    }

    public void setPartName(String partName) {
        this.partName = partName;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
        calculateTotal();
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
        calculateTotal();
    }

    public double getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(double totalPrice) {
        this.totalPrice = totalPrice;
    }

    public double getDiscount() {
        return discount;
    }

    public void setDiscount(double discount) {
        this.discount = discount;
    }

    public double getTax() {
        return tax;
    }

    public void setTax(double tax) {
        this.tax = tax;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    // ===== Helper Methods =====

    /**
     * Calculate total price: (price * quantity) - discount + tax
     */
    private void calculateTotal() {
        this.totalPrice = (price * quantity) - discount + tax;
    }

    /**
     * Get subtotal (before discount and tax)
     */
    public double getSubtotal() {
        return price * quantity;
    }

    /**
     * Get final total with discount and tax
     */
    public double getFinalTotal() {
        return (price * quantity) - discount + tax;
    }

    /**
     * Apply discount percentage (e.g., 10 for 10%)
     */
    public void applyDiscountPercent(double percent) {
        double subtotal = price * quantity;
        this.discount = (subtotal * percent) / 100;
        calculateTotal();
    }

    /**
     * Apply tax percentage (e.g., 17 for 17% GST)
     */
    public void applyTaxPercent(double percent) {
        double subtotal = price * quantity;
        this.tax = (subtotal * percent) / 100;
        calculateTotal();
    }

    /**
     * Get profit margin (wholesale price - cost)
     */
    public double getProfitMargin() {
        return (price - 0) * quantity;
    }

    /**
     * Format display string for bill item
     */
    @Override
    public String toString() {
        return partName + " x" + quantity + " @ Rs." + String.format("%.2f", price) +
                " = Rs." + String.format("%.2f", getFinalTotal());
    }
}