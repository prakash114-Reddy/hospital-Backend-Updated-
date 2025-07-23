package com.example.hospital.service;

import com.example.hospital.entity.Bill;
import com.example.hospital.utility.ResponseStructure;
import org.springframework.http.ResponseEntity;

import java.util.List;

public interface BillService {

    ResponseEntity<ResponseStructure<Bill>> saveBill(Long appointmentId, Bill bill);

    ResponseEntity<ResponseStructure<Bill>> getBillById(Long billId);

    ResponseEntity<ResponseStructure<List<Bill>>> getAllBills();

    ResponseEntity<ResponseStructure<Bill>> deleteBill(Long billId);
}