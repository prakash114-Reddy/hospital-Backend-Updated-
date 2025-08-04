package com.example.hospital.controller;

import com.example.hospital.dto.BillDto;
import com.example.hospital.entity.User;
import com.example.hospital.enums.Role;
import com.example.hospital.jwt.config.CustomUserDetails;
import com.example.hospital.service.BillService;
import com.example.hospital.utility.ResponseStructure;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bills")
@CrossOrigin(origins = "http://localhost:4200")
public class BillController {

    @Autowired
    private BillService billService;

    // 🔹 Generate bill for an appointment
    @PostMapping("/{appointmentId}")
    @PreAuthorize("hasRole('RECEPTIONIST') or hasRole('ADMIN')")
    public ResponseEntity<ResponseStructure<BillDto>> generateBill(
            @PathVariable Long appointmentId,
            @RequestBody BillDto billDto) {

        return billService.saveBill(appointmentId, billDto);
    }

    // 🔹 Get all bills
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ResponseStructure<List<BillDto>>> getAllBills() {
        return billService.getAllBills();
    }

    // 🔹 Get bill by ID
    @GetMapping("/{billId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ResponseStructure<BillDto>> getBillById(@PathVariable Long billId) {
        return billService.getBillById(billId);
    }

    // 🔹 Delete bill
    @DeleteMapping("/{billId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ResponseStructure<BillDto>> deleteBill(@PathVariable Long billId) {
        return billService.deleteBill(billId);
    }

    // ✅ Mark a bill as PAID
    @PutMapping("/{billId}/pay")
    @PreAuthorize("hasRole('PATIENT')")
    public ResponseEntity<ResponseStructure<BillDto>> markBillAsPaid(@PathVariable Long billId) {
        return billService.markBillAsPaid(billId);
    }

    // 🔹 Get bills for logged-in patient
    @GetMapping("/patient")
    @PreAuthorize("hasRole('PATIENT')")
    public ResponseEntity<ResponseStructure<List<BillDto>>> getBillsForLoggedInPatient(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(null);
        }

        Object principal = authentication.getPrincipal();
        if (!(principal instanceof CustomUserDetails customUserDetails)) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }

        User user = customUserDetails.getUser();
        if (user.getRole() != Role.PATIENT || user.getPatient() == null) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(null);
        }

        int patientId = user.getPatient().getPatientId();
        return billService.getBillsByPatientId(patientId);
    }
}
