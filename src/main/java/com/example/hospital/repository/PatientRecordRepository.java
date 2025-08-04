package com.example.hospital.repository;

import com.example.hospital.entity.PatientRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface PatientRecordRepository extends JpaRepository<PatientRecord, Integer> {
    List<PatientRecord> findByPatientPatientId(int patientId);
}
