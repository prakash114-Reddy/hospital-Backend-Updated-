package com.example.hospital.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import com.example.hospital.entity.Doctor;
import com.example.hospital.repository.DoctorRepository;
import com.example.hospital.service.DoctorService;
import com.example.hospital.utility.ResponseStructure;

@RestController
@RequestMapping("/api/doctors")
public class DoctorController {

    @Autowired
    private DoctorService doctorService;

    @Autowired
    private DoctorRepository doctorRepository;

    /**
     * ✅ Get the doctor details for the currently logged-in user.
     */
    @GetMapping("/me")
    public ResponseEntity<ResponseStructure<Doctor>> getLoggedInDoctor() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName(); // Gets logged-in user's username

        Optional<Doctor> doctorOpt = doctorRepository.findByUserUsername(username);

        ResponseStructure<Doctor> response = new ResponseStructure<>();

        if (doctorOpt.isPresent()) {
            response.setStatuscode(200);
            response.setMessage("Doctor fetched successfully");
            response.setData(doctorOpt.get());
            return ResponseEntity.ok(response);
        } else {
            response.setStatuscode(404);
            response.setMessage("Doctor not found for username: " + username);
            response.setData(null);
            return ResponseEntity.status(404).body(response);
        }
    }

    /**
     * Create a new doctor.
     */
    @PostMapping
    public ResponseEntity<ResponseStructure<Doctor>> saveDoctor(@RequestBody Doctor doctor) {
        return doctorService.saveDoctor(doctor);
    }

    /**
     * Get all doctors.
     */
    @GetMapping
    public ResponseEntity<ResponseStructure<List<Doctor>>> getAllDoctors() {
        return doctorService.getAllDoctors();
    }

    /**
     * Get doctor by ID.
     */
    @GetMapping("/{doctorId}")
    public ResponseEntity<ResponseStructure<Doctor>> getDoctorById(@PathVariable int doctorId) {
        return doctorService.getDoctorById(doctorId);
    }

    /**
     * Delete doctor by ID.
     */
    @DeleteMapping("/{doctorId}")
    public ResponseEntity<ResponseStructure<Doctor>> deleteDoctorById(@PathVariable int doctorId) {
        return doctorService.deleteDoctorById(doctorId);
    }

    /**
     * Update doctor details.
     */
    @PutMapping("/{doctorId}")
    public ResponseEntity<ResponseStructure<Doctor>> updateDoctor(
            @PathVariable int doctorId,
            @RequestBody Doctor doctor) {
        return doctorService.updateDoctor(doctorId, doctor);
    }

    /**
     * Get doctor by username.
     */
    @GetMapping("/username/{username}")
    public ResponseEntity<ResponseStructure<Doctor>> getDoctorByUsername(@PathVariable String username) {
        return doctorService.getDoctorByUsername(username);
    }
}
