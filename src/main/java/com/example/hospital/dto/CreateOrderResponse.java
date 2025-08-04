package com.example.hospital.dto;

public class CreateOrderResponse {
    private String orderId;
    private int amount;     // in paise
    private String currency;
    private String keyId;

    public CreateOrderResponse(String orderId, int amount, String currency, String keyId) {
        this.orderId = orderId;
        this.amount = amount;
        this.currency = currency;
        this.keyId = keyId;
    }

    public String getOrderId() { return orderId; }
    public int getAmount() { return amount; }
    public String getCurrency() { return currency; }
    public String getKeyId() { return keyId; }
}
