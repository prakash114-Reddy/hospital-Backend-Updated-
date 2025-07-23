// src/main/java/com/example/hospital/service/UserService.java
package com.example.hospital.service;

import java.util.List;
import java.util.Map; // ✅ Import Map for the new return type

import org.springframework.http.ResponseEntity;

import com.example.hospital.entity.User;
import com.example.hospital.enums.Role;
import com.example.hospital.utility.ResponseStructure;

public interface UserService {
    ResponseEntity<ResponseStructure<User>> saveUser(User user);
    ResponseEntity<ResponseStructure<User>> getUserById(int userId);
    ResponseEntity<ResponseStructure<List<User>>> getAllUsers();
    ResponseEntity<ResponseStructure<User>> deleteUser(int id);
    ResponseEntity<ResponseStructure<User>> updateUser(int userId, User updateUser);
    ResponseEntity<ResponseStructure<List<User>>> getUsersByRole(Role role);
    boolean updateEmailByUsername(String username, String email);
    User findByUsername(String username);
    String getEmailByUsername(String username);

    // ✅ UPDATED: Now takes 'email' and returns String (message)
    ResponseEntity<String> sendOtpForVerification(String email);

    // ✅ UPDATED: Now takes 'email' and returns Map<String, Object> (message + role)
    ResponseEntity<Map<String, Object>> verifyOtp(String email, String enteredOtp);
}