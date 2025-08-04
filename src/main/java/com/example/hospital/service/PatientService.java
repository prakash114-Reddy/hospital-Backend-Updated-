package com.example.hospital.service;

import java.util.List;

import org.springframework.http.ResponseEntity;

import com.example.hospital.dto.MedicalRecordResponseDto;
import com.example.hospital.dto.PatientResponseDto;
import com.example.hospital.entity.Patient;
import com.example.hospital.utility.ResponseStructure;

public interface PatientService {

    ResponseEntity<ResponseStructure<Patient>> savePatient(Patient patient);

    ResponseEntity<ResponseStructure<List<PatientResponseDto>>> getAllPatients();

    ResponseEntity<ResponseStructure<Patient>> getPatientById(int patientId);

    ResponseEntity<ResponseStructure<Patient>> deletePatientById(int patientId);

    ResponseEntity<ResponseStructure<Patient>> updatePatient(int patientId, Patient patient);

    /**
     * Returns all appointments (with or without diagnosis/prescription)
     * mapped into MedicalRecordResponseDto.
     */
    List<MedicalRecordResponseDto> getMedicalHistoryByPatientId(int patientId);

    ResponseEntity<ResponseStructure<Patient>> getPatientByUsername(String username);

    /**
     * Returns a combined record of appointments + prescriptions for the given patient.
     */
    ResponseEntity<ResponseStructure<Object>> getPatientRecords(int patientId);
}
