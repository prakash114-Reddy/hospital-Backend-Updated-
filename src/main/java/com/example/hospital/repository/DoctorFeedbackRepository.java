package com.example.hospital.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.hospital.entity.DoctorFeedback;


public interface DoctorFeedbackRepository extends JpaRepository<DoctorFeedback, Integer> {
    // No extra code needed for basic CRUD
}
