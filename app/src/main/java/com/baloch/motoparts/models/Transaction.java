package com.baloch.motoparts.models;

import java.io.Serializable;
import java.util.List;

public class Transaction implements Serializable {
    private String transactionId;
    private List<BillItem> items;
    private double totalAmount;
    private String date;
    private String billNumber;
    private String customerName;      // Customer name
    private double cashReceived;      // Cash received amount
    private double changeAmount;      // Change to return

    // Empty constructor (required by Firebase)
    public Transaction() {
    }

    // Original constructor (backward compatible)
    public Transaction(String transactionId, List<BillItem> items, double totalAmount,
                       String date, String billNumber) {
        this.transactionId = transactionId;
        this.items = items;
        this.totalAmount = totalAmount;
        this.date = date;
        this.billNumber = billNumber;
        this.customerName = "Walk-in Customer";
        this.cashReceived = 0;
        this.changeAmount = 0;
    }

    // Full constructor with customer details
    public Transaction(String transactionId, List<BillItem> items, double totalAmount,
                       String date, String billNumber, String customerName,
                       double cashReceived, double changeAmount) {
        this.transactionId = transactionId;
        this.items = items;
        this.totalAmount = totalAmount;
        this.date = date;
        this.billNumber = billNumber;
        this.customerName = customerName;
        this.cashReceived = cashReceived;
        this.changeAmount = changeAmount;
    }

    // Getters and Setters
    public String getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }

    public List<BillItem> getItems() {
        return items;
    }

    public void setItems(List<BillItem> items) {
        this.items = items;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getBillNumber() {
        return billNumber;
    }

    public void setBillNumber(String billNumber) {
        this.billNumber = billNumber;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public double getCashReceived() {
        return cashReceived;
    }

    public void setCashReceived(double cashReceived) {
        this.cashReceived = cashReceived;
    }

    public double getChangeAmount() {
        return changeAmount;
    }

    public void setChangeAmount(double changeAmount) {
        this.changeAmount = changeAmount;
    }

    @Override
    public String toString() {
        return "Transaction{" +
                "transactionId='" + transactionId + '\'' +
                ", billNumber='" + billNumber + '\'' +
                ", customerName='" + customerName + '\'' +
                ", totalAmount=" + totalAmount +
                ", cashReceived=" + cashReceived +
                ", changeAmount=" + changeAmount +
                ", date='" + date + '\'' +
                '}';
    }
}