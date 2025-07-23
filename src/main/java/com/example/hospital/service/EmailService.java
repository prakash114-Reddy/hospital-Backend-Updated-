// src/main/java/com/example/hospital/service/EmailService.java
package com.example.hospital.service;

public interface EmailService {
    /**
     * Sends an OTP email to the specified recipient.
     * The implementation will handle the actual sending mechanism (e.g., Mailtrap API).
     *
     * @param toEmail The recipient's email address.
     * @param otp     The One-Time Password to be included in the email.
     * @return true if the email was successfully sent, false otherwise.
     */
    boolean sendOtpEmail(String toEmail, String otp);
}