package com.example.hospital.repository;

import com.example.hospital.entity.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository // ⬅️ Add @Repository annotation
public interface PatientRepository extends JpaRepository<Patient, Integer> {

	Object findByUsername(String username);
    // ❌ REMOVED: This method caused a startup error because 'username' is no longer a property of Patient.
    // Optional<Patient> findByUsername(String username);
}
