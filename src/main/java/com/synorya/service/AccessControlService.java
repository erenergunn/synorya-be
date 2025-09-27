package com.synorya.service;

import com.synorya.model.*;
import com.synorya.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class AccessControlService {

    @Autowired
    private UserRoleRepository userRoleRepository;

    @Autowired
    private DynamicPermissionRepository dynamicPermissionRepository;

    @Autowired
    private DynamicRolePermissionRepository rolePermissionRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private DynamicRoleRepository dynamicRoleRepository;

    /**
     * Check if a user has a specific permission by name
     */
    public boolean hasPermission(User user, String permissionName) {
        DynamicPermission permission = dynamicPermissionRepository.findByNameAndIsActiveTrue(permissionName)
                .orElse(null);

        if (permission == null) {
            return false;
        }

        LocalDateTime now = LocalDateTime.now();
        List<UserRole> activeRoles = userRoleRepository.findActiveAssignmentsByUser(user, now);

        Set<Long> roleIds = activeRoles.stream()
                .map(ur -> ur.getDynamicRole().getId())
                .collect(Collectors.toSet());

        if (roleIds.isEmpty()) {
            return false;
        }

        Set<DynamicPermission> userPermissions = dynamicPermissionRepository.findPermissionsByRoleIds(List.copyOf(roleIds));
        return userPermissions.contains(permission);
    }

    /**
     * Check if a user has a specific permission in a department context
     */
    public boolean hasPermissionInDepartment(User user, String permissionName, Department department) {
        DynamicPermission permission = dynamicPermissionRepository.findByNameAndIsActiveTrue(permissionName)
                .orElse(null);

        if (permission == null) {
            return false;
        }

        LocalDateTime now = LocalDateTime.now();
        List<UserRole> userRolesInDept = userRoleRepository.findDepartmentAssignmentsByUser(user, department, now);

        Set<Long> roleIds = userRolesInDept.stream()
                .map(ur -> ur.getDynamicRole().getId())
                .collect(Collectors.toSet());

        if (roleIds.isEmpty()) {
            return false;
        }

        Set<DynamicPermission> userPermissions = dynamicPermissionRepository.findPermissionsByRoleIds(List.copyOf(roleIds));
        return userPermissions.contains(permission);
    }

    /**
     * Check if a user can manage another user (for delegation purposes)
     */
    public boolean canManageUser(User manager, User targetUser) {
        // Admins can manage anyone
        if (manager.isAdmin()) {
            return true;
        }

        // Managers can manage users in their department or sub-departments
        if (manager.isManager()) {
            Set<Department> managerDepts = manager.getDepartments();
            Set<Department> targetDepts = targetUser.getDepartments();

            for (Department managerDept : managerDepts) {
                for (Department targetDept : targetDepts) {
                    if (targetDept.equals(managerDept) || targetDept.isChildOf(managerDept)) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    /**
     * Check if a user has access to a specific department
     */
    public boolean hasAccessToDepartment(User user, Department department) {
        // Admins have access to all departments
        if (user.isAdmin()) {
            return true;
        }

        LocalDateTime now = LocalDateTime.now();
        List<UserRole> userRoles = userRoleRepository.findActiveAssignmentsByUser(user, now);

        for (UserRole userRole : userRoles) {
            Department userDept = userRole.getDepartment();
            if (userDept != null) {
                // Direct access to the department
                if (userDept.equals(department)) {
                    return true;
                }

                // Managers have access to sub-departments
                if (userRole.getDynamicRole().getName().contains("Manager") &&
                    department.isChildOf(userDept)) {
                    return true;
                }
            }
        }

        return false;
    }

    /**
     * Get all permissions for a user
     */
    public Set<DynamicPermission> getUserPermissions(User user) {
        LocalDateTime now = LocalDateTime.now();
        List<UserRole> activeRoles = userRoleRepository.findActiveAssignmentsByUser(user, now);

        Set<Long> roleIds = activeRoles.stream()
                .map(ur -> ur.getDynamicRole().getId())
                .collect(Collectors.toSet());

        if (roleIds.isEmpty()) {
            return Set.of();
        }

        return dynamicPermissionRepository.findPermissionsByRoleIds(List.copyOf(roleIds));
    }

    /**
     * Get all active roles for a user
     */
    public List<UserRole> getUserActiveRoles(User user) {
        LocalDateTime now = LocalDateTime.now();
        return userRoleRepository.findActiveAssignmentsByUser(user, now);
    }

    /**
     * Check if user has any management role
     */
    public boolean isUserManager(User user) {
        return user.isManager();
    }

    /**
     * Check if user is admin
     */
    public boolean isUserAdmin(User user) {
        return user.isAdmin() || hasRoleByCode(user, "SYSTEM_ADMIN");
    }

    /**
     * Check if user has a specific role by code (using database query for performance)
     */
    public boolean hasRoleByCode(User user, String roleCode) {
        LocalDateTime now = LocalDateTime.now();
        return dynamicRoleRepository.existsUserRoleByCode(user.getId(), roleCode, now);
    }

    /**
     * Check if user has a specific role by code in their department context
     */
    public boolean hasRoleByCodeInDepartment(User user, String roleCode, Department department) {
        LocalDateTime now = LocalDateTime.now();
        return dynamicRoleRepository.existsUserOrDepartmentRoleByCode(
            user.getId(),
            department != null ? department.getId() : null,
            roleCode,
            now
        );
    }

    /**
     * Check if user can manage dynamic roles (admin-only operation)
     */
    public boolean canManageDynamicRoles(User user) {
        return hasRoleByCode(user, "SYSTEM_ADMIN");
    }

    /**
     * Check if user can manage dynamic permissions (admin-only operation)
     */
    public boolean canManageDynamicPermissions(User user) {
        return hasRoleByCode(user, "SYSTEM_ADMIN");
    }

    /**
     * Check if user can view roles and permissions
     */
    public boolean canViewRolesAndPermissions(User user) {
        return hasRoleByCode(user, "SYSTEM_ADMIN") ||
               hasRoleByCode(user, "DEPARTMENT_MANAGER") ||
               hasRoleByCode(user, "PROJECT_MANAGER");
    }

    /**
     * Check if user can assign roles to other users
     */
    public boolean canAssignRoles(User user) {
        return hasRoleByCode(user, "SYSTEM_ADMIN") ||
               hasRoleByCode(user, "DEPARTMENT_MANAGER") ||
               hasRoleByCode(user, "PROJECT_MANAGER");
    }

    /**
     * Check if user has global permission by name (wrapper method)
     */
    public boolean hasGlobalPermission(User user, String permissionName) {
        return hasPermission(user, permissionName);
    }

    /**
     * Get users that a manager can manage
     */
    public List<User> getManagedUsers(User manager) {
        if (!manager.isManager()) {
            return List.of();
        }

        Set<Department> managerDepts = manager.getDepartments();
        return managerDepts.stream()
                .flatMap(dept -> userRoleRepository.findActiveUserRolesByDepartmentId(dept.getId()).stream())
                .map(UserRole::getUser)
                .distinct()
                .filter(user -> canManageUser(manager, user))
                .collect(Collectors.toList());
    }

    // Backward compatibility methods for legacy Permission enum usage
    @Deprecated
    public boolean hasPermission(User user, Permission permission) {
        return hasPermission(user, permission.getDisplayName());
    }

    @Deprecated
    public boolean hasPermissionInDepartment(User user, Permission permission, Department department) {
        return hasPermissionInDepartment(user, permission.getDisplayName(), department);
    }
}
