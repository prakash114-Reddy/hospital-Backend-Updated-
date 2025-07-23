package com.example.hospital.serviceImpl;

import com.example.hospital.service.PaymentService;
import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import org.json.JSONObject;
import org.springframework.stereotype.Service;

@Service
public class PaymentServiceImpl implements PaymentService {

    @Override
    public String createOrder(double amount) throws RazorpayException {
        RazorpayClient razorpay = new RazorpayClient("rzp_test_01PUUhgE2krBQm", "oLAW1tRxIGlQoT5GjnjgYruh");

        JSONObject orderRequest = new JSONObject();
        orderRequest.put("amount", (int) (amount * 100)); // Convert rupees to paise
        orderRequest.put("currency", "INR");
        orderRequest.put("receipt", "txn_" + System.currentTimeMillis());
        orderRequest.put("payment_capture", 1); // auto-capture = 1

        Order order = razorpay.orders.create(orderRequest);
        return order.toString();  // returning full order JSON to frontend
    }
}
