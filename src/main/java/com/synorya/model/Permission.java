package com.synorya.model;

public enum Permission {
    READ("Read", "View and read data"),
    WRITE("Write", "Create and modify data"),
    DELETE("Delete", "Remove data"),
    REPORT("Report", "Generate and view reports"),
    DELEGATE("Delegate", "Assign tasks and permissions to others");

    private final String displayName;
    private final String description;

    Permission(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }
}
