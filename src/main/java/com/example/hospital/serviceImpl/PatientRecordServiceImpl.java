package com.example.hospital.serviceImpl;

import com.example.hospital.entity.PatientRecord;
import com.example.hospital.exception.RecordNotFoundException;
import com.example.hospital.repository.PatientRecordRepository;
import com.example.hospital.service.PatientRecordService;
import com.example.hospital.utility.ResponseStructure;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class PatientRecordServiceImpl implements PatientRecordService {

    @Autowired
    private PatientRecordRepository recordRepository;

    @Override
    public ResponseEntity<ResponseStructure<PatientRecord>> savePatientRecord(PatientRecord record) {
        PatientRecord savedRecord = recordRepository.save(record);
        ResponseStructure<PatientRecord> structure = new ResponseStructure<>();
        structure.setStatuscode(HttpStatus.CREATED.value());
        structure.setMessage("Patient record saved successfully");
        structure.setData(savedRecord);
        return new ResponseEntity<>(structure, HttpStatus.CREATED);
    }

    @Override
    public ResponseEntity<ResponseStructure<List<PatientRecord>>> getRecordsByPatientId(int patientId) {
        List<PatientRecord> records = recordRepository.findByPatientPatientId(patientId);
        ResponseStructure<List<PatientRecord>> structure = new ResponseStructure<>();
        structure.setStatuscode(HttpStatus.OK.value());
        structure.setMessage(records.isEmpty() ? "No records found for the patient" : "Patient records fetched successfully");
        structure.setData(records);
        return new ResponseEntity<>(structure, HttpStatus.OK);
    }

    @Override
    public ResponseEntity<ResponseStructure<PatientRecord>> getRecordById(int recordId) {
        PatientRecord record = recordRepository.findById(recordId)
                .orElseThrow(() -> new RecordNotFoundException("Patient record not found with ID: " + recordId));
        ResponseStructure<PatientRecord> structure = new ResponseStructure<>();
        structure.setStatuscode(HttpStatus.OK.value());
        structure.setMessage("Patient record found by ID");
        structure.setData(record);
        return new ResponseEntity<>(structure, HttpStatus.OK);
    }

    @Override
    public ResponseEntity<ResponseStructure<PatientRecord>> updatePatientRecord(int recordId, PatientRecord record) {
        PatientRecord existingRecord = recordRepository.findById(recordId)
                .orElseThrow(() -> new RecordNotFoundException("Cannot update. Patient record not found with ID: " + recordId));

        existingRecord.setRecordType(record.getRecordType());
        existingRecord.setDescription(record.getDescription());

        existingRecord.setAppointmentDate(record.getAppointmentDate());
        existingRecord.setAppointmentTime(record.getAppointmentTime());
        existingRecord.setReason(record.getReason());
        existingRecord.setDiagnosis(record.getDiagnosis());
        existingRecord.setPrescription(record.getPrescription());
        existingRecord.setDoctor(record.getDoctor());
        existingRecord.setPatient(record.getPatient());

        PatientRecord updatedRecord = recordRepository.save(existingRecord);

        ResponseStructure<PatientRecord> structure = new ResponseStructure<>();
        structure.setStatuscode(HttpStatus.OK.value());
        structure.setMessage("Patient record updated successfully");
        structure.setData(updatedRecord);
        return new ResponseEntity<>(structure, HttpStatus.OK);
    }


    @Override
    public ResponseEntity<ResponseStructure<PatientRecord>> deletePatientRecord(int recordId) {
        PatientRecord record = recordRepository.findById(recordId)
                .orElseThrow(() -> new RecordNotFoundException("Cannot delete. Patient record not found with ID: " + recordId));
        recordRepository.delete(record);
        ResponseStructure<PatientRecord> structure = new ResponseStructure<>();
        structure.setStatuscode(HttpStatus.OK.value());
        structure.setMessage("Patient record deleted successfully");
        structure.setData(record);
        return new ResponseEntity<>(structure, HttpStatus.OK);
    }
}
