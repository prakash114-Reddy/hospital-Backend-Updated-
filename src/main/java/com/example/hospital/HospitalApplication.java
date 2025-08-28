package com.example.hospital;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan; // ⭐ Add this import ⭐
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import com.example.hospital.entity.User;
import com.example.hospital.enums.Role;
import com.example.hospital.repository.UserRepository;

@EnableTransactionManagement
@SpringBootApplication
// ⭐ Add this annotation to scan the 'elastic' package ⭐
@ComponentScan(basePackages = {"com.example.hospital", "com.example.hospital.elastic"})
@EnableJpaRepositories(basePackages = "com.example.hospital.repository")
public class HospitalApplication {

    public static void main(String[] args) {
        SpringApplication.run(HospitalApplication.class, args);
    }
    
    @Bean
    CommandLineRunner createSuperAdmin(UserRepository userRepository, PasswordEncoder encoder) {
        return args -> {
            if (!userRepository.findByUsername("superadmin").isPresent()) {
                User user = new User();
                user.setUsername("superadmin");
                user.setPassword(encoder.encode("superadmin123"));
                user.setRole(Role.SUPERADMIN);
                userRepository.save(user);
                System.out.println("✅ SuperAdmin created.");
            }
        };
    }
}