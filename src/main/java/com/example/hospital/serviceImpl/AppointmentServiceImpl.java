package com.example.hospital.serviceImpl;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.example.hospital.dto.AppointmentResponseDto;
import com.example.hospital.dto.BookAppointmentRequest;
import com.example.hospital.entity.Appointment;
import com.example.hospital.entity.Doctor;
import com.example.hospital.entity.Patient;
import com.example.hospital.exception.DoctorNotFoundException;
import com.example.hospital.exception.NoDataFoundInDatabaseException;
import com.example.hospital.repository.AppointmentRepository;
import com.example.hospital.repository.DoctorRepository;
import com.example.hospital.repository.PatientRepository;
import com.example.hospital.service.AppointmentService;
import com.example.hospital.utility.ResponseStructure;

@Service
public class AppointmentServiceImpl implements AppointmentService {

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private PatientRepository patientRepository;

    @Override
    public ResponseEntity<ResponseStructure<Appointment>> saveAppointment(Appointment appointment) {

        if (appointment.getDoctor() == null || appointment.getPatient() == null) {
            throw new NoDataFoundInDatabaseException("Doctor or Patient is missing in the appointment request");
        }

        int doctorId = appointment.getDoctor().getDoctorId();
        int patientId = appointment.getPatient().getPatientId();

        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new NoDataFoundInDatabaseException("Doctor not found with ID: " + doctorId));
        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new NoDataFoundInDatabaseException("Patient not found with ID: " + patientId));

        appointment.setDoctor(doctor);
        appointment.setPatient(patient);
        appointment.setBookingDate(LocalDate.now());

        Appointment savedAppointment = appointmentRepository.save(appointment);

        ResponseStructure<Appointment> response = new ResponseStructure<>();
        response.setStatuscode(HttpStatus.CREATED.value());
        response.setMessage("Appointment saved successfully");
        response.setData(savedAppointment);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @Override
    public ResponseEntity<ResponseStructure<AppointmentResponseDto>> bookAppointment(BookAppointmentRequest request) {
        Doctor doctor = doctorRepository.findById(request.getDoctorId())
                .orElseThrow(() -> new NoDataFoundInDatabaseException("Doctor not found with ID: " + request.getDoctorId()));

        Patient patient = patientRepository.findById(request.getPatientId())
                .orElseThrow(() -> new NoDataFoundInDatabaseException("Patient not found with ID: " + request.getPatientId()));

        Appointment appointment = new Appointment();
        appointment.setDoctor(doctor);
        appointment.setPatient(patient);
        appointment.setAppointmentDate(LocalDate.parse(request.getAppointmentDate()));
        appointment.setAppointmentTime(LocalTime.parse(request.getAppointmentTime()));
        appointment.setReason(request.getReason());

        // ✅ Set booking date when appointment is booked
        appointment.setBookingDate(LocalDate.now());

        

        Appointment saved = appointmentRepository.save(appointment);

        AppointmentResponseDto dto = mapToAppointmentResponseDto(saved);

        ResponseStructure<AppointmentResponseDto> response = new ResponseStructure<>();
        response.setStatuscode(HttpStatus.CREATED.value());
        response.setMessage("Appointment booked successfully");
        response.setData(dto);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Override
    public ResponseEntity<ResponseStructure<List<AppointmentResponseDto>>> getAllAppointments() {
        List<Appointment> appointments = appointmentRepository.findAll();

        if (appointments.isEmpty()) {
            throw new NoDataFoundInDatabaseException("No Appointment Data Found");
        }

        List<AppointmentResponseDto> appointmentDTOs = appointments.stream().map(appointment -> {
            AppointmentResponseDto dto = new AppointmentResponseDto();
            dto.setAppointmentId(appointment.getAppointmentId());
            dto.setDoctorName(appointment.getDoctor() != null ? appointment.getDoctor().getDoctorName() : "N/A");
            dto.setPatientName(appointment.getPatient() != null ? appointment.getPatient().getFullName() : "N/A");
            dto.setAppointmentDate(appointment.getAppointmentDate());
            dto.setAppointmentTime(appointment.getAppointmentTime());
            dto.setReason(appointment.getReason());
           
            return dto;
        }).toList();

        ResponseStructure<List<AppointmentResponseDto>> responseStructure = new ResponseStructure<>();
        responseStructure.setStatuscode(HttpStatus.OK.value());
        responseStructure.setMessage("Appointments fetched successfully");
        responseStructure.setData(appointmentDTOs);

        return new ResponseEntity<>(responseStructure, HttpStatus.OK);
    }

    @Override
    public ResponseEntity<ResponseStructure<Appointment>> getAppointmentById(Long appointmentId) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new NoDataFoundInDatabaseException("Appointment not found with ID: " + appointmentId));

        ResponseStructure<Appointment> responseStructure = new ResponseStructure<>();
        responseStructure.setStatuscode(HttpStatus.FOUND.value());
        responseStructure.setMessage("Appointment found");
        responseStructure.setData(appointment);

        return new ResponseEntity<>(responseStructure, HttpStatus.FOUND);
    }

    @Override
    public ResponseEntity<ResponseStructure<Appointment>> deleteAppointment(Long appointmentId) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new NoDataFoundInDatabaseException("Appointment not found with ID: " + appointmentId));

        appointmentRepository.delete(appointment);

        ResponseStructure<Appointment> responseStructure = new ResponseStructure<>();
        responseStructure.setStatuscode(HttpStatus.OK.value());
        responseStructure.setMessage("Appointment deleted successfully");
        responseStructure.setData(appointment);

        return new ResponseEntity<>(responseStructure, HttpStatus.OK);
    }

    @Override
    public ResponseEntity<ResponseStructure<Appointment>> updateAppointment(Long appointmentId, Appointment updatedAppointment) {
        Appointment existingAppointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new NoDataFoundInDatabaseException("Appointment not found with ID: " + appointmentId));

        updatedAppointment.setAppointmentId(existingAppointment.getAppointmentId());
        updatedAppointment.setDoctor(existingAppointment.getDoctor());
        updatedAppointment.setPatient(existingAppointment.getPatient());

        Appointment savedAppointment = appointmentRepository.save(updatedAppointment);

        ResponseStructure<Appointment> responseStructure = new ResponseStructure<>();
        responseStructure.setStatuscode(HttpStatus.OK.value());
        responseStructure.setMessage("Appointment updated successfully");
        responseStructure.setData(savedAppointment);

        return new ResponseEntity<>(responseStructure, HttpStatus.OK);
    }

    @Override
    public ResponseEntity<ResponseStructure<Appointment>> cancelAppointment(Long appointmentId) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new NoDataFoundInDatabaseException("Appointment not found with ID: " + appointmentId));

       

        Appointment updated = appointmentRepository.save(appointment);

        ResponseStructure<Appointment> response = new ResponseStructure<>();
        response.setStatuscode(HttpStatus.OK.value());
        response.setMessage("Appointment cancelled successfully");
        response.setData(updated);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @Override
    public ResponseEntity<ResponseStructure<List<Appointment>>> getAppointmentsByDoctor(String doctorName) {
        List<Appointment> appointments = appointmentRepository.findByDoctorDoctorName(doctorName);

        if (appointments.isEmpty()) {
            throw new NoDataFoundInDatabaseException("No Appointments found for doctor: " + doctorName);
        }

        ResponseStructure<List<Appointment>> response = new ResponseStructure<>();
        response.setStatuscode(HttpStatus.OK.value());
        response.setMessage("Appointments found for doctor: " + doctorName);
        response.setData(appointments);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @Override
    public ResponseEntity<ResponseStructure<Appointment>> checkInAppointment(Long appointmentId) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new NoDataFoundInDatabaseException("Appointment not found with ID: " + appointmentId));

       

        Appointment updated = appointmentRepository.save(appointment);

        ResponseStructure<Appointment> response = new ResponseStructure<>();
        response.setStatuscode(HttpStatus.OK.value());
        response.setMessage("Appointment marked as checked-in successfully");
        response.setData(updated);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @Override
    public ResponseEntity<ResponseStructure<List<AppointmentResponseDto>>> getAppointmentsForLoggedInDoctor() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();

        Optional<Doctor> optionalDoctor = doctorRepository.findByUserUsername(email);

        if (!optionalDoctor.isPresent()) {
            throw new DoctorNotFoundException("Doctor not found with email: " + email);
        }

        Doctor doctor = optionalDoctor.get();
        List<Appointment> appointments = appointmentRepository.findByDoctorDoctorId(doctor.getDoctorId());

        List<AppointmentResponseDto> responseDtoList = appointments.stream()
                .map(this::mapToAppointmentResponseDto)
                .collect(Collectors.toList());

        ResponseStructure<List<AppointmentResponseDto>> responseStructure = new ResponseStructure<>();
        responseStructure.setStatuscode(HttpStatus.OK.value());
        responseStructure.setMessage("Appointments fetched successfully");
        responseStructure.setData(responseDtoList);

        return new ResponseEntity<>(responseStructure, HttpStatus.OK);
    }

    private AppointmentResponseDto mapToAppointmentResponseDto(Appointment appointment) {
        AppointmentResponseDto dto = new AppointmentResponseDto();
        dto.setAppointmentId(appointment.getAppointmentId());
        dto.setDoctorName(appointment.getDoctor().getDoctorName());
        dto.setPatientName(appointment.getPatient().getFullName());
        dto.setAppointmentDate(appointment.getAppointmentDate());
        dto.setAppointmentTime(appointment.getAppointmentTime());
        dto.setReason(appointment.getReason());
       
        return dto;
    }
    @Override
    public ResponseEntity<ResponseStructure<List<AppointmentResponseDto>>> getConsultationHistoryByPatientId(int patientId) {
        Patient patient = patientRepository.findById(patientId)
            .orElseThrow(() -> new NoDataFoundInDatabaseException("Patient not found with ID: " + patientId));

        List<Appointment> appointments = appointmentRepository.findByPatientPatientId(patientId);

        if (appointments.isEmpty()) {
            throw new NoDataFoundInDatabaseException("No consultation history found for patient ID: " + patientId);
        }

        List<AppointmentResponseDto> dtoList = appointments.stream()
            .map(this::mapToAppointmentResponseDto)
            .collect(Collectors.toList());

        ResponseStructure<List<AppointmentResponseDto>> response = new ResponseStructure<>();
        response.setStatuscode(HttpStatus.OK.value());
        response.setMessage("Consultation history fetched successfully");
        response.setData(dtoList);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @Override
    public ResponseEntity<ResponseStructure<List<String>>> getAvailableTimeSlots(int doctorId, LocalDate date) {
        ResponseStructure<List<String>> responseStructure = new ResponseStructure<>();
        try {
            Doctor doctor = doctorRepository.findById(doctorId)
                    .orElseThrow(() -> new IllegalArgumentException("Doctor not found"));

            LocalTime startTime = LocalTime.of(9, 0);
            LocalTime endTime = LocalTime.of(17, 0);
            int intervalMinutes = 15;

            List<LocalTime> allPossibleSlots = new ArrayList<>();
            for (LocalTime time = startTime; time.isBefore(endTime); time = time.plusMinutes(intervalMinutes)) {
                allPossibleSlots.add(time);
            }

            List<Appointment> existingAppointments =
                    appointmentRepository.findByDoctor_DoctorIdAndAppointmentDate(doctorId, date);

            List<LocalTime> bookedTimes = existingAppointments.stream()
                    .map(Appointment::getAppointmentTime)
                    .collect(Collectors.toList());

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");

            // ✅ Compare LocalTime objects, not strings
            List<String> availableSlots = allPossibleSlots.stream()
                    .filter(slot -> !bookedTimes.contains(slot))
                    .map(slot -> slot.format(formatter))
                    .collect(Collectors.toList());

            responseStructure.setStatuscode(HttpStatus.OK.value());
            responseStructure.setMessage("Available time slots fetched successfully.");
            responseStructure.setData(availableSlots);

            return new ResponseEntity<>(responseStructure, HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            responseStructure.setStatuscode(HttpStatus.NOT_FOUND.value());
            responseStructure.setMessage("Error: " + e.getMessage());
            responseStructure.setData(null);
            return new ResponseEntity<>(responseStructure, HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            responseStructure.setStatuscode(HttpStatus.INTERNAL_SERVER_ERROR.value());
            responseStructure.setMessage("An unexpected error occurred.");
            responseStructure.setData(null);
            return new ResponseEntity<>(responseStructure, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
} 