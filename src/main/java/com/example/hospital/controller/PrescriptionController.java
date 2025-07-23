package com.example.hospital.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.example.hospital.entity.Prescription;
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
    public ResponseEntity<ResponseStructure<Prescription>> savePrescription(
            @PathVariable Long appointmentId,
            @RequestBody Prescription prescription) {
        return prescriptionService.savePrescription(appointmentId, prescription);
    }

    // ✅ Get All Prescriptions (Admin or Doctor)
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    @GetMapping
    public ResponseEntity<ResponseStructure<List<Prescription>>> getAllPrescriptions() {
        return prescriptionService.getAllPrescriptions();
    }

    // ✅ Get Prescription by ID (Doctor, Patient, Admin)
    @PreAuthorize("hasAnyRole('DOCTOR', 'PATIENT', 'ADMIN')")
    @GetMapping("/{id}")
    public ResponseEntity<ResponseStructure<Prescription>> getPrescriptionById(@PathVariable Long id) {
        return prescriptionService.getPrescriptionById(id);
    }

    // ✅ Delete Prescription (Doctor or Admin)
    @PreAuthorize("hasAnyRole('DOCTOR', 'ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<ResponseStructure<Prescription>> deletePrescription(@PathVariable Long id) {
        return prescriptionService.deletePrescription(id);
    }
 // ✅ Get prescriptions for a specific patient (Patient can see their own prescriptions)
    @PreAuthorize("hasAnyRole('PATIENT', 'DOCTOR', 'ADMIN')")
    @GetMapping("/patient/{patientId}")
    public ResponseEntity<ResponseStructure<List<Prescription>>> getPrescriptionsByPatientId(@PathVariable Long patientId) {
        return prescriptionService.getPrescriptionsByPatientId(patientId);
    }

}

