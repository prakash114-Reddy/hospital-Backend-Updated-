package com.example.hospital.service;

import com.example.hospital.dto.BillDto;
import com.example.hospital.entity.Bill;
import com.example.hospital.utility.ResponseStructure;
import org.springframework.http.ResponseEntity;

import java.util.List;

public interface BillService {

    ResponseEntity<ResponseStructure<BillDto>> saveBill(Long appointmentId, BillDto billDto);

    ResponseEntity<ResponseStructure<BillDto>> getBillById(Long billId);

    ResponseEntity<ResponseStructure<List<BillDto>>> getAllBills();

    ResponseEntity<ResponseStructure<BillDto>> deleteBill(Long billId);

    ResponseEntity<ResponseStructure<List<BillDto>>> getBillsByPatientId(int patientId);
    ResponseEntity<ResponseStructure<BillDto>> markBillAsPaid(Long billId);

}
