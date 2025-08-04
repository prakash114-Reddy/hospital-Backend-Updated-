package com.example.hospital.service;

import java.util.List;

import org.springframework.http.ResponseEntity;
import com.example.hospital.entity.PatientRecord;
import com.example.hospital.utility.ResponseStructure;

public interface PatientRecordService {

    public ResponseEntity<ResponseStructure<PatientRecord>> savePatientRecord(PatientRecord record);

    public ResponseEntity<ResponseStructure<List<PatientRecord>>> getRecordsByPatientId(int patientId);

    public ResponseEntity<ResponseStructure<PatientRecord>> getRecordById(int recordId);

    public ResponseEntity<ResponseStructure<PatientRecord>> updatePatientRecord(int recordId, PatientRecord record);

    public ResponseEntity<ResponseStructure<PatientRecord>> deletePatientRecord(int recordId);
}
