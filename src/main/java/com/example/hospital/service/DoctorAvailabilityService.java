package com.example.hospital.service;

import java.util.List;

import org.springframework.http.ResponseEntity;

import com.example.hospital.dto.DoctorAvailabilityDto;
import com.example.hospital.utility.ResponseStructure;

public interface DoctorAvailabilityService {

    ResponseEntity<ResponseStructure<DoctorAvailabilityDto>> saveAvailability(DoctorAvailabilityDto availabilityDto);

    ResponseEntity<ResponseStructure<List<DoctorAvailabilityDto>>> getAvailableSlots(int doctorId, String date); // ⭐ CHANGED to 'int'
}
