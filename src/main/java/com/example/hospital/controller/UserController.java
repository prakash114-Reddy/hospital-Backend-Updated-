// src/main/java/com/example/hospital/controller/UserController.java
package com.example.hospital.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus; // Import HttpStatus
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.example.hospital.entity.User;
import com.example.hospital.enums.Role;
import com.example.hospital.service.UserService;
import com.example.hospital.utility.ResponseStructure;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;

    @PreAuthorize("hasRole('SUPERADMIN')")	
    @PostMapping
    public ResponseEntity<ResponseStructure<User>> saveUser(@RequestBody User user) {
        if (user.getRole() == Role.SUPERADMIN) {
            // ✅ CORRECTED: Ensure the returned body matches ResponseStructure<User>
            ResponseStructure<User> response = new ResponseStructure<>();
            response.setMessage("Creating SUPERADMIN is not allowed via this endpoint.");
            response.setStatuscode(HttpStatus.FORBIDDEN.value()); // Use HttpStatus enum
            response.setData(null);
            return new ResponseEntity<>(response, HttpStatus.FORBIDDEN);
        }
        return userService.saveUser(user);
    }

    @PreAuthorize("hasAnyRole('SUPERADMIN','ADMIN','DOCTOR','RECEPTIONIST','PATIENT')")
    @GetMapping("/{userId}")
    public ResponseEntity<ResponseStructure<User>> getUserById(@PathVariable("userId") int userId) {
        return userService.getUserById(userId);
    }

    @PreAuthorize("hasRole('SUPERADMIN')")
    @GetMapping
    public ResponseEntity<ResponseStructure<List<User>>> getAllUsers() {
        return userService.getAllUsers();
    }

    @PreAuthorize("hasRole('SUPERADMIN')")
    @DeleteMapping("/{userId}")
    public ResponseEntity<ResponseStructure<User>> deleteUser(@PathVariable("userId") int userId) {
        return userService.deleteUser(userId);
    }

    @PreAuthorize("hasRole('SUPERADMIN')")
    @PutMapping("/{userId}")
    public ResponseEntity<ResponseStructure<User>> updateUser(
            @PathVariable("userId") int userId,
            @RequestBody User updatedUser) {
        return userService.updateUser(userId, updatedUser);
    }
    @PreAuthorize("hasRole('SUPERADMIN')")
    @GetMapping("/admins")
    public ResponseEntity<ResponseStructure<List<User>>> getAllAdmins() {
        return userService.getUsersByRole(Role.ADMIN);
    }

}
