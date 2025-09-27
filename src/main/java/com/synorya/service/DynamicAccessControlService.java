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
public class DynamicAccessControlService {

    @Autowired
    private UserRoleRepository userRoleRepository;

    @Autowired
    private DynamicPermissionRepository dynamicPermissionRepository;

    @Autowired
    private DynamicRolePermissionRepository rolePermissionRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    /**
     * Core permission check: "Does user X have permission Y for entity Z?"
     * This is the main method for contextual permission checking
     */
    public boolean hasPermission(User user, String permissionName, PermissionContext context) {
        // Get the permission by name
        DynamicPermission permission = dynamicPermissionRepository.findByNameAndIsActiveTrue(permissionName)
                .orElse(null);

        if (permission == null) {
            return false;
        }

        LocalDateTime now = LocalDateTime.now();

        // Get all active role assignments for the user
        List<UserRole> activeAssignments = userRoleRepository.findActiveAssignmentsByUser(user, now);

        // Check each assignment to see if it grants the required permission in the given context
        for (UserRole assignment : activeAssignments) {
            if (isAssignmentValidForContext(assignment, context) &&
                roleHasPermission(assignment.getDynamicRole(), permission)) {
                return true;
            }
        }

        // Check inherited permissions from parent departments
        if (context.getDepartment() != null) {
            return checkInheritedDepartmentPermissions(user, permission, context);
        }

        return false;
    }

    /**
     * Simplified permission check for global permissions
     */
    public boolean hasGlobalPermission(User user, String permissionName) {
        return hasPermission(user, permissionName, PermissionContext.global());
    }

    /**
     * Check permission in department context
     */
    public boolean hasPermissionInDepartment(User user, String permissionName, Department department) {
        return hasPermission(user, permissionName, PermissionContext.forDepartment(department));
    }

    /**
     * Check permission in project context
     */
    public boolean hasPermissionInProject(User user, String permissionName, Project project) {
        return hasPermission(user, permissionName, PermissionContext.forProject(project));
    }

    /**
     * Check permission in both department and project context
     */
    public boolean hasPermissionInContext(User user, String permissionName, Department department, Project project) {
        return hasPermission(user, permissionName, PermissionContext.forBoth(department, project));
    }

    /**
     * Get all permissions for a user in a given context
     */
    public Set<DynamicPermission> getUserPermissions(User user, PermissionContext context) {
        LocalDateTime now = LocalDateTime.now();
        List<UserRole> activeAssignments = userRoleRepository.findActiveAssignmentsByUser(user, now);

        Set<Long> roleIds = activeAssignments.stream()
                .filter(assignment -> isAssignmentValidForContext(assignment, context))
                .map(assignment -> assignment.getDynamicRole().getId())
                .collect(Collectors.toSet());

        if (roleIds.isEmpty()) {
            return Set.of();
        }

        return dynamicPermissionRepository.findPermissionsByRoleIds(List.copyOf(roleIds));
    }

    /**
     * Get all active roles for a user
     */
    public List<DynamicRole> getUserRoles(User user) {
        LocalDateTime now = LocalDateTime.now();
        return userRoleRepository.findActiveAssignmentsByUser(user, now)
                .stream()
                .map(UserRole::getDynamicRole)
                .distinct()
                .collect(Collectors.toList());
    }

    /**
     * Get user roles in a specific context
     */
    public List<DynamicRole> getUserRolesInContext(User user, PermissionContext context) {
        LocalDateTime now = LocalDateTime.now();
        return userRoleRepository.findActiveAssignmentsByUser(user, now)
                .stream()
                .filter(assignment -> isAssignmentValidForContext(assignment, context))
                .map(UserRole::getDynamicRole)
                .distinct()
                .collect(Collectors.toList());
    }

    /**
     * Check if a user can manage another user (for delegation)
     */
    public boolean canManageUser(User manager, User targetUser, PermissionContext context) {
        // Check if manager has DELEGATE permission in the context
        if (!hasPermission(manager, "DELEGATE", context)) {
            return false;
        }

        // Additional business logic can be added here
        // For example, checking organizational hierarchy, etc.

        return true;
    }

    /**
     * Check if user has administrative privileges
     */
    public boolean isUserAdmin(User user) {
        return hasGlobalPermission(user, "ADMIN");
    }

    /**
     * Check if user has management privileges in any context
     */
    public boolean isUserManager(User user) {
        return hasGlobalPermission(user, "MANAGE") ||
               hasGlobalPermission(user, "DELEGATE");
    }

    /**
     * Get users that a manager can manage
     */
    public List<User> getManagedUsers(User manager) {
        if (!isUserManager(manager)) {
            return List.of();
        }

        Set<Department> managerDepts = manager.getDepartments();
        return managerDepts.stream()
                .flatMap(dept -> userRoleRepository.findActiveUserRolesByDepartmentId(dept.getId()).stream())
                .map(UserRole::getUser)
                .distinct()
                .filter(user -> canManageUser(manager, user, PermissionContext.global()))
                .collect(Collectors.toList());
    }

    private boolean isAssignmentValidForContext(UserRole assignment, PermissionContext context) {
        if (!assignment.isValidAssignment()) {
            return false;
        }

        return assignment.isContextuallyValid(context.getDepartment(), context.getProject());
    }

    private boolean roleHasPermission(DynamicRole role, DynamicPermission permission) {
        return rolePermissionRepository.existsByRoleAndPermissionAndIsActiveTrue(role, permission);
    }

    private boolean checkInheritedDepartmentPermissions(User user, DynamicPermission permission, PermissionContext context) {
        Department department = context.getDepartment();
        if (department == null) {
            return false;
        }

        // Check parent departments for inherited permissions
        Department currentDept = department.getParentDepartment();
        while (currentDept != null) {
            LocalDateTime now = LocalDateTime.now();
            List<UserRole> inheritedAssignments = userRoleRepository
                    .findDepartmentAssignmentsByUser(user, currentDept, now)
                    .stream()
                    .filter(UserRole::isInheritToSubDepartments)
                    .collect(Collectors.toList());

            for (UserRole assignment : inheritedAssignments) {
                if (roleHasPermission(assignment.getDynamicRole(), permission)) {
                    return true;
                }
            }
            currentDept = currentDept.getParentDepartment();
        }

        return false;
    }

    /**
     * Context class for permission checking
     */
    public static class PermissionContext {
        private Department department;
        private Project project;

        private PermissionContext(Department department, Project project) {
            this.department = department;
            this.project = project;
        }

        public static PermissionContext global() {
            return new PermissionContext(null, null);
        }

        public static PermissionContext forDepartment(Department department) {
            return new PermissionContext(department, null);
        }

        public static PermissionContext forProject(Project project) {
            return new PermissionContext(null, project);
        }

        public static PermissionContext forBoth(Department department, Project project) {
            return new PermissionContext(department, project);
        }

        public Department getDepartment() {
            return department;
        }

        public Project getProject() {
            return project;
        }
    }
}

