package com.example.hospital.serviceImpl;

import com.example.hospital.dto.BillDto;
import com.example.hospital.entity.Appointment;
import com.example.hospital.entity.Bill;
import com.example.hospital.exception.BillNotFoundException;
import com.example.hospital.exception.NoDataFoundInDatabaseException;
import com.example.hospital.repository.AppointmentRepository;
import com.example.hospital.repository.BillRepository;
import com.example.hospital.service.BillService;
import com.example.hospital.utility.ResponseStructure;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class BillServiceImpl implements BillService {

    @Autowired
    private BillRepository billRepository;

    @Autowired
    private AppointmentRepository appointmentRepository;

    // Convert Bill to BillDto
    private BillDto toDto(Bill bill) {
        BillDto dto = new BillDto();
        dto.setBillId(bill.getBillId());
        dto.setTestCharge(bill.getTestCharge());
        dto.setMedicineCharge(bill.getMedicineCharge());
        dto.setTotalAmount(bill.getTotalAmount());
        dto.setBillingDate(bill.getBillingDate());
        dto.setPaymentStatus(bill.getPaymentStatus()); // ✅ Added mapping
        dto.setAppointmentId(bill.getAppointment() != null ? bill.getAppointment().getAppointmentId() : null);
        return dto;
    }
    public ResponseEntity<ResponseStructure<BillDto>> saveBill(Long appointmentId, Bill bill) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new NoDataFoundInDatabaseException("Appointment not found with ID: " + appointmentId));

        bill.setAppointment(appointment);
        bill.setBillingDate(LocalDate.now());
        bill.setTotalAmount(bill.calculateTotal());
        if (bill.getPaymentStatus() == null) {
            bill.setPaymentStatus("PENDING");
        }

        Bill savedBill = billRepository.save(bill);

        ResponseStructure<BillDto> structure = new ResponseStructure<>();
        structure.setStatuscode(HttpStatus.CREATED.value());
        structure.setMessage("Bill saved successfully");
        structure.setData(toDto(savedBill));

        return new ResponseEntity<>(structure, HttpStatus.CREATED);
    }

    @Override
    public ResponseEntity<ResponseStructure<BillDto>> getBillById(Long billId) {
        Bill bill = billRepository.findById(billId)
                .orElseThrow(() -> new BillNotFoundException("Bill not found with ID: " + billId));

        ResponseStructure<BillDto> structure = new ResponseStructure<>();
        structure.setStatuscode(HttpStatus.OK.value());
        structure.setMessage("Bill found");
        structure.setData(toDto(bill));

        return new ResponseEntity<>(structure, HttpStatus.OK);
    }

    @Override
    public ResponseEntity<ResponseStructure<BillDto>> deleteBill(Long billId) {
        Bill bill = billRepository.findById(billId)
                .orElseThrow(() -> new BillNotFoundException("Bill not found with ID: " + billId));

        billRepository.deleteById(billId);

        ResponseStructure<BillDto> structure = new ResponseStructure<>();
        structure.setStatuscode(HttpStatus.OK.value());
        structure.setMessage("Bill deleted successfully");
        structure.setData(toDto(bill));

        return new ResponseEntity<>(structure, HttpStatus.OK);
    }

    @Override
    public ResponseEntity<ResponseStructure<List<BillDto>>> getBillsByPatientId(int patientId) {
        List<Bill> bills = billRepository.findByAppointment_Patient_PatientId(patientId);

        ResponseStructure<List<BillDto>> structure = new ResponseStructure<>();
        structure.setStatuscode(HttpStatus.OK.value());
        structure.setMessage(bills.isEmpty() ? "No bills found" : "Bills fetched successfully");
        structure.setData(bills.stream().map(this::toDto).toList());

        return new ResponseEntity<>(structure, HttpStatus.OK);
    }

    @Override
    public ResponseEntity<ResponseStructure<List<BillDto>>> getAllBills() {
        List<Bill> bills = billRepository.findAll();

        ResponseStructure<List<BillDto>> structure = new ResponseStructure<>();
        structure.setStatuscode(HttpStatus.OK.value());
        structure.setMessage(bills.isEmpty() ? "No bills found" : "All bills fetched successfully");
        structure.setData(bills.stream().map(this::toDto).toList());

        return new ResponseEntity<>(structure, HttpStatus.OK);
    }
    @Override
    public ResponseEntity<ResponseStructure<BillDto>> markBillAsPaid(Long billId) {
        Bill bill = billRepository.findById(billId)
                .orElseThrow(() -> new BillNotFoundException("Bill not found with ID: " + billId));
        
        bill.setPaymentStatus("PAID");
        Bill updatedBill = billRepository.save(bill);

        ResponseStructure<BillDto> structure = new ResponseStructure<>();
        structure.setStatuscode(HttpStatus.OK.value());
        structure.setMessage("Bill payment marked as PAID");
        structure.setData(toDto(updatedBill));

        return new ResponseEntity<>(structure, HttpStatus.OK);
    }
    @Override
    public ResponseEntity<ResponseStructure<BillDto>> saveBill(Long appointmentId, BillDto billDto) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new NoDataFoundInDatabaseException("Appointment not found with ID: " + appointmentId));

        // Convert DTO to Entity
        Bill bill = new Bill();
        bill.setAppointment(appointment);
        bill.setTestCharge(billDto.getTestCharge());
        bill.setMedicineCharge(billDto.getMedicineCharge());
        bill.setBillingDate(LocalDate.now());
        bill.setTotalAmount(
                (billDto.getTestCharge() == null ? 0.0 : billDto.getTestCharge()) +
                (billDto.getMedicineCharge() == null ? 0.0 : billDto.getMedicineCharge())
        );
        bill.setPaymentStatus(billDto.getPaymentStatus() != null ? billDto.getPaymentStatus() : "PENDING");

        Bill saved = billRepository.save(bill);

        ResponseStructure<BillDto> structure = new ResponseStructure<>();
        structure.setStatuscode(HttpStatus.CREATED.value());
        structure.setMessage("Bill generated successfully");
        structure.setData(toDto(saved));

        return new ResponseEntity<>(structure, HttpStatus.CREATED);
    }


}
