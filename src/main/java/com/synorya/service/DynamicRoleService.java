package com.synorya.service;

import com.synorya.model.*;
import com.synorya.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class DynamicRoleService {

    @Autowired
    private DynamicRoleRepository dynamicRoleRepository;

    @Autowired
    private DynamicRolePermissionRepository rolePermissionRepository;

    @Autowired
    private UserRoleRepository userRoleRepository;

    @Autowired
    private AccessControlService accessControlService; // Changed from DynamicAccessControlService

    public List<DynamicRole> findAllActiveRoles() {
        return dynamicRoleRepository.findByIsActiveTrueOrderByName();
    }

    public Optional<DynamicRole> findById(Long id) {
        return dynamicRoleRepository.findById(id);
    }

    public Optional<DynamicRole> findByName(String name) {
        return dynamicRoleRepository.findByNameAndIsActiveTrue(name);
    }

    public List<DynamicRole> findRolesByScopeType(DynamicRole.RoleScopeType scopeType) {
        return dynamicRoleRepository.findRolesByScopeType(scopeType);
    }

    public List<DynamicRole> searchRolesByName(String name) {
        return dynamicRoleRepository.findByNameContainingAndIsActiveTrue(name);
    }

    public DynamicRole createRole(String code, String name, String description, DynamicRole.RoleScopeType scopeType, User createdBy) {
        // Check if user has permission to create roles
        if (!accessControlService.canManageDynamicRoles(createdBy)) {
            throw new SecurityException("Insufficient permissions to create roles");
        }

        if (dynamicRoleRepository.existsByCodeAndIsActiveTrue(code)) {
            throw new IllegalArgumentException("Role with code '" + code + "' already exists");
        }

        if (dynamicRoleRepository.existsByNameAndIsActiveTrue(name)) {
            throw new IllegalArgumentException("Role with name '" + name + "' already exists");
        }

        DynamicRole role = new DynamicRole(code, name, description, scopeType);
        role.setCreatedBy(createdBy);
        return dynamicRoleRepository.save(role);
    }

    public DynamicRole updateRole(Long roleId, String code, String name, String description, DynamicRole.RoleScopeType scopeType, User updatedBy) {
        // Check if user has permission to update roles
        if (!accessControlService.canManageDynamicRoles(updatedBy)) {
            throw new SecurityException("Insufficient permissions to update roles");
        }

        DynamicRole role = dynamicRoleRepository.findById(roleId)
                .orElseThrow(() -> new IllegalArgumentException("Role not found"));

        if (role.isSystemRole()) {
            throw new IllegalArgumentException("Cannot modify system roles");
        }

        // Check if new code conflicts with existing role
        if (!role.getCode().equals(code) && dynamicRoleRepository.existsByCodeAndIsActiveTrue(code)) {
            throw new IllegalArgumentException("Role with code '" + code + "' already exists");
        }

        // Check if new name conflicts with existing role
        if (!role.getName().equals(name) && dynamicRoleRepository.existsByNameAndIsActiveTrue(name)) {
            throw new IllegalArgumentException("Role with name '" + name + "' already exists");
        }

        role.setCode(code);
        role.setName(name);
        role.setDescription(description);
        role.setScopeType(scopeType);
        return dynamicRoleRepository.save(role);
    }

    public void deactivateRole(Long roleId, User deactivatedBy) {
        // Check if user has permission to deactivate roles
        if (!accessControlService.canManageDynamicRoles(deactivatedBy)) {
            throw new SecurityException("Insufficient permissions to deactivate roles");
        }

        DynamicRole role = dynamicRoleRepository.findById(roleId)
                .orElseThrow(() -> new IllegalArgumentException("Role not found"));

        if (role.isSystemRole()) {
            throw new IllegalArgumentException("Cannot deactivate system roles");
        }

        // Deactivate all user assignments for this role
        List<UserRole> assignments = userRoleRepository.findActiveAssignmentsByRole(role);
        assignments.forEach(assignment -> assignment.setActive(false));
        userRoleRepository.saveAll(assignments);

        // Deactivate the role
        role.setActive(false);
        dynamicRoleRepository.save(role);
    }

    public void addPermissionToRole(Long roleId, Long permissionId, User assignedBy) {
        // Check if user has permission to manage role permissions
        if (!accessControlService.canManageDynamicRoles(assignedBy)) {
            throw new SecurityException("Insufficient permissions to manage role permissions");
        }

        DynamicRole role = dynamicRoleRepository.findById(roleId)
                .orElseThrow(() -> new IllegalArgumentException("Role not found"));

        DynamicPermission permission = dynamicPermissionRepository.findById(permissionId)
                .orElseThrow(() -> new IllegalArgumentException("Permission not found"));

        if (rolePermissionRepository.existsByRoleAndPermissionAndIsActiveTrue(role, permission)) {
            throw new IllegalArgumentException("Permission already assigned to role");
        }

        DynamicRolePermission rolePermission = new DynamicRolePermission(role, permission);
        rolePermission.setAssignedBy(assignedBy);
        rolePermissionRepository.save(rolePermission);
    }

    public void removePermissionFromRole(Long roleId, Long permissionId, User removedBy) {
        // Check if user has permission to manage role permissions
        if (!accessControlService.canManageDynamicRoles(removedBy)) {
            throw new SecurityException("Insufficient permissions to manage role permissions");
        }

        DynamicRole role = dynamicRoleRepository.findById(roleId)
                .orElseThrow(() -> new IllegalArgumentException("Role not found"));

        DynamicPermission permission = dynamicPermissionRepository.findById(permissionId)
                .orElseThrow(() -> new IllegalArgumentException("Permission not found"));

        DynamicRolePermission rolePermission = rolePermissionRepository
                .findByRoleAndPermissionAndIsActiveTrue(role, permission)
                .orElseThrow(() -> new IllegalArgumentException("Permission not assigned to role"));

        rolePermission.setActive(false);
        rolePermissionRepository.save(rolePermission);
    }

    public List<DynamicPermission> getRolePermissions(Long roleId) {
        return dynamicPermissionRepository.findPermissionsByRoleId(roleId);
    }

    public List<User> getRoleUsers(Long roleId) {
        DynamicRole role = dynamicRoleRepository.findById(roleId)
                .orElseThrow(() -> new IllegalArgumentException("Role not found"));

        return userRoleRepository.findUsersByRole(role, java.time.LocalDateTime.now());
    }

    public boolean roleExists(String name) {
        return dynamicRoleRepository.existsByNameAndIsActiveTrue(name);
    }

    public List<DynamicRole> getSystemRoles() {
        return dynamicRoleRepository.findByIsSystemRoleTrue();
    }

    @Autowired
    private DynamicPermissionRepository dynamicPermissionRepository;
}
