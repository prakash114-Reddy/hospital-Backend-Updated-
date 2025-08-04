// src/main/java/com/yourprojectname/hospitalmanagement/dto/PaymentOrderResponse.java
package com.example.hospital.dto; // Adjust package name as per your project structure

public class PaymentOrderResponse {
    private String orderId;
    private String currency;
    private Double amount; // Amount in rupees, for frontend display
    private String keyId; // Your Razorpay Key ID, needed by frontend

    // Constructor
    public PaymentOrderResponse(String orderId, String currency, Double amount, String keyId) {
        this.orderId = orderId;
        this.currency = currency;
        this.amount = amount;
        this.keyId = keyId;
    }

    // Getters and Setters
    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public Double getAmount() {
        return amount;
    }

    public void setAmount(Double amount) {
        this.amount = amount;
    }

    public String getKeyId() {
        return keyId;
    }

    public void setKeyId(String keyId) {
        this.keyId = keyId;
    }
}