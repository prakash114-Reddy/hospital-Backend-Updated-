package com.example.hospital.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.hospital.entity.Patient;

@Repository
public interface PatientRepository extends JpaRepository<Patient, Integer>{

	 Optional<Patient> findByUsername(String username);

}