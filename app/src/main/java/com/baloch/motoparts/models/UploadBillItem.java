package com.baloch.motoparts.models;

public class UploadBillItem {
    private String partName;
    private int quantity;
    private double costPrice;
    private String category;
    private String brand;

    // Empty constructor
    public UploadBillItem() {
    }

    // Basic constructor
    public UploadBillItem(String partName, int quantity, double costPrice) {
        this.partName = partName;
        this.quantity = quantity;
        this.costPrice = costPrice;
        this.category = "General";
        this.brand = "Unknown";
    }

    // Full constructor
    public UploadBillItem(String partName, int quantity, double costPrice, String category, String brand) {
        this.partName = partName;
        this.quantity = quantity;
        this.costPrice = costPrice;
        this.category = category;
        this.brand = brand;
    }

    // Getters and Setters
    public String getPartName() {
        return partName;
    }

    public void setPartName(String partName) {
        this.partName = partName;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public double getCostPrice() {
        return costPrice;
    }

    public void setCostPrice(double costPrice) {
        this.costPrice = costPrice;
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

    @Override
    public String toString() {
        return partName + " x" + quantity + " @ Rs." + costPrice + " (" + brand + ")";
    }
}