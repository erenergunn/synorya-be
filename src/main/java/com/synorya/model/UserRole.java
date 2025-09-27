package com.synorya.model;

import jakarta.persistence.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Table(name = "user_roles",
       uniqueConstraints = {
           @UniqueConstraint(columnNames = {"user_id", "dynamic_role_id", "department_id"})
       })
@EntityListeners(AuditingEntityListener.class)
public class UserRole {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "dynamic_role_id", nullable = false)
    private DynamicRole dynamicRole;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id")
    private Department department;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id")
    private Project project;

    @Enumerated(EnumType.STRING)
    @Column(name = "assignment_scope")
    private AssignmentScope assignmentScope = AssignmentScope.GLOBAL;

    @Column(name = "inherit_to_sub_departments")
    private boolean inheritToSubDepartments = false;

    @Column(name = "is_active")
    private boolean isActive = true;

    @Column(name = "valid_from")
    private LocalDateTime validFrom = LocalDateTime.now();

    @Column(name = "valid_until")
    private LocalDateTime validUntil;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_by")
    private User assignedBy;

    @Column(name = "assignment_notes")
    private String assignmentNotes;

    // Constructors
    public UserRole() {}

    public UserRole(User user, DynamicRole dynamicRole, Department department) {
        this.user = user;
        this.dynamicRole = dynamicRole;
        this.department = department;
    }

    public UserRole(User user, DynamicRole dynamicRole, AssignmentScope scope) {
        this.user = user;
        this.dynamicRole = dynamicRole;
        this.assignmentScope = scope;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public DynamicRole getDynamicRole() {
        return dynamicRole;
    }

    public void setDynamicRole(DynamicRole dynamicRole) {
        this.dynamicRole = dynamicRole;
    }

    public Department getDepartment() {
        return department;
    }

    public void setDepartment(Department department) {
        this.department = department;
    }

    public Project getProject() {
        return project;
    }

    public void setProject(Project project) {
        this.project = project;
    }

    public AssignmentScope getAssignmentScope() {
        return assignmentScope;
    }

    public void setAssignmentScope(AssignmentScope assignmentScope) {
        this.assignmentScope = assignmentScope;
    }

    public boolean isInheritToSubDepartments() {
        return inheritToSubDepartments;
    }

    public void setInheritToSubDepartments(boolean inheritToSubDepartments) {
        this.inheritToSubDepartments = inheritToSubDepartments;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public LocalDateTime getValidFrom() {
        return validFrom;
    }

    public void setValidFrom(LocalDateTime validFrom) {
        this.validFrom = validFrom;
    }

    public LocalDateTime getValidUntil() {
        return validUntil;
    }

    public void setValidUntil(LocalDateTime validUntil) {
        this.validUntil = validUntil;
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

    public User getAssignedBy() {
        return assignedBy;
    }

    public void setAssignedBy(User assignedBy) {
        this.assignedBy = assignedBy;
    }

    public String getAssignmentNotes() {
        return assignmentNotes;
    }

    public void setAssignmentNotes(String assignmentNotes) {
        this.assignmentNotes = assignmentNotes;
    }

    // Helper methods
    public boolean isValidAssignment() {
        LocalDateTime now = LocalDateTime.now();
        return isActive &&
               (validFrom == null || validFrom.isBefore(now) || validFrom.isEqual(now)) &&
               (validUntil == null || validUntil.isAfter(now));
    }

    public boolean isContextuallyValid(Department contextDepartment, Project contextProject) {
        if (!isValidAssignment()) {
            return false;
        }

        switch (assignmentScope) {
            case GLOBAL:
                return true;
            case DEPARTMENT:
                if (contextDepartment == null) return false;
                if (department != null && department.equals(contextDepartment)) return true;
                if (inheritToSubDepartments && department != null) {
                    return contextDepartment.isChildOf(department);
                }
                return false;
            case PROJECT:
                return contextProject != null && project != null && project.equals(contextProject);
            case BOTH:
                boolean deptValid = contextDepartment != null && department != null &&
                                  (department.equals(contextDepartment) ||
                                   (inheritToSubDepartments && contextDepartment.isChildOf(department)));
                boolean projValid = contextProject != null && project != null && project.equals(contextProject);
                return deptValid || projValid;
            default:
                return false;
        }
    }

    // Backward compatibility method
    @Deprecated
    public Role getLegacyRole() {
        if (dynamicRole == null) return Role.USER;

        String roleName = dynamicRole.getName();
        switch (roleName) {
            case "System Administrator":
                return Role.ADMIN;
            case "Department Manager":
            case "Project Manager":
                return Role.PROJECT_MANAGER;
            default:
                return Role.USER;
        }
    }

    public enum AssignmentScope {
        GLOBAL,      // Assignment is global across the system
        DEPARTMENT,  // Assignment is scoped to a specific department
        PROJECT,     // Assignment is scoped to a specific project
        BOTH         // Assignment is scoped to both department and project
    }
}
