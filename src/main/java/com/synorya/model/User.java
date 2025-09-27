package com.synorya.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "users",
       uniqueConstraints = {
           @UniqueConstraint(columnNames = "username"),
           @UniqueConstraint(columnNames = "email")
       })
@EntityListeners(AuditingEntityListener.class)
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(max = 50)
    private String username;

    @NotBlank
    @Size(max = 100)
    @Email
    private String email;

    @NotBlank
    @Size(max = 100)
    private String password;

    @NotBlank
    @Size(max = 50)
    private String firstName;

    @NotBlank
    @Size(max = 50)
    private String lastName;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private Role role = Role.USER;

    private boolean enabled = true;

    @CreatedDate
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "assignee", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Set<Issue> assignedIssues = new HashSet<>();

    @OneToMany(mappedBy = "reporter", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Set<Issue> reportedIssues = new HashSet<>();

    @OneToMany(mappedBy = "author", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Set<Comment> comments = new HashSet<>();

    @ManyToMany(mappedBy = "members", fetch = FetchType.LAZY)
    private Set<Project> projects = new HashSet<>();

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Set<UserRole> userRoles = new HashSet<>();

    // Constructors
    public User() {}

    public User(String username, String email, String password, String firstName, String lastName) {
        this.username = username;
        this.email = email;
        this.password = password;
        this.firstName = firstName;
        this.lastName = lastName;
    }

    // Getters and Setters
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

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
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

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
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

    public Set<Issue> getAssignedIssues() {
        return assignedIssues;
    }

    public void setAssignedIssues(Set<Issue> assignedIssues) {
        this.assignedIssues = assignedIssues;
    }

    public Set<Issue> getReportedIssues() {
        return reportedIssues;
    }

    public void setReportedIssues(Set<Issue> reportedIssues) {
        this.reportedIssues = reportedIssues;
    }

    public Set<Comment> getComments() {
        return comments;
    }

    public void setComments(Set<Comment> comments) {
        this.comments = comments;
    }

    public Set<Project> getProjects() {
        return projects;
    }

    public void setProjects(Set<Project> projects) {
        this.projects = projects;
    }

    public Set<UserRole> getUserRoles() {
        return userRoles;
    }

    public void setUserRoles(Set<UserRole> userRoles) {
        this.userRoles = userRoles;
    }

    public String getFullName() {
        return firstName + " " + lastName;
    }

    // Helper methods for access control - Updated for dynamic roles
    public boolean hasDynamicRole(String roleName) {
        return userRoles.stream()
                .anyMatch(ur -> ur.isActive() &&
                         ur.getDynamicRole() != null &&
                         ur.getDynamicRole().getName().equals(roleName));
    }

    public boolean hasDynamicRoleInDepartment(String roleName, Department department) {
        return userRoles.stream()
                .anyMatch(ur -> ur.isActive() &&
                         ur.getDynamicRole() != null &&
                         ur.getDynamicRole().getName().equals(roleName) &&
                         (ur.getDepartment() == null || ur.getDepartment().equals(department)));
    }

    public Set<Department> getDepartments() {
        Set<Department> departments = new HashSet<>();
        userRoles.stream()
                .filter(UserRole::isActive)
                .forEach(ur -> {
                    if (ur.getDepartment() != null) {
                        departments.add(ur.getDepartment());
                    }
                });
        return departments;
    }

    public Set<DynamicRole> getDynamicRoles() {
        return userRoles.stream()
                .filter(UserRole::isActive)
                .map(UserRole::getDynamicRole)
                .filter(role -> role != null)
                .collect(java.util.stream.Collectors.toSet());
    }

    public boolean isAdmin() {
        return userRoles.stream()
                .anyMatch(ur -> ur.isActive() &&
                         ur.getDynamicRole() != null &&
                         ur.getDynamicRole().getName().equals("System Administrator"));
    }

    public boolean isManager() {
        return userRoles.stream()
                .anyMatch(ur -> ur.isActive() &&
                         ur.getDynamicRole() != null &&
                         (ur.getDynamicRole().getName().equals("System Administrator") ||
                          ur.getDynamicRole().getName().equals("Department Manager") ||
                          ur.getDynamicRole().getName().equals("Project Manager")));
    }

    // Backward compatibility methods - DEPRECATED
    @Deprecated
    public boolean hasRole(Role role) {
        return userRoles.stream()
                .anyMatch(ur -> ur.isActive() && ur.getLegacyRole() == role);
    }

    @Deprecated
    public boolean hasRoleInDepartment(Role role, Department department) {
        return userRoles.stream()
                .anyMatch(ur -> ur.isActive() &&
                         ur.getLegacyRole() == role &&
                         (ur.getDepartment() == null || ur.getDepartment().equals(department)));
    }
}
