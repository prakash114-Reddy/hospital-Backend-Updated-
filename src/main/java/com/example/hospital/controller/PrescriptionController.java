package com.example.hospital.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.example.hospital.dto.PrescriptionDto;
import com.example.hospital.service.PrescriptionService;
import com.example.hospital.utility.ResponseStructure;

@RestController
@RequestMapping("/api/prescriptions")
public class PrescriptionController {

    @Autowired
    private PrescriptionService prescriptionService;

    // ✅ Save Prescription (Doctor only)
    @PreAuthorize("hasRole('DOCTOR')")
    @PostMapping("/appointment/{appointmentId}")
    public ResponseEntity<ResponseStructure<PrescriptionDto>> savePrescription(
            @PathVariable Long appointmentId,
            @RequestBody PrescriptionDto dto) {
        return prescriptionService.savePrescription(appointmentId, dto);
    }

    // ✅ Get All Prescriptions (Admin or Doctor)
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    @GetMapping
    public ResponseEntity<ResponseStructure<List<PrescriptionDto>>> getAllPrescriptions() {
        return prescriptionService.getAllPrescriptions();
    }

    // ✅ Get Prescription by ID (Doctor, Patient, Admin)
    @PreAuthorize("hasAnyRole('DOCTOR', 'PATIENT', 'ADMIN')")
    @GetMapping("/{id}")
    public ResponseEntity<ResponseStructure<PrescriptionDto>> getPrescriptionById(@PathVariable Long id) {
        return prescriptionService.getPrescriptionById(id);
    }

    // ✅ Delete Prescription (Doctor or Admin)
    @PreAuthorize("hasAnyRole('DOCTOR', 'ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<ResponseStructure<PrescriptionDto>> deletePrescription(@PathVariable Long id) {
        return prescriptionService.deletePrescription(id);
    }

    // ✅ Get prescriptions for a specific patient (Patient can see their own prescriptions)
    @PreAuthorize("hasAnyRole('PATIENT', 'DOCTOR', 'ADMIN')")
    @GetMapping("/patient/{patientId}")
    public ResponseEntity<ResponseStructure<List<PrescriptionDto>>> getPrescriptionsByPatientId(@PathVariable Long patientId) {
        return prescriptionService.getPrescriptionsByPatientId(patientId);
    }
}
