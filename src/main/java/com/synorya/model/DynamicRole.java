package com.synorya.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "dynamic_roles")
@EntityListeners(AuditingEntityListener.class)
public class DynamicRole {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(max = 50)
    @Column(unique = true)
    private String code; // Unique code for role identification

    @NotBlank
    @Size(max = 100)
    @Column(unique = true)
    private String name;

    @Size(max = 500)
    private String description;

    @Column(name = "is_system_role")
    private boolean isSystemRole = false; // True for predefined roles like Admin

    @Column(name = "is_active")
    private boolean isActive = true;

    @Enumerated(EnumType.STRING)
    @Column(name = "scope_type")
    private RoleScopeType scopeType = RoleScopeType.GLOBAL;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private User createdBy;

    @OneToMany(mappedBy = "role", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Set<DynamicRolePermission> rolePermissions = new HashSet<>();

    @OneToMany(mappedBy = "dynamicRole", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Set<UserRole> userAssignments = new HashSet<>();

    // Constructors
    public DynamicRole() {}

    public DynamicRole(String code, String name, String description, RoleScopeType scopeType) {
        this.code = code;
        this.name = name;
        this.description = description;
        this.scopeType = scopeType;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isSystemRole() {
        return isSystemRole;
    }

    public void setSystemRole(boolean systemRole) {
        isSystemRole = systemRole;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public RoleScopeType getScopeType() {
        return scopeType;
    }

    public void setScopeType(RoleScopeType scopeType) {
        this.scopeType = scopeType;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public User getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(User createdBy) {
        this.createdBy = createdBy;
    }

    public Set<DynamicRolePermission> getRolePermissions() {
        return rolePermissions;
    }

    public void setRolePermissions(Set<DynamicRolePermission> rolePermissions) {
        this.rolePermissions = rolePermissions;
    }

    public Set<UserRole> getUserAssignments() {
        return userAssignments;
    }

    public void setUserAssignments(Set<UserRole> userAssignments) {
        this.userAssignments = userAssignments;
    }

    public enum RoleScopeType {
        GLOBAL,      // Role can be assigned globally
        DEPARTMENT,  // Role is scoped to departments
        PROJECT,     // Role is scoped to projects
        BOTH         // Role can be scoped to both departments and projects
    }
}
