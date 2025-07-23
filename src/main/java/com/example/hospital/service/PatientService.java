package com.example.hospital.service;

import java.util.List;

import org.springframework.http.ResponseEntity;

import com.example.hospital.dto.MedicalRecordResponseDto;
import com.example.hospital.dto.PatientResponseDto;
import com.example.hospital.entity.Patient;
import com.example.hospital.utility.ResponseStructure;

public interface PatientService {

	public ResponseEntity<ResponseStructure<Patient>> savePatient(Patient patient);

	public ResponseEntity<ResponseStructure<List<PatientResponseDto>>> getAllPatients();


	public ResponseEntity<ResponseStructure<Patient>> getPatientById(int patientId);

	public ResponseEntity<ResponseStructure<Patient>> deletePatientById(int patientId);

	public ResponseEntity<ResponseStructure<Patient>> updatePatient(int patientId, Patient patient);

	public List<MedicalRecordResponseDto> getMedicalHistoryByPatientId(int patientId);
	ResponseEntity<ResponseStructure<Patient>> getPatientByUsername(String username);

}