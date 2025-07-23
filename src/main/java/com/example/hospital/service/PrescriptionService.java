package com.example.hospital.service;

import java.util.List;

import org.springframework.http.ResponseEntity;

import com.example.hospital.entity.Prescription;
import com.example.hospital.utility.ResponseStructure;

public interface PrescriptionService {
	ResponseEntity<ResponseStructure<Prescription>> savePrescription(Long appointmentId, Prescription prescription);

	ResponseEntity<ResponseStructure<List<Prescription>>> getAllPrescriptions();

	ResponseEntity<ResponseStructure<Prescription>> getPrescriptionById(Long id);

	ResponseEntity<ResponseStructure<Prescription>> deletePrescription(Long id);
	ResponseEntity<ResponseStructure<List<Prescription>>> getPrescriptionsByPatientId(Long patientId);

}