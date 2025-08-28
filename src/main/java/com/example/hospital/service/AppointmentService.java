package com.example.hospital.service;

import java.time.LocalDate;
import java.util.List;
import org.springframework.http.ResponseEntity;
import com.example.hospital.dto.AppointmentResponseDto;
import com.example.hospital.dto.BookAppointmentRequest;
import com.example.hospital.entity.Appointment;
import com.example.hospital.utility.ResponseStructure;

public interface AppointmentService {

    ResponseEntity<ResponseStructure<Appointment>> saveAppointment(Appointment appointment);

    ResponseEntity<ResponseStructure<AppointmentResponseDto>> bookAppointment(BookAppointmentRequest request);

    ResponseEntity<ResponseStructure<List<AppointmentResponseDto>>> getAppointmentsForLoggedInDoctor();

    ResponseEntity<ResponseStructure<List<AppointmentResponseDto>>> getAllAppointments();

    ResponseEntity<ResponseStructure<Appointment>> getAppointmentById(Long id);

    ResponseEntity<ResponseStructure<Appointment>> deleteAppointment(Long id);

    ResponseEntity<ResponseStructure<Appointment>> updateAppointment(Long id, Appointment appointment);

    ResponseEntity<ResponseStructure<Appointment>> cancelAppointment(Long id);

    ResponseEntity<ResponseStructure<List<Appointment>>> getAppointmentsByDoctor(String doctorName);

    ResponseEntity<ResponseStructure<Appointment>> checkInAppointment(Long appointmentId);

    ResponseEntity<ResponseStructure<List<AppointmentResponseDto>>> getConsultationHistoryByPatientId(int patientId);
    
    // ⭐ NEW METHOD: Fetches available slots by checking existing appointments
    ResponseEntity<ResponseStructure<List<String>>> getAvailableTimeSlots(int doctorId, LocalDate date);
}
