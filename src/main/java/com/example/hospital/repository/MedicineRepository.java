package com.example.hospital.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.hospital.entity.Medicine;
@Repository
public interface MedicineRepository extends JpaRepository<Medicine, Integer> {

	boolean existsByNameAndType(String name, String type);

}
