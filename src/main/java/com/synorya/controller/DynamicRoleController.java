package com.synorya.controller;

import com.synorya.model.*;
import com.synorya.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/dynamic-roles")
@CrossOrigin(origins = "*", maxAge = 3600)
public class DynamicRoleController {

    @Autowired
    private DynamicRoleService dynamicRoleService;

    @Autowired
    private AccessControlService accessControlService; // Changed from DynamicAccessControlService

    @Autowired
    private UserService userService;

    @GetMapping
    public ResponseEntity<List<DynamicRole>> getAllRoles(Authentication authentication) {
        User currentUser = getCurrentUser(authentication);

        if (!accessControlService.canViewRolesAndPermissions(currentUser)) {
            return ResponseEntity.status(403).build();
        }

        return ResponseEntity.ok(dynamicRoleService.findAllActiveRoles());
    }

    @GetMapping("/{id}")
    public ResponseEntity<DynamicRole> getRoleById(@PathVariable Long id, Authentication authentication) {
        User currentUser = getCurrentUser(authentication);

        if (!accessControlService.canViewRolesAndPermissions(currentUser)) {
            return ResponseEntity.status(403).build();
        }

        Optional<DynamicRole> role = dynamicRoleService.findById(id);
        return role.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/scope/{scopeType}")
    public ResponseEntity<List<DynamicRole>> getRolesByScopeType(@PathVariable String scopeType,
                                                               Authentication authentication) {
        User currentUser = getCurrentUser(authentication);

        if (!accessControlService.canViewRolesAndPermissions(currentUser)) {
            return ResponseEntity.status(403).build();
        }

        try {
            DynamicRole.RoleScopeType scope = DynamicRole.RoleScopeType.valueOf(scopeType.toUpperCase());
            return ResponseEntity.ok(dynamicRoleService.findRolesByScopeType(scope));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping
    public ResponseEntity<?> createRole(@Valid @RequestBody CreateRoleRequest request,
                                      Authentication authentication) {
        User currentUser = getCurrentUser(authentication);

        // Only admins can create dynamic roles
        if (!accessControlService.canManageDynamicRoles(currentUser)) {
            return ResponseEntity.status(403).body("Only administrators can create dynamic roles");
        }

        try {
            DynamicRole role = dynamicRoleService.createRole(
                request.getCode(),
                request.getName(),
                request.getDescription(),
                request.getScopeType(),
                currentUser
            );
            return ResponseEntity.ok(role);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateRole(@PathVariable Long id,
                                      @Valid @RequestBody UpdateRoleRequest request,
                                      Authentication authentication) {
        User currentUser = getCurrentUser(authentication);

        // Only admins can update dynamic roles
        if (!accessControlService.canManageDynamicRoles(currentUser)) {
            return ResponseEntity.status(403).body("Only administrators can update dynamic roles");
        }

        try {
            DynamicRole role = dynamicRoleService.updateRole(
                id,
                request.getCode(),
                request.getName(),
                request.getDescription(),
                request.getScopeType(),
                currentUser
            );
            return ResponseEntity.ok(role);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deactivateRole(@PathVariable Long id, Authentication authentication) {
        User currentUser = getCurrentUser(authentication);

        try {
            dynamicRoleService.deactivateRole(id, currentUser);
            return ResponseEntity.ok().build();
        } catch (SecurityException e) {
            return ResponseEntity.status(403).body(e.getMessage());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/{roleId}/permissions/{permissionId}")
    public ResponseEntity<?> addPermissionToRole(@PathVariable Long roleId,
                                                @PathVariable Long permissionId,
                                                Authentication authentication) {
        User currentUser = getCurrentUser(authentication);

        try {
            dynamicRoleService.addPermissionToRole(roleId, permissionId, currentUser);
            return ResponseEntity.ok().build();
        } catch (SecurityException e) {
            return ResponseEntity.status(403).body(e.getMessage());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/{roleId}/permissions/{permissionId}")
    public ResponseEntity<?> removePermissionFromRole(@PathVariable Long roleId,
                                                     @PathVariable Long permissionId,
                                                     Authentication authentication) {
        User currentUser = getCurrentUser(authentication);

        try {
            dynamicRoleService.removePermissionFromRole(roleId, permissionId, currentUser);
            return ResponseEntity.ok().build();
        } catch (SecurityException e) {
            return ResponseEntity.status(403).body(e.getMessage());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/{id}/permissions")
    public ResponseEntity<List<DynamicPermission>> getRolePermissions(@PathVariable Long id,
                                                                     Authentication authentication) {
        User currentUser = getCurrentUser(authentication);

        if (!accessControlService.canViewRolesAndPermissions(currentUser)) {
            return ResponseEntity.status(403).build();
        }

        return ResponseEntity.ok(dynamicRoleService.getRolePermissions(id));
    }

    @GetMapping("/{id}/users")
    public ResponseEntity<List<User>> getRoleUsers(@PathVariable Long id, Authentication authentication) {
        User currentUser = getCurrentUser(authentication);

        if (!accessControlService.canViewRolesAndPermissions(currentUser)) {
            return ResponseEntity.status(403).build();
        }

        return ResponseEntity.ok(dynamicRoleService.getRoleUsers(id));
    }

    @GetMapping("/search")
    public ResponseEntity<List<DynamicRole>> searchRoles(@RequestParam String name,
                                                        Authentication authentication) {
        User currentUser = getCurrentUser(authentication);

        if (!accessControlService.canViewRolesAndPermissions(currentUser)) {
            return ResponseEntity.status(403).build();
        }

        return ResponseEntity.ok(dynamicRoleService.searchRolesByName(name));
    }

    private User getCurrentUser(Authentication authentication) {
        String username = authentication.getName();
        return userService.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    // DTOs
    public static class CreateRoleRequest {
        private String code;
        private String name;
        private String description;
        private DynamicRole.RoleScopeType scopeType;

        public String getCode() { return code; }
        public void setCode(String code) { this.code = code; }

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }

        public DynamicRole.RoleScopeType getScopeType() { return scopeType; }
        public void setScopeType(DynamicRole.RoleScopeType scopeType) { this.scopeType = scopeType; }
    }

    public static class UpdateRoleRequest {
        private String code;
        private String name;
        private String description;
        private DynamicRole.RoleScopeType scopeType;

        public String getCode() { return code; }
        public void setCode(String code) { this.code = code; }

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }

        public DynamicRole.RoleScopeType getScopeType() { return scopeType; }
        public void setScopeType(DynamicRole.RoleScopeType scopeType) { this.scopeType = scopeType; }
    }
}
