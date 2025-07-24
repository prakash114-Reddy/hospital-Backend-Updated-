package com.example.hospital.repository;

import com.example.hospital.entity.RolePermission;
import com.example.hospital.enums.Role;

import jakarta.transaction.Transactional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RolePermissionRepository extends JpaRepository<RolePermission, Long> {
    List<RolePermission> findByRole(Role role);
    @Modifying
    @Transactional
    void deleteByRole(Role role);
}
