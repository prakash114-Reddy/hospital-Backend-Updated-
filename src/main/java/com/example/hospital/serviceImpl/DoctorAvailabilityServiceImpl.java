package com.example.hospital.serviceImpl;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.example.hospital.dto.DoctorAvailabilityDto;
import com.example.hospital.entity.Appointment;
import com.example.hospital.entity.Doctor;
import com.example.hospital.entity.DoctorAvailability;
import com.example.hospital.exception.DoctorNotFoundException;
import com.example.hospital.exception.InvalidDateException;
import com.example.hospital.exception.InvalidTimeSlotException;
import com.example.hospital.repository.AppointmentRepository;
import com.example.hospital.repository.DoctorAvailabilityRepository;
import com.example.hospital.repository.DoctorRepository;
import com.example.hospital.service.DoctorAvailabilityService;
import com.example.hospital.utility.ResponseStructure;

@Service
public class DoctorAvailabilityServiceImpl implements DoctorAvailabilityService {

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private DoctorAvailabilityRepository availabilityRepository;

    @Autowired
    private AppointmentRepository appointmentRepository;

    private DoctorAvailability toEntity(DoctorAvailabilityDto dto) {
        DoctorAvailability entity = new DoctorAvailability();
        Doctor doctor = doctorRepository.findById(dto.getDoctorId())
                .orElseThrow(() -> new DoctorNotFoundException("Doctor not found with ID: " + dto.getDoctorId()));
        entity.setDoctor(doctor);
        entity.setAvailabilityDate(dto.getAvailabilityDate());
        entity.setStartTime(dto.getStartTime());
        entity.setEndTime(dto.getEndTime());
        return entity;
    }

    private DoctorAvailabilityDto toDto(DoctorAvailability entity) {
        DoctorAvailabilityDto dto = new DoctorAvailabilityDto();
        dto.setDoctorId(entity.getDoctor().getDoctorId());
        dto.setAvailabilityDate(entity.getAvailabilityDate());
        dto.setStartTime(entity.getStartTime());
        dto.setEndTime(entity.getEndTime());
        return dto;
    }

    @Override
    public ResponseEntity<ResponseStructure<DoctorAvailabilityDto>> saveAvailability(DoctorAvailabilityDto availabilityDto) {
        if (availabilityDto.getAvailabilityDate().isBefore(LocalDate.now())) {
            throw new InvalidDateException("Cannot add availability for a past date.");
        }
        if (availabilityDto.getStartTime().isAfter(availabilityDto.getEndTime()) ||
            availabilityDto.getStartTime().equals(availabilityDto.getEndTime())) {
            throw new InvalidTimeSlotException("Start time must be before end time.");
        }

        DoctorAvailability savedAvailability = availabilityRepository.save(toEntity(availabilityDto));

        ResponseStructure<DoctorAvailabilityDto> structure = new ResponseStructure<>();
        structure.setStatuscode(HttpStatus.CREATED.value());
        structure.setMessage("Doctor availability saved successfully!");
        structure.setData(toDto(savedAvailability));

        return new ResponseEntity<>(structure, HttpStatus.CREATED);
    }

    @Override
    public ResponseEntity<ResponseStructure<List<DoctorAvailabilityDto>>> getAvailableSlots(int doctorId, String date) {
        LocalDate availabilityDate = LocalDate.parse(date);
        System.out.println("DEBUG: Fetching availability for Doctor ID: " + doctorId + " on Date: " + availabilityDate);

        // Get all availability for this doctor and date
        List<DoctorAvailability> availabilities = availabilityRepository
                .findByDoctor_DoctorIdAndAvailabilityDate(doctorId, availabilityDate);

        if (availabilities.isEmpty()) {
            System.out.println("DEBUG: No availability found for this date in the database.");
            ResponseStructure<List<DoctorAvailabilityDto>> emptyStructure = new ResponseStructure<>();
            emptyStructure.setStatuscode(HttpStatus.OK.value());
            emptyStructure.setMessage("No availability found for this doctor on the selected date.");
            emptyStructure.setData(new ArrayList<>());
            return new ResponseEntity<>(emptyStructure, HttpStatus.OK);
        }

        // Get booked appointments and normalize times to minutes
        List<LocalTime> bookedTimes = appointmentRepository
                .findByDoctor_DoctorIdAndAppointmentDate(doctorId, availabilityDate).stream()
                .map(a -> a.getAppointmentTime().truncatedTo(ChronoUnit.MINUTES))
                .collect(Collectors.toList());

        System.out.println("DEBUG: Booked appointment times (minutes only): " + bookedTimes);

        List<DoctorAvailabilityDto> availableSlots = new ArrayList<>();
        int slotDurationMinutes = 15;

        for (DoctorAvailability availability : availabilities) {
            LocalTime currentSlotTime = availability.getStartTime();

            while (currentSlotTime.isBefore(availability.getEndTime())) {
                LocalTime truncatedSlot = currentSlotTime.truncatedTo(ChronoUnit.MINUTES);

                if (!bookedTimes.contains(truncatedSlot)) {
                    DoctorAvailabilityDto slotDto = new DoctorAvailabilityDto();
                    slotDto.setDoctorId(doctorId);
                    slotDto.setAvailabilityDate(availabilityDate);
                    slotDto.setStartTime(truncatedSlot);
                    slotDto.setEndTime(truncatedSlot.plusMinutes(slotDurationMinutes));
                    availableSlots.add(slotDto);
                }

                currentSlotTime = currentSlotTime.plusMinutes(slotDurationMinutes);
            }
        }

        System.out.println("DEBUG: Generated " + availableSlots.size() + " available time slots.");

        ResponseStructure<List<DoctorAvailabilityDto>> structure = new ResponseStructure<>();
        structure.setStatuscode(HttpStatus.OK.value());
        structure.setMessage("Available slots fetched successfully!");
        structure.setData(availableSlots);

        return new ResponseEntity<>(structure, HttpStatus.OK);
    }
}
