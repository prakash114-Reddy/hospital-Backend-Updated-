package com.example.hospital.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.*;

import com.example.hospital.dto.AuthResponse;
import com.example.hospital.dto.UserDto;
import com.example.hospital.entity.User;
import com.example.hospital.enums.Role;
import com.example.hospital.jwt.config.JwtService;
import com.example.hospital.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // ✅ Login Endpoint
    @PostMapping("/signin")
    public ResponseEntity<?> login(@RequestBody UserDto loginRequest) {
        try {
            authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                    loginRequest.getUsername(),
                    loginRequest.getPassword()
                )
            );

            User user = userRepository.findByUsername(loginRequest.getUsername())
                    .orElseThrow(() -> new RuntimeException("User not found"));

            String jwtToken = jwtService.generateToken(user);

            Map<String, Object> response = new java.util.HashMap<>();
            response.put("token", jwtToken);
            response.put("role", user.getRole().name());

            if (user.getRole() == Role.DOCTOR && user.getDoctor() != null) {
                response.put("doctorName", user.getDoctor().getDoctorName());
            } else if (user.getRole() == Role.PATIENT && user.getPatient() != null) {
                response.put("patientId", user.getPatient().getPatientId());
                response.put("patientName", user.getPatient().getPatientName()); // optional
            }

            return ResponseEntity.ok(response);

        } catch (AuthenticationException e) {
            return ResponseEntity.status(401).body("Invalid credentials");
        }
    }

    @PostMapping("/signup")
    public ResponseEntity<?> register(@RequestBody UserDto userDto) {
        if (userRepository.findByUsername(userDto.getUsername()).isPresent()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Username already taken"));
        }

        Role requestedRole;
        try {
            requestedRole = Role.valueOf(userDto.getRole());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("message", "Invalid role"));
        }

        // ❌ Block public signup for SUPERADMIN and ADMIN
        if (requestedRole == Role.SUPERADMIN || requestedRole == Role.ADMIN) {
            return ResponseEntity.status(403).body(Map.of("message", "Not allowed to register as ADMIN or SUPERADMIN"));
        }

        User user = new User();
        user.setUsername(userDto.getUsername());
        user.setPassword(passwordEncoder.encode(userDto.getPassword()));
        user.setRole(requestedRole);

        userRepository.save(user);
        return ResponseEntity.ok(Map.of("message", "User registered successfully"));
    }


}
