package com.example.hospital.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.hospital.entity.Appointment;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    List<Appointment> findByDoctorDoctorName(String doctorName);

    List<Appointment> findByDoctorDoctorId(int doctorId);

    // Fetch completed appointments with diagnosis & prescription
    List<Appointment> findByPatientPatientIdAndDiagnosisIsNotNullAndPrescriptionIsNotNull(int patientId);

    // Fetch all appointments for a patient
    List<Appointment> findByPatientPatientId(int patientId);
    @Query("SELECT a FROM Appointment a WHERE a.patient.id = :patientId")
    List<Appointment> findByPatientId(@Param("patientId") int patientId);

}
