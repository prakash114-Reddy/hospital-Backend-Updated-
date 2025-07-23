package com.example.hospital.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.hospital.entity.Prescription;

public interface PrescriptionRepository extends JpaRepository<Prescription, Long>{

	List<Prescription> findByAppointmentAppointmentId(Long appointmentId);

}
