package com.example.hospital.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.hospital.dto.MedicalRecordResponseDto;
import com.example.hospital.dto.PatientResponseDto;
import com.example.hospital.entity.Patient;
import com.example.hospital.entity.User;
import com.example.hospital.service.PatientService;
import com.example.hospital.utility.ResponseStructure;

@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequestMapping("/api/patients")
public class PatientController {

    @Autowired
    private PatientService patientService;

    @PostMapping
    public ResponseEntity<ResponseStructure<Patient>> savePatient(@RequestBody Patient patient) {
        return patientService.savePatient(patient);
    }

    @GetMapping
    public ResponseEntity<ResponseStructure<List<PatientResponseDto>>> getAllPatients() {
        return patientService.getAllPatients();
    }
    

    @GetMapping("/{patientId}")
    public ResponseEntity<ResponseStructure<Patient>> getPatientById(@PathVariable int patientId) {
        return patientService.getPatientById(patientId);
    }

    @DeleteMapping("/{patientId}")
    public ResponseEntity<ResponseStructure<Patient>> deletePatientById(@PathVariable int patientId) {
        return patientService.deletePatientById(patientId);
    }

    @PutMapping("/{patientId}")
    public ResponseEntity<ResponseStructure<Patient>> updatePatient(@PathVariable int patientId,
                                                                    @RequestBody Patient patient) {
        return patientService.updatePatient(patientId, patient);
    }

    /** Fetch all medical records (even if diagnosis/prescription are null) */
    @GetMapping("/medical-history/{patientId}")
    public ResponseEntity<List<MedicalRecordResponseDto>> getMedicalHistory(@PathVariable int patientId) {
        List<MedicalRecordResponseDto> history = patientService.getMedicalHistoryByPatientId(patientId);
        return ResponseEntity.ok(history);
    }

    @GetMapping("/me/id")
    @PreAuthorize("hasRole('PATIENT')")
    public ResponseEntity<Map<String, Integer>> getLoggedInPatientId(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(null);
        }

        Object principal = authentication.getPrincipal();

        if (principal instanceof User) {
            User loggedInUser = (User) principal;
            if (loggedInUser.getRole() == com.example.hospital.enums.Role.PATIENT && loggedInUser.getPatient() != null) {
                int patientId = loggedInUser.getPatient().getPatientId();
                return ResponseEntity.ok(Map.of("patientId", patientId));
            } else {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(null);
            }
        }

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
    }

    @GetMapping("/{patientId}/records")
    public ResponseEntity<ResponseStructure<Object>> getPatientRecords(@PathVariable int patientId) {
        return patientService.getPatientRecords(patientId);
    }
}