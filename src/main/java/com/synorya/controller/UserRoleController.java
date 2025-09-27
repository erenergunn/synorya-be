package com.synorya.controller;

import com.synorya.model.*;
import com.synorya.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid; // javax.validation yerine jakarta.validation
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/user-roles")
@CrossOrigin(origins = "*", maxAge = 3600)
public class UserRoleController {

    @Autowired
    private UserRoleService userRoleService;

    @Autowired
    private AccessControlService accessControlService;

    @Autowired
    private UserService userService;

    @Autowired
    private DepartmentService departmentService;

    @GetMapping
    public ResponseEntity<List<UserRole>> getAllUserRoles(Authentication authentication) {
        User currentUser = getCurrentUser(authentication);

        if (!accessControlService.isUserManager(currentUser)) {
            return ResponseEntity.status(403).build();
        }

        if (accessControlService.isUserAdmin(currentUser)) {
            return ResponseEntity.ok(userRoleService.findAll());
        } else {
            // Managers can only see roles they can manage
            List<User> managedUsers = accessControlService.getManagedUsers(currentUser);
            List<UserRole> managedUserRoles = managedUsers.stream()
                    .flatMap(user -> userRoleService.findByUser(user).stream())
                    .toList();
            return ResponseEntity.ok(managedUserRoles);
        }
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<UserRole>> getUserRoles(@PathVariable Long userId, Authentication authentication) {
        User currentUser = getCurrentUser(authentication);
        Optional<User> targetUser = userService.findById(userId);

        if (targetUser.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        // Users can see their own roles, managers can see their managed users' roles
        if (!currentUser.getId().equals(userId) &&
            !accessControlService.canManageUser(currentUser, targetUser.get())) {
            return ResponseEntity.status(403).build();
        }

        return ResponseEntity.ok(userRoleService.findByUser(targetUser.get()));
    }

    @GetMapping("/department/{departmentId}")
    public ResponseEntity<List<UserRole>> getDepartmentUserRoles(@PathVariable Long departmentId,
                                                               Authentication authentication) {
        User currentUser = getCurrentUser(authentication);
        Optional<Department> department = departmentService.findById(departmentId);

        if (department.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        if (!accessControlService.hasAccessToDepartment(currentUser, department.get())) {
            return ResponseEntity.status(403).build();
        }

        return ResponseEntity.ok(userRoleService.findByDepartment(department.get()));
    }

    @PostMapping
    public ResponseEntity<?> assignUserRole(@Valid @RequestBody AssignUserRoleRequest request,
                                          Authentication authentication) {
        User currentUser = getCurrentUser(authentication);

        try {
            UserRole userRole = userRoleService.assignUserRole(
                request.getUserId(),
                request.getRoleId(),
                request.getAssignmentScope(),
                request.getDepartmentId(),
                null, // projectId - not used in this controller
                request.isInheritToSubDepartments(),
                request.getValidUntil(),
                request.getNotes(),
                currentUser
            );

            return ResponseEntity.ok(userRole);
        } catch (SecurityException e) {
            return ResponseEntity.status(403).body(e.getMessage());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateUserRole(@PathVariable Long id,
                                          @Valid @RequestBody UpdateUserRoleRequest request,
                                          Authentication authentication) {
        User currentUser = getCurrentUser(authentication);

        try {
            UserRole userRole = userRoleService.updateUserRole(
                id,
                request.getAssignmentScope(),
                request.getDepartmentId(),
                null, // projectId - not used in this controller
                request.isInheritToSubDepartments(),
                request.getValidUntil(),
                request.getNotes(),
                currentUser
            );

            return ResponseEntity.ok(userRole);
        } catch (SecurityException e) {
            return ResponseEntity.status(403).body(e.getMessage());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/{id}/deactivate")
    public ResponseEntity<?> deactivateUserRole(@PathVariable Long id, Authentication authentication) {
        User currentUser = getCurrentUser(authentication);

        try {
            userRoleService.deactivateUserRole(id, currentUser);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error deactivating role: " + e.getMessage());
        }
    }

    @PutMapping("/{id}/activate")
    public ResponseEntity<?> activateUserRole(@PathVariable Long id, Authentication authentication) {
        User currentUser = getCurrentUser(authentication);

        try {
            userRoleService.activateUserRole(id, currentUser);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error activating role: " + e.getMessage());
        }
    }

    @GetMapping("/permissions")
    public ResponseEntity<Object> getCurrentUserPermissions(Authentication authentication) {
        User currentUser = getCurrentUser(authentication);

        return ResponseEntity.ok(new Object() {
            public final List<UserRole> roles = userRoleService.findByUser(currentUser);
            public final java.util.Set<DynamicPermission> permissions = accessControlService.getUserPermissions(currentUser);
            public final boolean isAdmin = accessControlService.isUserAdmin(currentUser);
            public final boolean isManager = accessControlService.isUserManager(currentUser);
        });
    }

    private User getCurrentUser(Authentication authentication) {
        String username = authentication.getName();
        return userService.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    // Request DTOs - Updated for dynamic roles
    public static class AssignUserRoleRequest {
        private Long userId;
        private Long roleId;  // Changed from Role enum to roleId
        private Long departmentId;
        private UserRole.AssignmentScope assignmentScope = UserRole.AssignmentScope.GLOBAL;
        private boolean inheritToSubDepartments = false;
        private java.time.LocalDateTime validUntil;
        private String notes;

        public Long getUserId() { return userId; }
        public void setUserId(Long userId) { this.userId = userId; }

        public Long getRoleId() { return roleId; }
        public void setRoleId(Long roleId) { this.roleId = roleId; }

        public Long getDepartmentId() { return departmentId; }
        public void setDepartmentId(Long departmentId) { this.departmentId = departmentId; }

        public UserRole.AssignmentScope getAssignmentScope() { return assignmentScope; }
        public void setAssignmentScope(UserRole.AssignmentScope assignmentScope) { this.assignmentScope = assignmentScope; }

        public boolean isInheritToSubDepartments() { return inheritToSubDepartments; }
        public void setInheritToSubDepartments(boolean inheritToSubDepartments) { this.inheritToSubDepartments = inheritToSubDepartments; }

        public java.time.LocalDateTime getValidUntil() { return validUntil; }
        public void setValidUntil(java.time.LocalDateTime validUntil) { this.validUntil = validUntil; }

        public String getNotes() { return notes; }
        public void setNotes(String notes) { this.notes = notes; }
    }

    public static class UpdateUserRoleRequest {
        private Long roleId;  // Changed from Role enum to roleId
        private Long departmentId;
        private UserRole.AssignmentScope assignmentScope;
        private boolean inheritToSubDepartments = false;
        private java.time.LocalDateTime validUntil;
        private String notes;

        public Long getRoleId() { return roleId; }
        public void setRoleId(Long roleId) { this.roleId = roleId; }

        public Long getDepartmentId() { return departmentId; }
        public void setDepartmentId(Long departmentId) { this.departmentId = departmentId; }

        public UserRole.AssignmentScope getAssignmentScope() { return assignmentScope; }
        public void setAssignmentScope(UserRole.AssignmentScope assignmentScope) { this.assignmentScope = assignmentScope; }

        public boolean isInheritToSubDepartments() { return inheritToSubDepartments; }
        public void setInheritToSubDepartments(boolean inheritToSubDepartments) { this.inheritToSubDepartments = inheritToSubDepartments; }

        public java.time.LocalDateTime getValidUntil() { return validUntil; }
        public void setValidUntil(java.time.LocalDateTime validUntil) { this.validUntil = validUntil; }

        public String getNotes() { return notes; }
        public void setNotes(String notes) { this.notes = notes; }
    }
}
