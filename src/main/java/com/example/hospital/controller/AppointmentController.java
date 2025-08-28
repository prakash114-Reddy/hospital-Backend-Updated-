package com.example.hospital.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.example.hospital.dto.AppointmentResponseDto;
import com.example.hospital.dto.BookAppointmentRequest;
import com.example.hospital.entity.Appointment;
import com.example.hospital.service.AppointmentService;
import com.example.hospital.utility.ResponseStructure;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {

    @Autowired
    private AppointmentService appointmentService;

    @PostMapping("/book")
    public ResponseEntity<ResponseStructure<AppointmentResponseDto>> bookAppointment(
            @RequestBody BookAppointmentRequest request) {
        return appointmentService.bookAppointment(request);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ResponseStructure<Appointment>> getAppointmentById(@PathVariable Long id) {
        return appointmentService.getAppointmentById(id);
    }

    @GetMapping
    public ResponseEntity<ResponseStructure<List<AppointmentResponseDto>>> getAllAppointments() {
        return appointmentService.getAllAppointments();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ResponseStructure<Appointment>> deleteAppointment(@PathVariable Long id) {
        return appointmentService.deleteAppointment(id);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ResponseStructure<Appointment>> updateAppointment(@PathVariable Long id, @RequestBody Appointment appointment) {
        return appointmentService.updateAppointment(id, appointment);
    }
    
    @PutMapping("/cancel/{id}")
    @PreAuthorize("hasRole('RECEPTIONIST')")
    public ResponseEntity<ResponseStructure<Appointment>> cancelAppointment(@PathVariable Long id) {
        return appointmentService.cancelAppointment(id);
    }

    @PutMapping("/checkin/{id}")
    @PreAuthorize("hasRole('RECEPTIONIST')")
    public ResponseEntity<ResponseStructure<Appointment>> checkInAppointment(@PathVariable Long id) {
        return appointmentService.checkInAppointment(id);
    }

    @GetMapping("/doctor/me/appointments")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<ResponseStructure<List<AppointmentResponseDto>>> getDoctorAppointments() {
        return appointmentService.getAppointmentsForLoggedInDoctor();
    }
    
    @GetMapping("/consultation-history/{patientId}")
    public ResponseEntity<ResponseStructure<List<AppointmentResponseDto>>> getConsultationHistory(
            @PathVariable int patientId) {
        return appointmentService.getConsultationHistoryByPatientId(patientId);
    }
    
    // ⭐ NEW ENDPOINT: Handles the availability request from the frontend
    @GetMapping("/availability/{doctorId}")
    public ResponseEntity<ResponseStructure<List<String>>> getAvailableTimeSlots(
            @PathVariable int doctorId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return appointmentService.getAvailableTimeSlots(doctorId, date);
    }
}
