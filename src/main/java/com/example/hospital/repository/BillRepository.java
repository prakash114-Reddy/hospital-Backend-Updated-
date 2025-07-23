package com.example.hospital.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.hospital.entity.Bill;
@Repository
public interface BillRepository extends JpaRepository<Bill, Long>{

}