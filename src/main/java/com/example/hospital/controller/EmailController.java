// src/main/java/com/example/hospital/controller/EmailController.java
package com.example.hospital.controller;

import com.example.hospital.service.UserService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map; // ✅ Import Map

@RestController
@RequestMapping("/api/otp")
@CrossOrigin(origins = "http://localhost:4200")
public class EmailController {

    @Autowired
    private UserService userService;

    // ✅ UPDATED: Request OTP Endpoint - now takes email
    @PostMapping("/send-otp")
    public ResponseEntity<String> sendOtp(@RequestParam String email) { // Changed parameter to email
        return userService.sendOtpForVerification(email);
    }

    // ✅ UPDATED: Verify OTP Endpoint - now takes email and returns Map
    @PostMapping("/verify-otp")
    public ResponseEntity<Map<String, Object>> verifyOtp( // Changed return type to Map
            @RequestParam String email, // Changed parameter to email
            @RequestParam String otp) {
        return userService.verifyOtp(email, otp);
    }
}