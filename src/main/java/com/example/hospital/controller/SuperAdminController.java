package com.example.hospital.controller;

import com.example.hospital.entity.Permission;
import com.example.hospital.enums.Role;
import com.example.hospital.service.PermissionService;
import com.example.hospital.service.RolePermissionService;
import com.example.hospital.utility.ResponseStructure;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/superadmin")
@CrossOrigin(origins = "http://localhost:4200")
public class SuperAdminController {

    @Autowired
    private PermissionService permissionService;

    @Autowired
    private RolePermissionService rolePermissionService;

    /**
     * 1. Get all permissions
     */
    @GetMapping("/permissions")
    public ResponseEntity<ResponseStructure<List<Permission>>> getAllPermissions() {
        return permissionService.getAllPermissions();
    }

    /**
     * 2. Get permissions assigned to a specific role
     */
    @GetMapping("/roles/{role}/permissions")
    public ResponseEntity<ResponseStructure<List<Permission>>> getPermissionsByRole(@PathVariable("role") String role) {
        Role enumRole = Role.valueOf(role.toUpperCase()); // Convert case-insensitive
        return rolePermissionService.getPermissionsByRole(enumRole);
    }

    /**
     * 3. Update permissions for a role
     */
    @PutMapping("/roles/{role}/permissions")
    public ResponseEntity<ResponseStructure<String>> updatePermissionsForRole(
            @PathVariable("role") String role,
            @RequestBody List<Long> permissionIds) {
        Role enumRole = Role.valueOf(role.toUpperCase()); // Convert case-insensitive
        return rolePermissionService.updatePermissionsForRole(enumRole, permissionIds);
    }
}
