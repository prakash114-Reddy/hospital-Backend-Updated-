package com.example.hospital.service;

import java.util.List;
import org.springframework.http.ResponseEntity;
import com.example.hospital.entity.Doctor;
import com.example.hospital.utility.ResponseStructure;

public interface DoctorService {

	public ResponseEntity<ResponseStructure<Doctor>> saveDoctor(Doctor doctor);

	public ResponseEntity<ResponseStructure<List<Doctor>>> getAllDoctors();

	public ResponseEntity<ResponseStructure<Doctor>> getDoctorById(int doctorId);

	public ResponseEntity<ResponseStructure<Doctor>> deleteDoctorById(int doctorId);

	public ResponseEntity<ResponseStructure<Doctor>> updateDoctor(int doctorId, Doctor doctor);
	
	public ResponseEntity<ResponseStructure<Doctor>> getDoctorByUsername(String username);  // ✅ Correct addition
}
