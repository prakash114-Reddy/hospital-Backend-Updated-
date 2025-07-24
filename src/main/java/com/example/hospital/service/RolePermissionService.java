package com.example.hospital.service;

import com.example.hospital.entity.Permission;
import com.example.hospital.enums.Role;
import com.example.hospital.utility.ResponseStructure;

import jakarta.transaction.Transactional;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Transactional

public interface RolePermissionService {

    ResponseEntity<ResponseStructure<List<Permission>>> getPermissionsByRole(Role role);

    ResponseEntity<ResponseStructure<String>> updatePermissionsForRole(Role role, List<Long> permissionIds);
}
