// src/main/java/com/example/hospital/serviceImpl/EmailServiceImpl.java
package com.example.hospital.serviceImpl;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate; // Import RestTemplate

import com.example.hospital.service.EmailService; // Import the EmailService interface

import java.util.List;
import java.util.Map;
import java.util.HashMap; // Import HashMap (needed if not using Java 9+ Map.of() directly for empty/dynamic maps)

@Service // Mark this class as a Spring Service
public class EmailServiceImpl implements EmailService {

    // Inject values from application.properties
    @Value("${mailtrap.api.url}")
    private String mailtrapApiUrl;

    @Value("${mailtrap.api.token}")
    private String mailtrapApiToken;

    @Value("${mailtrap.from.email}")
    private String fromEmail;

    @Value("${mailtrap.from.name}")
    private String fromName;

    // Initialize RestTemplate.
    // It's generally better practice to configure this as a @Bean in a @Configuration class
    // for more advanced settings (e.g., connection pooling, error handling).
    // For this example, direct instantiation is acceptable.
    private final RestTemplate restTemplate = new RestTemplate();

    /**
     * Sends an OTP email to the specified recipient using the Mailtrap HTTP API.
     * This method implements the sole method defined in the EmailService interface.
     *
     * @param toEmail The recipient's email address.
     * @param otp     The One-Time Password to be sent.
     * @return true if the email was sent successfully, false otherwise.
     */
    @Override // This annotation indicates that this method implements a method from the interface.
    public boolean sendOtpEmail(String toEmail, String otp) {
        // Set HTTP Headers for the Mailtrap API request
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(mailtrapApiToken); // Authenticate with Bearer token

        // Construct the JSON request body as per Mailtrap API documentation
        // This structure matches the `curl --data-raw` example you provided earlier.
        Map<String, Object> body = new HashMap<>();
        body.put("from", Map.of("email", fromEmail, "name", fromName)); // Sender details
        body.put("to", List.of(Map.of("email", toEmail))); // Recipient list (Mailtrap expects a list of to objects)
        body.put("subject", "Your Hospital Management System OTP"); // Email subject line
        body.put("text", "Dear User,\n\nYour One-Time Password (OTP) for Hospital Management System verification is: " + otp + "\n\nThis OTP is valid for 5 minutes. Please do not share it with anyone.\n\nThank you,\nHospital Management Team");
        // You can uncomment the 'html' field and provide HTML content if you want a richer email format.
        // body.put("html", "<p>Dear User,</p><p>Your <b>One-Time Password (OTP)</b> for Hospital Management System verification is: <strong>" + otp + "</strong></p><p>This OTP is valid for 5 minutes. Please do not share it with anyone.</p><p>Thank you,<br>Hospital Management Team</p>");

        // Create the HTTP entity (combines the request body and headers)
        HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);

        try {
            // Execute the POST request to the Mailtrap API URL
            restTemplate.postForEntity(mailtrapApiUrl, request, String.class);
            System.out.println("✅ OTP email sent successfully to " + toEmail + " via Mailtrap API.");
            return true; // Indicate success
        } catch (Exception e) {
            // Log and handle any exceptions that occur during the API call (e.g., network issues, invalid token)
            System.err.println("❌ Failed to send OTP email to " + toEmail + " via Mailtrap API: " + e.getMessage());
            e.printStackTrace(); // Print the full stack trace for debugging purposes
            return false; // Indicate failure
        }
    }
}