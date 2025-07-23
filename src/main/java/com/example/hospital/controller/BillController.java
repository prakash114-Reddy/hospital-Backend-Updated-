package com.example.hospital.controller;

import com.example.hospital.entity.Bill;
import com.example.hospital.service.BillService;
import com.example.hospital.utility.ResponseStructure;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bills") // ✅ Updated path
public class BillController {

    @Autowired
    private BillService billService;

    // ✅ Only ADMIN can create a bill
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/appointment/{appointmentId}")
    public ResponseEntity<ResponseStructure<Bill>> saveBill(
            @PathVariable Long appointmentId,
            @RequestBody Bill bill) {
        return billService.saveBill(appointmentId, bill);
    }

    // ✅ Anyone with role can view a bill by ID
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'PATIENT', 'RECEPTIONIST')")
    @GetMapping("/{billId}")
    public ResponseEntity<ResponseStructure<Bill>> getBillById(@PathVariable Long billId) {
        return billService.getBillById(billId);
    }

    // ✅ Only ADMIN can view all bills
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public ResponseEntity<ResponseStructure<List<Bill>>> getAllBills() {
        return billService.getAllBills();
    }

    // ✅ Only ADMIN can delete a bill
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{billId}")
    public ResponseEntity<ResponseStructure<Bill>> deleteBill(@PathVariable Long billId) {
        return billService.deleteBill(billId);
    }
}