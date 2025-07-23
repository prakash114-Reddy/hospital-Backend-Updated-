package com.example.hospital.serviceImpl;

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

    @Override
    public ResponseEntity<ResponseStructure<Bill>> saveBill(Long appointmentId, Bill bill) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new NoDataFoundInDatabaseException("Appointment not found with ID: " + appointmentId));

        bill.setAppointment(appointment);
        bill.setBillingDate(LocalDate.now());
        bill.setTotalAmount(bill.calculateTotal());

        Bill savedBill = billRepository.save(bill);

        ResponseStructure<Bill> structure = new ResponseStructure<>();
        structure.setStatuscode(HttpStatus.CREATED.value());
        structure.setMessage("Bill saved successfully");
        structure.setData(savedBill);

        return new ResponseEntity<>(structure, HttpStatus.CREATED);
    }

    @Override
    public ResponseEntity<ResponseStructure<Bill>> getBillById(Long billId) {
        Bill bill = billRepository.findById(billId)
                .orElseThrow(() -> new BillNotFoundException("Bill not found with ID: " + billId));

        ResponseStructure<Bill> structure = new ResponseStructure<>();
        structure.setStatuscode(HttpStatus.OK.value());
        structure.setMessage("Bill found");
        structure.setData(bill);

        return new ResponseEntity<>(structure, HttpStatus.OK);
    }

    @Override
    public ResponseEntity<ResponseStructure<List<Bill>>> getAllBills() {
        List<Bill> bills = billRepository.findAll();

        ResponseStructure<List<Bill>> structure = new ResponseStructure<>();
        structure.setStatuscode(HttpStatus.OK.value());
        structure.setMessage("List of all bills");
        structure.setData(bills);

        return new ResponseEntity<>(structure, HttpStatus.OK);
    }

    @Override
    public ResponseEntity<ResponseStructure<Bill>> deleteBill(Long billId) {
        Bill bill = billRepository.findById(billId)
                .orElseThrow(() -> new BillNotFoundException("Bill not found with ID: " + billId));

        billRepository.deleteById(billId);

        ResponseStructure<Bill> structure = new ResponseStructure<>();
        structure.setStatuscode(HttpStatus.OK.value());
        structure.setMessage("Bill deleted successfully");
        structure.setData(bill);

        return new ResponseEntity<>(structure, HttpStatus.OK);
    }
}