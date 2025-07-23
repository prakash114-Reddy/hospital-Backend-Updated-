package com.example.hospital.service;

import com.razorpay.RazorpayException;

public interface PaymentService {
    String createOrder(double amount) throws RazorpayException;
}
