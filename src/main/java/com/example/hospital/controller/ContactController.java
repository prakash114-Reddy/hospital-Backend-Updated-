// src/main/java/com/example/hospital/controller/ContactController.java
package com.example.hospital.controller;

import com.example.hospital.dto.ContactRequest;
import com.example.hospital.entity.ContactMessage;
import com.example.hospital.repository.ContactMessageRepository;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/contact")
@CrossOrigin(origins = "http://localhost:4200")
public class ContactController {

    @Autowired
    private ContactMessageRepository contactMessageRepository;

    // REMOVED THE INCOMPLETE @Autowired line:
    // @Autowired // <--- THIS WAS THE PROBLEM LINE

    @PostMapping
    public ResponseEntity<Map<String, String>> submitContact(@RequestBody ContactRequest contactRequest) {
        ContactMessage contact = new ContactMessage();
        contact.setName(contactRequest.getName());
        contact.setEmail(contactRequest.getEmail());
        contact.setMessage(contactRequest.getMessage());
        contact.setSubmittedAt(LocalDateTime.now()); // Set the timestamp

        contactMessageRepository.save(contact); // Save to database

        Map<String, String> response = new HashMap<>();
        response.put("message", "✅ Message saved successfully.");
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<ContactMessage>> getAllMessages() {
        return ResponseEntity.ok(contactMessageRepository.findAll());
    }
}