package com.synorya.dto;

import com.synorya.model.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

public class DynamicAccessSummaryDTO {
    private Long userId;
    private String username;
    private String fullName;
    private List<RoleAssignmentDTO> roleAssignments;
    private Set<String> globalPermissions;
    private boolean isSystemAdmin;
    private LocalDateTime lastUpdated;

    // Constructors
    public DynamicAccessSummaryDTO() {}

    // Getters and Setters
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public List<RoleAssignmentDTO> getRoleAssignments() { return roleAssignments; }
    public void setRoleAssignments(List<RoleAssignmentDTO> roleAssignments) { this.roleAssignments = roleAssignments; }

    public Set<String> getGlobalPermissions() { return globalPermissions; }
    public void setGlobalPermissions(Set<String> globalPermissions) { this.globalPermissions = globalPermissions; }

    public boolean isSystemAdmin() { return isSystemAdmin; }
    public void setSystemAdmin(boolean systemAdmin) { isSystemAdmin = systemAdmin; }

    public LocalDateTime getLastUpdated() { return lastUpdated; }
    public void setLastUpdated(LocalDateTime lastUpdated) { this.lastUpdated = lastUpdated; }

    public static class RoleAssignmentDTO {
        private String roleName;
        private String roleDescription;
        private UserRole.AssignmentScope scope; // Changed from UserRoleAssignment to UserRole
        private String departmentName;
        private String projectName;
        private boolean inheritToSubDepartments;
        private LocalDateTime validUntil;
        private List<String> permissions;

        // Constructors
        public RoleAssignmentDTO() {}

        // Getters and Setters
        public String getRoleName() { return roleName; }
        public void setRoleName(String roleName) { this.roleName = roleName; }

        public String getRoleDescription() { return roleDescription; }
        public void setRoleDescription(String roleDescription) { this.roleDescription = roleDescription; }

        public UserRole.AssignmentScope getScope() { return scope; }
        public void setScope(UserRole.AssignmentScope scope) { this.scope = scope; }

        public String getDepartmentName() { return departmentName; }
        public void setDepartmentName(String departmentName) { this.departmentName = departmentName; }

        public String getProjectName() { return projectName; }
        public void setProjectName(String projectName) { this.projectName = projectName; }

        public boolean isInheritToSubDepartments() { return inheritToSubDepartments; }
        public void setInheritToSubDepartments(boolean inheritToSubDepartments) { this.inheritToSubDepartments = inheritToSubDepartments; }

        public LocalDateTime getValidUntil() { return validUntil; }
        public void setValidUntil(LocalDateTime validUntil) { this.validUntil = validUntil; }

        public List<String> getPermissions() { return permissions; }
        public void setPermissions(List<String> permissions) { this.permissions = permissions; }
    }
}
