package com.baloch.motoparts.models;

public class Part {
    private String partId;
    private String name;
    private String category;
    private String brand;
    private double costPrice;
    private double wholesalePrice;
    private int quantity;
    private int reorderLevel;

    // Empty constructor (required by Firebase)
    public Part() {
    }

    // Constructor with all parameters
    public Part(String partId, String name, String category, String brand,
                double costPrice, double wholesalePrice, int quantity, int reorderLevel) {
        this.partId = partId;
        this.name = name;
        this.category = category;
        this.brand = brand;
        this.costPrice = costPrice;
        this.wholesalePrice = wholesalePrice;
        this.quantity = quantity;
        this.reorderLevel = reorderLevel;
    }

    // Getters and Setters
    public String getPartId() {
        return partId;
    }

    public void setPartId(String partId) {
        this.partId = partId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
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

    public double getCostPrice() {
        return costPrice;
    }

    public void setCostPrice(double costPrice) {
        this.costPrice = costPrice;
    }

    public double getWholesalePrice() {
        return wholesalePrice;
    }

    public void setWholesalePrice(double wholesalePrice) {
        this.wholesalePrice = wholesalePrice;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public int getReorderLevel() {
        return reorderLevel;
    }

    public void setReorderLevel(int reorderLevel) {
        this.reorderLevel = reorderLevel;
    }
}