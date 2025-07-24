package com.example.hospital.service;

import com.example.hospital.entity.Permission;
import com.example.hospital.utility.ResponseStructure;
import org.springframework.http.ResponseEntity;

import java.util.List;

public interface PermissionService {

    ResponseEntity<ResponseStructure<List<Permission>>> getAllPermissions();

    ResponseEntity<ResponseStructure<Permission>> createPermission(String permissionName);
}
