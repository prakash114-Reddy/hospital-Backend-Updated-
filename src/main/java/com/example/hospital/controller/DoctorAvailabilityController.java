package com.example.hospital.controller;

import com.example.hospital.dto.DoctorAvailabilityDto;
import com.example.hospital.service.DoctorAvailabilityService;
import com.example.hospital.utility.ResponseStructure;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/availability")
@CrossOrigin(origins = "http://localhost:4200")
public class DoctorAvailabilityController {

    @Autowired
    private DoctorAvailabilityService availabilityService;

    @PostMapping
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<ResponseStructure<DoctorAvailabilityDto>> saveAvailability(
            @RequestBody DoctorAvailabilityDto availabilityDto) {
        return availabilityService.saveAvailability(availabilityDto);
    }

    @GetMapping("/{doctorId}")
    @PreAuthorize("hasAnyRole('PATIENT', 'DOCTOR')")
    public ResponseEntity<ResponseStructure<List<DoctorAvailabilityDto>>> getAvailableSlots(
            @PathVariable int doctorId, @RequestParam String date) { // ⭐ CHANGED to 'int' to match Doctor entity
        return availabilityService.getAvailableSlots(doctorId, date);
    }
}
