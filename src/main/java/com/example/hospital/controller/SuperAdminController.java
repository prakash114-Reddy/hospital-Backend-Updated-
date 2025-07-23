package com.example.hospital.controller;

import java.util.List;


import com.example.hospital.service.UserService; // ✅ Missing Import
import com.example.hospital.utility.ResponseStructure;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.example.hospital.entity.User;
import com.example.hospital.enums.Role;

@RestController
@RequestMapping("/api/superadmin")
@PreAuthorize("hasRole('SUPERADMIN')") // ✅ Only SUPERADMINs can access all methods here
public class SuperAdminController {

    @Autowired
    private UserService userService;

    @GetMapping("/admins")
    public ResponseEntity<ResponseStructure<List<User>>> getAllAdmins() {
        return userService.getUsersByRole(Role.ADMIN);
    }

    @GetMapping("/doctors")
    public ResponseEntity<ResponseStructure<List<User>>> getAllDoctors() {
        return userService.getUsersByRole(Role.DOCTOR);
    }

    @GetMapping("/receptionists")
    public ResponseEntity<ResponseStructure<List<User>>> getAllReceptionists() {
        return userService.getUsersByRole(Role.RECEPTIONIST);
    }

    @GetMapping("/patients")
    public ResponseEntity<ResponseStructure<List<User>>> getAllPatients() {
        return userService.getUsersByRole(Role.PATIENT);
    }
}
