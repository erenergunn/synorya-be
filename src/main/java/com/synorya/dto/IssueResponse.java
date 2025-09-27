package com.synorya.dto;

import com.synorya.model.Issue;
import com.synorya.model.IssueStatus;
import com.synorya.model.Priority;
import org.springframework.data.domain.Page;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

public class IssueResponse {
    private Long id;
    private String title;
    private String description;
    private IssueStatus status;
    private Priority priority;
    private String labels;
    private LocalDate dueDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private ProjectSummary project;
    private UserSummary assignee;
    private UserSummary reporter;

    public IssueResponse(Issue issue) {
        this.id = issue.getId();
        this.title = issue.getTitle();
        this.description = issue.getDescription();
        this.status = issue.getStatus();
        this.priority = issue.getPriority();
        this.labels = issue.getLabels();
        this.dueDate = issue.getDueDate();
        this.createdAt = issue.getCreatedAt();
        this.updatedAt = issue.getUpdatedAt();

        if (issue.getProject() != null) {
            this.project = new ProjectSummary(issue.getProject().getId(), issue.getProject().getName());
        }

        if (issue.getAssignee() != null) {
            this.assignee = new UserSummary(issue.getAssignee().getId(),
                                          issue.getAssignee().getUsername(),
                                          issue.getAssignee().getEmail());
        }

        if (issue.getReporter() != null) {
            this.reporter = new UserSummary(issue.getReporter().getId(),
                                          issue.getReporter().getUsername(),
                                          issue.getReporter().getEmail());
        }
    }

    // Getters and setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public IssueStatus getStatus() { return status; }
    public void setStatus(IssueStatus status) { this.status = status; }

    public Priority getPriority() { return priority; }
    public void setPriority(Priority priority) { this.priority = priority; }

    public String getLabels() { return labels; }
    public void setLabels(String labels) { this.labels = labels; }

    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public ProjectSummary getProject() { return project; }
    public void setProject(ProjectSummary project) { this.project = project; }

    public UserSummary getAssignee() { return assignee; }
    public void setAssignee(UserSummary assignee) { this.assignee = assignee; }

    public UserSummary getReporter() { return reporter; }
    public void setReporter(UserSummary reporter) { this.reporter = reporter; }

    // Inner classes for summary data
    public static class ProjectSummary {
        private Long id;
        private String name;

        public ProjectSummary(Long id, String name) {
            this.id = id;
            this.name = name;
        }

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
    }

    public static class UserSummary {
        private Long id;
        private String username;
        private String email;

        public UserSummary(Long id, String username, String email) {
            this.id = id;
            this.username = username;
            this.email = email;
        }

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
    }
}

