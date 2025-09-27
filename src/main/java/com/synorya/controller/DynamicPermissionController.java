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
@RequestMapping("/api/dynamic-permissions")
@CrossOrigin(origins = "*", maxAge = 3600)
public class DynamicPermissionController {

    @Autowired
    private DynamicPermissionService dynamicPermissionService;

    @Autowired
    private DynamicAccessControlService accessControlService;

    @Autowired
    private UserService userService;

    @GetMapping
    public ResponseEntity<List<DynamicPermission>> getAllPermissions(Authentication authentication) {
        User currentUser = getCurrentUser(authentication);

        if (!accessControlService.hasGlobalPermission(currentUser, "VIEW_PERMISSIONS")) {
            return ResponseEntity.status(403).build();
        }

        return ResponseEntity.ok(dynamicPermissionService.findAllActivePermissions());
    }

    @GetMapping("/{id}")
    public ResponseEntity<DynamicPermission> getPermissionById(@PathVariable Long id, Authentication authentication) {
        User currentUser = getCurrentUser(authentication);

        if (!accessControlService.hasGlobalPermission(currentUser, "VIEW_PERMISSIONS")) {
            return ResponseEntity.status(403).build();
        }

        Optional<DynamicPermission> permission = dynamicPermissionService.findById(id);
        return permission.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/categories")
    public ResponseEntity<List<String>> getAllCategories(Authentication authentication) {
        User currentUser = getCurrentUser(authentication);

        if (!accessControlService.hasGlobalPermission(currentUser, "VIEW_PERMISSIONS")) {
            return ResponseEntity.status(403).build();
        }

        return ResponseEntity.ok(dynamicPermissionService.getAllCategories());
    }

    @GetMapping("/category/{category}")
    public ResponseEntity<List<DynamicPermission>> getPermissionsByCategory(@PathVariable String category,
                                                                           Authentication authentication) {
        User currentUser = getCurrentUser(authentication);

        if (!accessControlService.hasGlobalPermission(currentUser, "VIEW_PERMISSIONS")) {
            return ResponseEntity.status(403).build();
        }

        return ResponseEntity.ok(dynamicPermissionService.findByCategory(category));
    }

    @PostMapping
    public ResponseEntity<?> createPermission(@Valid @RequestBody CreatePermissionRequest request,
                                            Authentication authentication) {
        User currentUser = getCurrentUser(authentication);

        try {
            DynamicPermission permission = dynamicPermissionService.createPermission(
                request.getName(),
                request.getDescription(),
                request.getCategory(),
                currentUser
            );
            return ResponseEntity.ok(permission);
        } catch (SecurityException e) {
            return ResponseEntity.status(403).body(e.getMessage());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updatePermission(@PathVariable Long id,
                                            @Valid @RequestBody UpdatePermissionRequest request,
                                            Authentication authentication) {
        User currentUser = getCurrentUser(authentication);

        try {
            DynamicPermission permission = dynamicPermissionService.updatePermission(
                id,
                request.getName(),
                request.getDescription(),
                request.getCategory(),
                currentUser
            );
            return ResponseEntity.ok(permission);
        } catch (SecurityException e) {
            return ResponseEntity.status(403).body(e.getMessage());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deactivatePermission(@PathVariable Long id, Authentication authentication) {
        User currentUser = getCurrentUser(authentication);

        try {
            dynamicPermissionService.deactivatePermission(id, currentUser);
            return ResponseEntity.ok().build();
        } catch (SecurityException e) {
            return ResponseEntity.status(403).body(e.getMessage());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/{id}/roles")
    public ResponseEntity<List<DynamicRole>> getPermissionRoles(@PathVariable Long id,
                                                              Authentication authentication) {
        User currentUser = getCurrentUser(authentication);

        if (!accessControlService.hasGlobalPermission(currentUser, "VIEW_PERMISSIONS")) {
            return ResponseEntity.status(403).build();
        }

        return ResponseEntity.ok(dynamicPermissionService.getPermissionRoles(id));
    }

    @GetMapping("/search")
    public ResponseEntity<List<DynamicPermission>> searchPermissions(@RequestParam String name,
                                                                    Authentication authentication) {
        User currentUser = getCurrentUser(authentication);

        if (!accessControlService.hasGlobalPermission(currentUser, "VIEW_PERMISSIONS")) {
            return ResponseEntity.status(403).build();
        }

        return ResponseEntity.ok(dynamicPermissionService.searchPermissionsByName(name));
    }

    private User getCurrentUser(Authentication authentication) {
        String username = authentication.getName();
        return userService.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    // DTOs
    public static class CreatePermissionRequest {
        private String name;
        private String description;
        private String category;

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }

        public String getCategory() { return category; }
        public void setCategory(String category) { this.category = category; }
    }

    public static class UpdatePermissionRequest {
        private String name;
        private String description;
        private String category;

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }

        public String getCategory() { return category; }
        public void setCategory(String category) { this.category = category; }
    }
}
