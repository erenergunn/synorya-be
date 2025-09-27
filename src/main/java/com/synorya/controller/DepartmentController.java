package com.synorya.controller;

import com.synorya.model.Department;
import com.synorya.model.User;
import com.synorya.service.AccessControlService;
import com.synorya.service.DepartmentService;
import com.synorya.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/departments")
@CrossOrigin(origins = "*", maxAge = 3600)
public class DepartmentController {

    @Autowired
    private DepartmentService departmentService;

    @Autowired
    private AccessControlService accessControlService;

    @Autowired
    private UserService userService;

    @GetMapping
    public ResponseEntity<List<Department>> getAllDepartments(Authentication authentication) {
        User currentUser = getCurrentUser(authentication);

        if (accessControlService.isUserAdmin(currentUser)) {
            return ResponseEntity.ok(departmentService.findAll());
        } else {
            // Non-admin users can only see departments they have access to
            return ResponseEntity.ok(List.copyOf(currentUser.getDepartments()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<Department> getDepartmentById(@PathVariable Long id, Authentication authentication) {
        User currentUser = getCurrentUser(authentication);
        Optional<Department> department = departmentService.findById(id);

        if (department.isPresent()) {
            if (accessControlService.isUserAdmin(currentUser) ||
                accessControlService.hasAccessToDepartment(currentUser, department.get())) {
                return ResponseEntity.ok(department.get());
            } else {
                return ResponseEntity.status(403).build();
            }
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/root")
    public ResponseEntity<List<Department>> getRootDepartments(Authentication authentication) {
        User currentUser = getCurrentUser(authentication);

        if (!accessControlService.isUserAdmin(currentUser)) {
            return ResponseEntity.status(403).build();
        }

        return ResponseEntity.ok(departmentService.findRootDepartments());
    }

    @GetMapping("/{id}/subdepartments")
    public ResponseEntity<List<Department>> getSubDepartments(@PathVariable Long id, Authentication authentication) {
        User currentUser = getCurrentUser(authentication);
        Optional<Department> parentDepartment = departmentService.findById(id);

        if (parentDepartment.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        if (!accessControlService.hasAccessToDepartment(currentUser, parentDepartment.get())) {
            return ResponseEntity.status(403).build();
        }

        return ResponseEntity.ok(departmentService.findSubDepartments(parentDepartment.get()));
    }

    @PostMapping
    public ResponseEntity<?> createDepartment(@Valid @RequestBody CreateDepartmentRequest request,
                                            Authentication authentication) {
        User currentUser = getCurrentUser(authentication);

        if (!accessControlService.isUserAdmin(currentUser)) {
            return ResponseEntity.status(403).body("Only administrators can create departments");
        }

        try {
            Department parentDepartment = null;
            if (request.getParentDepartmentId() != null) {
                Optional<Department> parent = departmentService.findById(request.getParentDepartmentId());
                if (parent.isEmpty()) {
                    return ResponseEntity.badRequest().body("Parent department not found");
                }
                parentDepartment = parent.get();
            }

            if (departmentService.departmentExists(request.getName())) {
                return ResponseEntity.badRequest().body("Department with this name already exists");
            }

            Department department = departmentService.createDepartment(
                request.getName(),
                request.getDescription(),
                parentDepartment
            );

            return ResponseEntity.ok(department);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error creating department: " + e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateDepartment(@PathVariable Long id,
                                            @Valid @RequestBody CreateDepartmentRequest request,
                                            Authentication authentication) {
        User currentUser = getCurrentUser(authentication);

        if (!accessControlService.isUserAdmin(currentUser)) {
            return ResponseEntity.status(403).body("Only administrators can update departments");
        }

        try {
            Department parentDepartment = null;
            if (request.getParentDepartmentId() != null) {
                Optional<Department> parent = departmentService.findById(request.getParentDepartmentId());
                if (parent.isEmpty()) {
                    return ResponseEntity.badRequest().body("Parent department not found");
                }
                parentDepartment = parent.get();

                // Validate parent-child relationship
                Optional<Department> currentDept = departmentService.findById(id);
                if (currentDept.isPresent() &&
                    !departmentService.isValidParentChild(parentDepartment, currentDept.get())) {
                    return ResponseEntity.badRequest().body("Invalid parent-child relationship");
                }
            }

            Department department = departmentService.updateDepartment(
                id,
                request.getName(),
                request.getDescription(),
                parentDepartment
            );

            return ResponseEntity.ok(department);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error updating department: " + e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteDepartment(@PathVariable Long id, Authentication authentication) {
        User currentUser = getCurrentUser(authentication);

        if (!accessControlService.isUserAdmin(currentUser)) {
            return ResponseEntity.status(403).body("Only administrators can delete departments");
        }

        try {
            departmentService.deleteDepartment(id);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error deleting department: " + e.getMessage());
        }
    }

    @GetMapping("/search")
    public ResponseEntity<List<Department>> searchDepartments(@RequestParam String name,
                                                            Authentication authentication) {
        User currentUser = getCurrentUser(authentication);

        if (!accessControlService.isUserAdmin(currentUser)) {
            return ResponseEntity.status(403).build();
        }

        return ResponseEntity.ok(departmentService.findByNameContaining(name));
    }

    private User getCurrentUser(Authentication authentication) {
        String username = authentication.getName();
        return userService.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    // Inner class for request body
    public static class CreateDepartmentRequest {
        private String name;
        private String description;
        private Long parentDepartmentId;

        // Getters and setters
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }

        public Long getParentDepartmentId() { return parentDepartmentId; }
        public void setParentDepartmentId(Long parentDepartmentId) { this.parentDepartmentId = parentDepartmentId; }
    }
}
