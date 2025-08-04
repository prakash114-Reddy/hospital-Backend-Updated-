package com.example.hospital.controller;

import com.example.hospital.dto.MedicalRecordResponseDto;
import com.example.hospital.entity.Patient;
import com.example.hospital.entity.PatientRecord;
import com.example.hospital.jwt.config.JwtService;
import com.example.hospital.repository.PatientRepository;
import com.example.hospital.service.PatientRecordService;
import com.example.hospital.utility.ResponseStructure;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/patient-records")
@CrossOrigin(origins = "http://localhost:4200")
public class PatientRecordController {

    @Autowired
    private PatientRecordService patientRecordService;

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private JwtService jwtService;

    // ✅ Save Patient Record (Doctor/Admin only)
    @GetMapping("/my-records")
    @PreAuthorize("hasRole('PATIENT')")
    public ResponseEntity<ResponseStructure<List<MedicalRecordResponseDto>>> getMyRecords(HttpServletRequest request) {
        // Extract token and username
        String token = jwtService.extractTokenFromRequest(request);
        String username = jwtService.extractUsername(token);

        // Find the patient by username
        Patient patient = patientRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Patient not found for username: " + username));

        // Get all records for this patient
        List<PatientRecord> records = patientRecordService
                .getRecordsByPatientId(patient.getPatientId())
                .getBody()
                .getData();

        List<MedicalRecordResponseDto> dtoList = records.stream().map(record -> {
            MedicalRecordResponseDto dto = new MedicalRecordResponseDto();
            dto.setDoctorName(record.getDoctor() != null ? record.getDoctor().getDoctorName() : "Unknown");
            dto.setAppointmentDate(record.getAppointmentDate() != null ? record.getAppointmentDate().toString() : "N/A");
            dto.setAppointmentTime(record.getAppointmentTime() != null ? record.getAppointmentTime() : "N/A");
            dto.setReason(record.getReason() != null ? record.getReason() : "N/A");
            dto.setDiagnosis(record.getDiagnosis() != null ? record.getDiagnosis() : "N/A");
            dto.setPrescription(record.getPrescription() != null ? record.getPrescription() : "N/A");
            return dto;
        }).collect(Collectors.toList());



        // Create ResponseStructure
        ResponseStructure<List<MedicalRecordResponseDto>> response = new ResponseStructure<>();
        response.setStatuscode(200);
        response.setMessage(dtoList.isEmpty() ? "No medical records found" : "Fetched medical records successfully");
        response.setData(dtoList);

        return ResponseEntity.ok(response);
    }
}