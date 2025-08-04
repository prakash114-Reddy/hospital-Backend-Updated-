package com.example.hospital.controller;

import com.example.hospital.dto.DoctorFeedbackRequest;
import com.example.hospital.entity.Doctor;
import com.example.hospital.service.DoctorFeedbackService;
import com.example.hospital.utility.ResponseStructure;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/feedback")
@CrossOrigin(origins = "*")
public class DoctorFeedbackController {

    @Autowired
    private DoctorFeedbackService feedbackService;

    @PostMapping("/submit")
    public ResponseEntity<ResponseStructure<String>> submitFeedback(@RequestBody DoctorFeedbackRequest request) {
        return feedbackService.submitFeedback(request);
    }

    @GetMapping("/doctors/names")
    public ResponseEntity<ResponseStructure<List<Doctor>>> getDoctorNames() {
        return feedbackService.getAllDoctors();
    }
}
