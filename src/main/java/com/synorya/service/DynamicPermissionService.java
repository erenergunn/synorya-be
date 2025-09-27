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
public class DynamicPermissionService {

    @Autowired
    private DynamicPermissionRepository dynamicPermissionRepository;

    @Autowired
    private DynamicRolePermissionRepository rolePermissionRepository;

    @Autowired
    private DynamicAccessControlService accessControlService;

    public List<DynamicPermission> findAllActivePermissions() {
        return dynamicPermissionRepository.findByIsActiveTrueOrderByCategory();
    }

    public Optional<DynamicPermission> findById(Long id) {
        return dynamicPermissionRepository.findById(id);
    }

    public Optional<DynamicPermission> findByName(String name) {
        return dynamicPermissionRepository.findByNameAndIsActiveTrue(name);
    }

    public List<DynamicPermission> findByCategory(String category) {
        return dynamicPermissionRepository.findByCategoryAndIsActiveTrue(category);
    }

    public List<String> getAllCategories() {
        return dynamicPermissionRepository.findAllCategories();
    }

    public List<DynamicPermission> searchPermissionsByName(String name) {
        return dynamicPermissionRepository.findByNameContainingAndIsActiveTrue(name);
    }

    public DynamicPermission createPermission(String name, String description, String category, User createdBy) {
        // Check if user has permission to create permissions
        if (!accessControlService.hasGlobalPermission(createdBy, "MANAGE_PERMISSIONS")) {
            throw new SecurityException("Insufficient permissions to create permissions");
        }

        if (dynamicPermissionRepository.existsByNameAndIsActiveTrue(name)) {
            throw new IllegalArgumentException("Permission with name '" + name + "' already exists");
        }

        DynamicPermission permission = new DynamicPermission(name, description, category);
        permission.setCreatedBy(createdBy);
        return dynamicPermissionRepository.save(permission);
    }

    public DynamicPermission updatePermission(Long permissionId, String name, String description, String category, User updatedBy) {
        // Check if user has permission to update permissions
        if (!accessControlService.hasGlobalPermission(updatedBy, "MANAGE_PERMISSIONS")) {
            throw new SecurityException("Insufficient permissions to update permissions");
        }

        DynamicPermission permission = dynamicPermissionRepository.findById(permissionId)
                .orElseThrow(() -> new IllegalArgumentException("Permission not found"));

        if (permission.isSystemPermission()) {
            throw new IllegalArgumentException("Cannot modify system permissions");
        }

        // Check if new name conflicts with existing permission
        if (!permission.getName().equals(name) && dynamicPermissionRepository.existsByNameAndIsActiveTrue(name)) {
            throw new IllegalArgumentException("Permission with name '" + name + "' already exists");
        }

        permission.setName(name);
        permission.setDescription(description);
        permission.setCategory(category);
        return dynamicPermissionRepository.save(permission);
    }

    public void deactivatePermission(Long permissionId, User deactivatedBy) {
        // Check if user has permission to deactivate permissions
        if (!accessControlService.hasGlobalPermission(deactivatedBy, "MANAGE_PERMISSIONS")) {
            throw new SecurityException("Insufficient permissions to deactivate permissions");
        }

        DynamicPermission permission = dynamicPermissionRepository.findById(permissionId)
                .orElseThrow(() -> new IllegalArgumentException("Permission not found"));

        if (permission.isSystemPermission()) {
            throw new IllegalArgumentException("Cannot deactivate system permissions");
        }

        // Deactivate all role-permission assignments for this permission
        List<DynamicRolePermission> rolePermissions = rolePermissionRepository.findByPermissionAndIsActiveTrue(permission);
        rolePermissions.forEach(rp -> rp.setActive(false));
        rolePermissionRepository.saveAll(rolePermissions);

        // Deactivate the permission
        permission.setActive(false);
        dynamicPermissionRepository.save(permission);
    }

    public List<DynamicRole> getPermissionRoles(Long permissionId) {
        return rolePermissionRepository.findActiveByPermissionId(permissionId)
                .stream()
                .map(DynamicRolePermission::getRole)
                .distinct()
                .toList();
    }

    public boolean permissionExists(String name) {
        return dynamicPermissionRepository.existsByNameAndIsActiveTrue(name);
    }

    public List<DynamicPermission> getSystemPermissions() {
        return dynamicPermissionRepository.findByIsSystemPermissionTrue();
    }
}
