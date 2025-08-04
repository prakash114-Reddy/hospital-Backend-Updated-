package com.example.hospital.repository;

import com.example.hospital.entity.Prescription;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PrescriptionRepository extends JpaRepository<Prescription, Long> {

    // Patient.patientId is int in your entity, hence int here
    List<Prescription> findByAppointment_Patient_PatientId(int patientId);
}
