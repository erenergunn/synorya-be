package com.synorya.model;

public enum Role {
    ADMIN("Admin", "Full access to all system features and data"),
    MANAGER("Manager", "Department/team-level access with management capabilities"),
    EMPLOYEE("Employee", "Access to assigned tasks and relevant project data"),
    EXTERNAL_PARTNER("External Partner", "Limited access to specific shared resources"),

    // Legacy roles for backward compatibility
    USER("User", "Basic user access - maps to Employee"),
    PROJECT_MANAGER("Project Manager", "Project management access - maps to Manager");

    private final String displayName;
    private final String description;

    Role(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }

    // Check if role has administrative privileges
    public boolean isAdmin() {
        return this == ADMIN;
    }

    // Check if role has management privileges
    public boolean isManager() {
        return this == ADMIN || this == MANAGER || this == PROJECT_MANAGER;
    }

    // Check if role is internal to the company
    public boolean isInternal() {
        return this != EXTERNAL_PARTNER;
    }
}
