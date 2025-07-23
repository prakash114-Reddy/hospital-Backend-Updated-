// src/main/java/com/example/hospital/repository/UserRepository.java
package com.example.hospital.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.hospital.entity.User;
import com.example.hospital.enums.Role;

@Repository
public interface UserRepository extends JpaRepository<User, Integer> {
	Optional<User> findByUsername(String username);
	List<User> findByRole(Role role);
    Optional<User> findByEmail(String email); // ✅ ADDED THIS LINE: Essential for finding user by email
}