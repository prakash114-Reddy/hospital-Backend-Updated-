// src/main/java/com/example/hospital/serviceImpl/UserServiceImpl.java
package com.example.hospital.serviceImpl;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.hospital.entity.User;
import com.example.hospital.enums.Role;
import com.example.hospital.exception.NoDataFoundInDatabaseException;
import com.example.hospital.exception.UserNotFoundException;
import com.example.hospital.jwt.config.JwtService;
import com.example.hospital.repository.UserRepository;
import com.example.hospital.service.EmailService;
import com.example.hospital.service.UserService;
import com.example.hospital.utility.OtpUtil;
import com.example.hospital.utility.ResponseStructure;


@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private EmailService emailService;

    @Autowired
    private JwtService jwtService; // ✅ Inject JwtService here

    @Override
    public ResponseEntity<String> sendOtpForVerification(String email) {
        Optional<User> userOptional = userRepository.findByEmail(email);

        if (userOptional.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found with email: " + email);
        }

        User user = userOptional.get();

        if (user.getEmail() == null || user.getEmail().isEmpty()) {
            return ResponseEntity.badRequest().body("User found, but email address is missing for OTP generation.");
        }

        String otp = OtpUtil.generateOtp();
        user.setOtp(otp);
        user.setOtpGeneratedTime(LocalDateTime.now());
        userRepository.save(user);

        boolean emailSent = emailService.sendOtpEmail(email, otp);

        if (emailSent) {
            return ResponseEntity.ok("OTP sent to " + email + " successfully.");
        } else {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Failed to send OTP to " + email + ".");
        }
    }

    @Override
    public ResponseEntity<Map<String, Object>> verifyOtp(String email, String enteredOtp) {
        Optional<User> userOptional = userRepository.findByEmail(email);

        Map<String, Object> responseBody = new HashMap<>();

        if (userOptional.isEmpty()) {
            responseBody.put("message", "User not found with email: " + email);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(responseBody);
        }

        User user = userOptional.get();

        // 1. Check if email is already verified
        if (user.isEmailVerified()) {
            responseBody.put("message", "Email is already verified for this user.");
            responseBody.put("role", user.getRole().name());
            // ✅ Generate and return token even if already verified, for seamless login
            String token = jwtService.generateToken(user); // Generate token
            responseBody.put("token", token); // Add token to response
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(responseBody); // Still 400 as a "warning" but with token
        }

        // 2. Check if OTP exists and is not null
        if (user.getOtp() == null || user.getOtpGeneratedTime() == null) {
            responseBody.put("message", "OTP not requested or expired. Please request a new OTP.");
            return ResponseEntity.badRequest().body(responseBody);
        }

        // 3. Check for OTP expiration (e.g., 5 minutes)
        long minutesSinceOtpGeneration = Duration.between(user.getOtpGeneratedTime(), LocalDateTime.now()).toMinutes();
        if (minutesSinceOtpGeneration > 5) {
            user.setOtp(null);
            user.setOtpGeneratedTime(null);
            userRepository.save(user);
            responseBody.put("message", "OTP has expired. Please request a new OTP.");
            return ResponseEntity.badRequest().body(responseBody);
        }

        // 4. Compare OTPs
        if (user.getOtp().equals(enteredOtp)) {
            user.setEmailVerified(true);
            user.setOtp(null);
            user.setOtpGeneratedTime(null);
            userRepository.save(user);

            responseBody.put("message", "Email verified successfully!");
            responseBody.put("role", user.getRole().name());
            String token = jwtService.generateToken(user); // ✅ Generate token
            responseBody.put("token", token); // ✅ Add token to response

            return ResponseEntity.ok(responseBody);
        } else {
            responseBody.put("message", "Invalid OTP.");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(responseBody);
        }
    }

    // --- Existing CRUD methods (no changes needed for OTP feature) ---

    @Override
    public ResponseEntity<ResponseStructure<User>> saveUser(User user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        User savedUser = userRepository.save(user);

        ResponseStructure<User> response = new ResponseStructure<>();
        response.setStatuscode(HttpStatus.CREATED.value());
        response.setMessage("User added successfully");
        response.setData(savedUser);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @Override
    public ResponseEntity<ResponseStructure<User>> getUserById(int userId) {
        Optional<User> optional = userRepository.findById(userId);
        if (optional.isEmpty()) {
            throw new UserNotFoundException("User not found with ID: " + userId);
        }

        User user = optional.get();
        ResponseStructure<User> response = new ResponseStructure<>();
        response.setStatuscode(HttpStatus.FOUND.value());
        response.setMessage("User found successfully");
        response.setData(user);

        return new ResponseEntity<>(response, HttpStatus.FOUND);
    }

    @Override
    public ResponseEntity<ResponseStructure<List<User>>> getAllUsers() {
        List<User> users = userRepository.findAll();
        if (users.isEmpty()) {
            throw new NoDataFoundInDatabaseException("No users found in the database");
        }

        ResponseStructure<List<User>> response = new ResponseStructure<>();
        response.setStatuscode(HttpStatus.FOUND.value());
        response.setMessage("Users retrieved successfully");
        response.setData(users);

        return new ResponseEntity<>(response, HttpStatus.FOUND);
    }

    @Override
    public ResponseEntity<ResponseStructure<User>> deleteUser(int userId) {
        Optional<User> optional = userRepository.findById(userId);
        if (optional.isEmpty()) {
            throw new UserNotFoundException("User not found with ID: " + userId);
        }

        User user = optional.get();
        userRepository.delete(user);

        ResponseStructure<User> response = new ResponseStructure<>();
        response.setStatuscode(HttpStatus.OK.value());
        response.setMessage("User deleted successfully");
        response.setData(user);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @Override
    public ResponseEntity<ResponseStructure<User>> updateUser(int userId, User updatedUser) {
        Optional<User> optional = userRepository.findById(userId);
        if (optional.isEmpty()) {
            throw new UserNotFoundException("User not found to update with ID: " + userId);
        }

        User existingUser = optional.get();
        updatedUser.setUserId(existingUser.getUserId());
        if (updatedUser.getPassword() == null || updatedUser.getPassword().isEmpty()) {
             updatedUser.setPassword(existingUser.getPassword());
        } else {
             updatedUser.setPassword(passwordEncoder.encode(updatedUser.getPassword()));
        }

        updatedUser.setEmailVerified(existingUser.isEmailVerified());
        updatedUser.setOtp(existingUser.getOtp());
        updatedUser.setOtpGeneratedTime(existingUser.getOtpGeneratedTime());

        User savedUser = userRepository.save(updatedUser);

        ResponseStructure<User> response = new ResponseStructure<>();
        response.setStatuscode(HttpStatus.OK.value());
        response.setMessage("User updated successfully");
        response.setData(savedUser);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

   
    @Override
    public boolean updateEmailByUsername(String username, String newEmail) {
        Optional<User> optionalUser = userRepository.findByUsername(username);
        if (optionalUser.isPresent()) {
            User user = optionalUser.get();
            user.setEmail(newEmail);
            userRepository.save(user);
            return true;
        }
        return false;
    }

    @Override
    public User findByUsername(String username) {
        return userRepository.findByUsername(username).orElse(null);
    }

    @Override
    public String getEmailByUsername(String username) {
        Optional<User> optionalUser = userRepository.findByUsername(username);
        return optionalUser.map(User::getEmail).orElse(null);
    }
    @Override
    public ResponseEntity<ResponseStructure<List<User>>> getUsersByRole(Role role) {
        List<User> users = userRepository.findByRole(role);
        ResponseStructure<List<User>> structure = new ResponseStructure<>();
        
        if (users.isEmpty()) {
            structure.setStatuscode(404);
            structure.setMessage("No users found with role: " + role);
            structure.setData(null);
            return ResponseEntity.status(404).body(structure);
        }

        structure.setStatuscode(200);
        structure.setMessage("Users fetched successfully with role: " + role);
        structure.setData(users);
        return ResponseEntity.ok(structure);
    }

}
