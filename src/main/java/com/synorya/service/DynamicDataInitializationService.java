package com.synorya.service;

import com.synorya.model.*;
import com.synorya.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class DynamicDataInitializationService implements CommandLineRunner {

    @Autowired
    private DynamicPermissionRepository dynamicPermissionRepository;

    @Autowired
    private DynamicRoleRepository dynamicRoleRepository;

    @Autowired
    private DynamicRolePermissionRepository rolePermissionRepository;

    @Autowired
    private UserRoleRepository userRoleRepository; // Changed from UserRoleAssignmentRepository

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        initializeSystemPermissions();
        initializeSystemRoles();
        initializeDefaultAdmin();
    }

    private void initializeSystemPermissions() {
        // CRUD Permissions
        createPermissionIfNotExists("CREATE", "Create new entities", "CRUD", true);
        createPermissionIfNotExists("READ", "View and read data", "CRUD", true);
        createPermissionIfNotExists("UPDATE", "Modify existing data", "CRUD", true);
        createPermissionIfNotExists("DELETE", "Remove data", "CRUD", true);

        // Administrative Permissions
        createPermissionIfNotExists("ADMIN", "Full administrative access", "ADMINISTRATIVE", true);
        createPermissionIfNotExists("MANAGE_USERS", "Manage user accounts", "ADMINISTRATIVE", true);
        createPermissionIfNotExists("MANAGE_ROLES", "Create and modify roles", "ADMINISTRATIVE", true);
        createPermissionIfNotExists("MANAGE_PERMISSIONS", "Create and modify permissions", "ADMINISTRATIVE", true);
        createPermissionIfNotExists("MANAGE_ROLE_PERMISSIONS", "Assign permissions to roles", "ADMINISTRATIVE", true);
        createPermissionIfNotExists("VIEW_ROLES", "View roles and their details", "ADMINISTRATIVE", true);
        createPermissionIfNotExists("VIEW_PERMISSIONS", "View permissions and their details", "ADMINISTRATIVE", true);

        // Assignment Permissions
        createPermissionIfNotExists("ASSIGN_ROLES", "Assign roles to users", "ASSIGNMENT", true);
        createPermissionIfNotExists("VIEW_USER_ASSIGNMENTS", "View user role assignments", "ASSIGNMENT", true);
        createPermissionIfNotExists("VIEW_ROLE_ASSIGNMENTS", "View assignments for roles", "ASSIGNMENT", true);
        createPermissionIfNotExists("VIEW_DEPARTMENT_ASSIGNMENTS", "View department role assignments", "ASSIGNMENT", true);
        createPermissionIfNotExists("VIEW_PROJECT_ASSIGNMENTS", "View project role assignments", "ASSIGNMENT", true);

        // Department Permissions
        createPermissionIfNotExists("MANAGE_DEPARTMENTS", "Create and modify departments", "DEPARTMENT", true);
        createPermissionIfNotExists("MANAGE_DEPARTMENT_ROLES", "Assign roles within departments", "DEPARTMENT", true);
        createPermissionIfNotExists("VIEW_DEPARTMENT_DATA", "Access department-specific data", "DEPARTMENT", true);

        // Project Permissions
        createPermissionIfNotExists("MANAGE_PROJECTS", "Create and modify projects", "PROJECT", true);
        createPermissionIfNotExists("MANAGE_PROJECT_ROLES", "Assign roles within projects", "PROJECT", true);
        createPermissionIfNotExists("VIEW_PROJECT_DATA", "Access project-specific data", "PROJECT", true);

        // Reporting Permissions
        createPermissionIfNotExists("GENERATE_REPORTS", "Generate system reports", "REPORTING", true);
        createPermissionIfNotExists("VIEW_REPORTS", "View generated reports", "REPORTING", true);
        createPermissionIfNotExists("EXPORT_DATA", "Export system data", "REPORTING", true);

        // Delegation Permissions
        createPermissionIfNotExists("DELEGATE", "Delegate tasks and permissions", "DELEGATION", true);
        createPermissionIfNotExists("APPROVE", "Approve requests and changes", "DELEGATION", true);
        createPermissionIfNotExists("REVIEW", "Review and comment on items", "DELEGATION", true);
    }

    private void initializeSystemRoles() {
        // System Administrator Role
        DynamicRole adminRole = createRoleIfNotExists("SYSTEM_ADMIN", "System Administrator",
            "Full system administrator with all permissions",
            DynamicRole.RoleScopeType.GLOBAL, true);

        if (adminRole != null) {
            assignAllPermissionsToRole(adminRole);
        }

        // Department Manager Role
        DynamicRole deptManagerRole = createRoleIfNotExists("DEPARTMENT_MANAGER", "Department Manager",
            "Manager with department-level access and management capabilities",
            DynamicRole.RoleScopeType.DEPARTMENT, true);

        if (deptManagerRole != null) {
            String[] managerPermissions = {
                "CREATE", "READ", "UPDATE", "DELETE", "MANAGE_DEPARTMENT_ROLES",
                "VIEW_DEPARTMENT_DATA", "DELEGATE", "APPROVE", "REVIEW",
                "GENERATE_REPORTS", "VIEW_REPORTS", "VIEW_USER_ASSIGNMENTS"
            };
            assignPermissionsToRole(deptManagerRole, managerPermissions);
        }

        // Project Manager Role
        DynamicRole projManagerRole = createRoleIfNotExists("PROJECT_MANAGER", "Project Manager",
            "Manager with project-level access and management capabilities",
            DynamicRole.RoleScopeType.PROJECT, true);

        if (projManagerRole != null) {
            String[] projectManagerPermissions = {
                "CREATE", "READ", "UPDATE", "MANAGE_PROJECT_ROLES",
                "VIEW_PROJECT_DATA", "DELEGATE", "APPROVE", "REVIEW",
                "GENERATE_REPORTS", "VIEW_REPORTS"
            };
            assignPermissionsToRole(projManagerRole, projectManagerPermissions);
        }

        // Employee Role
        DynamicRole employeeRole = createRoleIfNotExists("EMPLOYEE", "Employee",
            "Standard employee with basic access to assigned tasks",
            DynamicRole.RoleScopeType.BOTH, true);

        if (employeeRole != null) {
            String[] employeePermissions = {
                "CREATE", "READ", "UPDATE", "VIEW_DEPARTMENT_DATA",
                "VIEW_PROJECT_DATA", "REVIEW"
            };
            assignPermissionsToRole(employeeRole, employeePermissions);
        }

        // External Partner Role
        DynamicRole externalRole = createRoleIfNotExists("EXTERNAL_PARTNER", "External Partner",
            "Limited access for external partners and contractors",
            DynamicRole.RoleScopeType.PROJECT, true);

        if (externalRole != null) {
            String[] externalPermissions = {"READ", "REVIEW"};
            assignPermissionsToRole(externalRole, externalPermissions);
        }

        // Auditor Role
        DynamicRole auditorRole = createRoleIfNotExists("AUDITOR", "Auditor",
            "Read-only access for auditing purposes",
            DynamicRole.RoleScopeType.GLOBAL, true);

        if (auditorRole != null) {
            String[] auditorPermissions = {
                "READ", "VIEW_REPORTS", "EXPORT_DATA", "VIEW_USER_ASSIGNMENTS",
                "VIEW_ROLE_ASSIGNMENTS", "VIEW_DEPARTMENT_ASSIGNMENTS", "VIEW_PROJECT_ASSIGNMENTS"
            };
            assignPermissionsToRole(auditorRole, auditorPermissions);
        }

        // Legal Reviewer Role (example of custom role)
        DynamicRole legalRole = createRoleIfNotExists("LEGAL_REVIEWER", "Legal Reviewer",
            "Legal team member with review and approval capabilities",
            DynamicRole.RoleScopeType.DEPARTMENT, false);

        if (legalRole != null) {
            String[] legalPermissions = {"READ", "REVIEW", "APPROVE", "VIEW_DEPARTMENT_DATA"};
            assignPermissionsToRole(legalRole, legalPermissions);
        }
    }

    private void initializeDefaultAdmin() {
        if (!userRepository.existsByUsername("sysadmin")) {
            User admin = new User();
            admin.setUsername("sysadmin");
            admin.setEmail("sysadmin@synorya.com");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setFirstName("System");
            admin.setLastName("Administrator");
            admin.setRole(Role.ADMIN); // Keep legacy role for compatibility
            admin.setEnabled(true);

            User savedAdmin = userRepository.save(admin);

            // Assign System Administrator role
            DynamicRole adminRole = dynamicRoleRepository.findByCodeAndIsActiveTrue("SYSTEM_ADMIN")
                    .orElse(null);

            if (adminRole != null) {
                UserRole assignment = new UserRole(savedAdmin, adminRole, UserRole.AssignmentScope.GLOBAL);
                assignment.setAssignedBy(savedAdmin);
                userRoleRepository.save(assignment);
            }
        }
    }

    private void createPermissionIfNotExists(String name, String description, String category, boolean isSystem) {
        if (!dynamicPermissionRepository.existsByNameAndIsActiveTrue(name)) {
            DynamicPermission permission = new DynamicPermission(name, description, category);
            permission.setSystemPermission(isSystem);
            dynamicPermissionRepository.save(permission);
        }
    }

    private DynamicRole createRoleIfNotExists(String code, String name, String description,
                                            DynamicRole.RoleScopeType scopeType, boolean isSystem) {
        if (!dynamicRoleRepository.existsByCodeAndIsActiveTrue(code)) {
            DynamicRole role = new DynamicRole(code, name, description, scopeType);
            role.setSystemRole(isSystem);
            return dynamicRoleRepository.save(role);
        }
        return dynamicRoleRepository.findByCodeAndIsActiveTrue(code).orElse(null);
    }

    private void assignAllPermissionsToRole(DynamicRole role) {
        dynamicPermissionRepository.findByIsActiveTrueOrderByCategory().forEach(permission -> {
            if (!rolePermissionRepository.existsByRoleAndPermissionAndIsActiveTrue(role, permission)) {
                DynamicRolePermission rolePermission = new DynamicRolePermission(role, permission);
                rolePermissionRepository.save(rolePermission);
            }
        });
    }

    private void assignPermissionsToRole(DynamicRole role, String[] permissionNames) {
        for (String permissionName : permissionNames) {
            DynamicPermission permission = dynamicPermissionRepository
                    .findByNameAndIsActiveTrue(permissionName).orElse(null);

            if (permission != null &&
                !rolePermissionRepository.existsByRoleAndPermissionAndIsActiveTrue(role, permission)) {
                DynamicRolePermission rolePermission = new DynamicRolePermission(role, permission);
                rolePermissionRepository.save(rolePermission);
            }
        }
    }
}
