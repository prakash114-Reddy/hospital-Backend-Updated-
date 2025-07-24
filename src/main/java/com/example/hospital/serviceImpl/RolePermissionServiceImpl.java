package com.example.hospital.serviceImpl;

import com.example.hospital.entity.Permission;
import com.example.hospital.entity.RolePermission;
import com.example.hospital.enums.Role;
import com.example.hospital.repository.PermissionRepository;
import com.example.hospital.repository.RolePermissionRepository;
import com.example.hospital.service.RolePermissionService;
import com.example.hospital.utility.ResponseStructure;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class RolePermissionServiceImpl implements RolePermissionService {

    @Autowired
    private RolePermissionRepository rolePermissionRepository;

    @Autowired
    private PermissionRepository permissionRepository;

    @Override
    public ResponseEntity<ResponseStructure<List<Permission>>> getPermissionsByRole(Role role) {
        List<RolePermission> rolePermissions = rolePermissionRepository.findByRole(role);
        List<Permission> permissions = new ArrayList<>();
        for (RolePermission rp : rolePermissions) {
            permissions.add(rp.getPermission());
        }

        ResponseStructure<List<Permission>> response = new ResponseStructure<>();
        response.setStatuscode(HttpStatus.OK.value());
        response.setMessage(permissions.isEmpty() ? "No permissions found for role " + role : "Permissions retrieved for role " + role);
        response.setData(permissions);

        return ResponseEntity.ok(response);
    }

    @Override
    public ResponseEntity<ResponseStructure<String>> updatePermissionsForRole(Role role, List<Long> permissionIds) {
        // Remove existing permissions
        rolePermissionRepository.deleteByRole(role);

        // Assign new permissions
        for (Long permissionId : permissionIds) {
            Permission permission = permissionRepository.findById(permissionId)
                    .orElseThrow(() -> new RuntimeException("Permission not found: " + permissionId));
            rolePermissionRepository.save(new RolePermission(role, permission));
        }

        ResponseStructure<String> response = new ResponseStructure<>();
        response.setStatuscode(HttpStatus.OK.value());
        response.setMessage("Permissions updated successfully for role " + role);
        response.setData("Total permissions assigned: " + permissionIds.size());

        return ResponseEntity.ok(response);
    }
}
