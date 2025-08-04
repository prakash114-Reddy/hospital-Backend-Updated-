package com.example.hospital.service;

import java.util.List;

import org.springframework.http.ResponseEntity;

import com.example.hospital.dto.PrescriptionDto;
import com.example.hospital.utility.ResponseStructure;

public interface PrescriptionService {

    ResponseEntity<ResponseStructure<PrescriptionDto>> savePrescription(Long appointmentId, PrescriptionDto dto);

    ResponseEntity<ResponseStructure<List<PrescriptionDto>>> getAllPrescriptions();

    ResponseEntity<ResponseStructure<PrescriptionDto>> getPrescriptionById(Long id);

    ResponseEntity<ResponseStructure<PrescriptionDto>> deletePrescription(Long id);

    ResponseEntity<ResponseStructure<List<PrescriptionDto>>> getPrescriptionsByPatientId(Long patientId);
}
