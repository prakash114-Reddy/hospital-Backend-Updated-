package com.example.hospital.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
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
import com.example.hospital.service.PatientService;
import com.example.hospital.utility.ResponseStructure;


@CrossOrigin(origins = "http://localhost:4200")
 
@RestController
@RequestMapping("/api/patients")
public class PatientController {

	@Autowired
	private PatientService patientService;
	
	@PostMapping
	public ResponseEntity<ResponseStructure<Patient>>  savePatient(@RequestBody   Patient patient){
		return patientService.savePatient(patient);
	}
	
	@GetMapping
	public ResponseEntity<ResponseStructure<List<PatientResponseDto>>> getAllPatients() {
	    return patientService.getAllPatients();
	}


	@GetMapping("/{patientId}")
	public ResponseEntity<ResponseStructure<Patient>>  getPatientById(@PathVariable int patientId){
		return patientService.getPatientById(patientId);
	}
	
	@DeleteMapping("/{patientId}")
	public ResponseEntity<ResponseStructure<Patient>>  deletePatientById(@PathVariable int patientId){
		return patientService.deletePatientById(patientId);
	}
	
	@PutMapping("/{patientId}")
	public ResponseEntity<ResponseStructure<Patient>> updatePatient(@PathVariable int patientId,@RequestBody Patient patient){
		return patientService.updatePatient(patientId, patient);
	}
	@GetMapping("/medical-history/{patientId}")
	public ResponseEntity<List<MedicalRecordResponseDto>> getMedicalHistory(@PathVariable int patientId) {
	    List<MedicalRecordResponseDto> history = patientService.getMedicalHistoryByPatientId(patientId);
	    return ResponseEntity.ok(history);
	}
	@GetMapping("/by-username/{username}")
	public ResponseEntity<ResponseStructure<Patient>> getPatientByUsername(@PathVariable String username) {
	    return patientService.getPatientByUsername(username);
	}



}