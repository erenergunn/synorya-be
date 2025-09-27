package com.synorya.dto;

import com.synorya.model.Role;
import java.util.List;

public class JwtResponse {
    private String token;
    private String type = "Bearer";
    private Long id;
    private String username;
    private String email;
    private String firstName;
    private String lastName;
    private Role role;
    private List<UserDynamicRoleInfo> dynamicRoles;

    // Constructors
    public JwtResponse() {}

    public JwtResponse(String accessToken, Long id, String username, String email, String firstName, String lastName, Role role, List<UserDynamicRoleInfo> dynamicRoles) {
        this.token = accessToken;
        this.id = id;
        this.username = username;
        this.email = email;
        this.firstName = firstName;
        this.lastName = lastName;
        this.role = role;
        this.dynamicRoles = dynamicRoles;
    }

    // Getters and Setters
    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public List<UserDynamicRoleInfo> getDynamicRoles() {
        return dynamicRoles;
    }

    public void setDynamicRoles(List<UserDynamicRoleInfo> dynamicRoles) {
        this.dynamicRoles = dynamicRoles;
    }

    // Inner class for dynamic role information
    public static class UserDynamicRoleInfo {
        private Long roleId;
        private String roleName;
        private String roleCode;
        private String scope; // GLOBAL, DEPARTMENT, PROJECT, BOTH
        private String departmentName;
        private String projectName;
        private boolean isActive;

        public UserDynamicRoleInfo(Long roleId, String roleName, String roleCode, String scope,
                                  String departmentName, String projectName, boolean isActive) {
            this.roleId = roleId;
            this.roleName = roleName;
            this.roleCode = roleCode;
            this.scope = scope;
            this.departmentName = departmentName;
            this.projectName = projectName;
            this.isActive = isActive;
        }

        // Getters and setters
        public Long getRoleId() { return roleId; }
        public void setRoleId(Long roleId) { this.roleId = roleId; }

        public String getRoleName() { return roleName; }
        public void setRoleName(String roleName) { this.roleName = roleName; }

        public String getRoleCode() { return roleCode; }
        public void setRoleCode(String roleCode) { this.roleCode = roleCode; }

        public String getScope() { return scope; }
        public void setScope(String scope) { this.scope = scope; }

        public String getDepartmentName() { return departmentName; }
        public void setDepartmentName(String departmentName) { this.departmentName = departmentName; }

        public String getProjectName() { return projectName; }
        public void setProjectName(String projectName) { this.projectName = projectName; }

        public boolean isActive() { return isActive; }
        public void setActive(boolean active) { isActive = active; }
    }
}
