package com.example.hospital.service;

import java.util.List;

import org.springframework.http.ResponseEntity;

import com.example.hospital.dto.DoctorFeedbackRequest;
import com.example.hospital.entity.Doctor;
import com.example.hospital.utility.ResponseStructure;

public interface DoctorFeedbackService {
    ResponseEntity<ResponseStructure<String>> submitFeedback(DoctorFeedbackRequest request);
    ResponseEntity<ResponseStructure<List<Doctor>>> getAllDoctors();
}
