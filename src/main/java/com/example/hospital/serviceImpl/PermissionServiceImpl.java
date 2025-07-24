package com.example.hospital.serviceImpl;

import com.example.hospital.entity.Permission;
import com.example.hospital.repository.PermissionRepository;
import com.example.hospital.service.PermissionService;
import com.example.hospital.utility.ResponseStructure;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PermissionServiceImpl implements PermissionService {

    @Autowired
    private PermissionRepository permissionRepository;

    @Override
    public ResponseEntity<ResponseStructure<List<Permission>>> getAllPermissions() {
        List<Permission> permissions = permissionRepository.findAll();

        ResponseStructure<List<Permission>> response = new ResponseStructure<>();
        response.setStatuscode(HttpStatus.OK.value());
        response.setMessage(permissions.isEmpty() ? "No permissions found" : "List of permissions retrieved");
        response.setData(permissions);

        return ResponseEntity.ok(response);
    }

    @Override
    public ResponseEntity<ResponseStructure<Permission>> createPermission(String permissionName) {
        if (permissionRepository.findByName(permissionName) != null) {
            throw new RuntimeException("Permission already exists: " + permissionName);
        }

        Permission savedPermission = permissionRepository.save(new Permission(permissionName));

        ResponseStructure<Permission> response = new ResponseStructure<>();
        response.setStatuscode(HttpStatus.CREATED.value());
        response.setMessage("Permission created successfully");
        response.setData(savedPermission);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }
}
