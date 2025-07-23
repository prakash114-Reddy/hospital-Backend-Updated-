package com.example.hospital.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.example.hospital.entity.Appointment;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    List<Appointment> findByDoctorDoctorName(String doctorName);
    List<Appointment> findByDoctorDoctorId(int doctorId);

    // ✅ Fetch completed appointments with diagnosis & prescription
    List<Appointment> findByPatientPatientIdAndDiagnosisIsNotNullAndPrescriptionIsNotNull(int patientId);
}
