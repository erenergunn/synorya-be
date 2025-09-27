package com.synorya.controller;

import com.synorya.dto.*;
import com.synorya.model.*;
import com.synorya.service.IssueService;
import com.synorya.service.UserService;
import com.synorya.service.IssueStatusService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.time.LocalDate;

@RestController
@RequestMapping("/api/issues")
@CrossOrigin(origins = "*", maxAge = 3600)
public class IssueController {

    @Autowired
    private IssueService issueService;

    @Autowired
    private UserService userService;

    @Autowired
    private IssueStatusService issueStatusService;

    // CREATE - Issue oluşturma
    @PostMapping
    public ResponseEntity<?> createIssue(@Valid @RequestBody CreateIssueRequest request,
                                       Authentication authentication) {
        try {
            User currentUser = userService.findByUsername(authentication.getName())
                    .orElseThrow(() -> new RuntimeException("User not found"));

            Issue issue = issueService.createIssue(
                    request.getProjectId(),
                    request.getTitle(),
                    request.getDescription(),
                    request.getPriority(),
                    request.getAssigneeId(),
                    request.getDueDate(),
                    request.getLabels(),
                    currentUser
            );

            return ResponseEntity.ok(new IssueResponse(issue));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    // STATUS_CHANGED - Issue durumu güncelleme
    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateIssueStatus(@PathVariable Long id,
                                             @Valid @RequestBody UpdateStatusRequest request,
                                             Authentication authentication) {
        try {
            User currentUser = userService.findByUsername(authentication.getName())
                    .orElseThrow(() -> new RuntimeException("User not found"));

            // Get the IssueStatus entity by ID
            IssueStatus newStatus = issueStatusService.getStatusById(request.getStatusId())
                    .orElseThrow(() -> new RuntimeException("Issue status not found"));

            Issue issue = issueService.updateIssueStatus(id, newStatus, currentUser);
            return ResponseEntity.ok(new IssueResponse(issue));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    // ASSIGNEE_CHANGED - Issue atama güncelleme
    @PutMapping("/{id}/assignee")
    public ResponseEntity<?> updateIssueAssignee(@PathVariable Long id,
                                               @Valid @RequestBody UpdateAssigneeRequest request,
                                               Authentication authentication) {
        try {
            User currentUser = userService.findByUsername(authentication.getName())
                    .orElseThrow(() -> new RuntimeException("User not found"));

            Issue issue = issueService.updateIssueAssignee(id, request.getAssigneeId(), currentUser);
            return ResponseEntity.ok(new IssueResponse(issue));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    // PRIORITY_CHANGED - Issue öncelik güncelleme
    @PutMapping("/{id}/priority")
    public ResponseEntity<?> updateIssuePriority(@PathVariable Long id,
                                               @Valid @RequestBody UpdatePriorityRequest request,
                                               Authentication authentication) {
        try {
            User currentUser = userService.findByUsername(authentication.getName())
                    .orElseThrow(() -> new RuntimeException("User not found"));

            Issue issue = issueService.updateIssuePriority(id, request.getPriority(), currentUser);
            return ResponseEntity.ok(new IssueResponse(issue));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    // TITLE_UPDATED - Issue başlık güncelleme
    @PutMapping("/{id}/title")
    public ResponseEntity<?> updateIssueTitle(@PathVariable Long id,
                                            @Valid @RequestBody UpdateTitleRequest request,
                                            Authentication authentication) {
        try {
            User currentUser = userService.findByUsername(authentication.getName())
                    .orElseThrow(() -> new RuntimeException("User not found"));

            Issue issue = issueService.updateIssueTitle(id, request.getTitle(), currentUser);
            return ResponseEntity.ok(new IssueResponse(issue));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    // DESCRIPTION_UPDATED - Issue açıklama güncelleme
    @PutMapping("/{id}/description")
    public ResponseEntity<?> updateIssueDescription(@PathVariable Long id,
                                                  @Valid @RequestBody UpdateDescriptionRequest request,
                                                  Authentication authentication) {
        try {
            User currentUser = userService.findByUsername(authentication.getName())
                    .orElseThrow(() -> new RuntimeException("User not found"));

            Issue issue = issueService.updateIssueDescription(id, request.getDescription(), currentUser);
            return ResponseEntity.ok(new IssueResponse(issue));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    // DUE_DATE_CHANGED - Issue bitiş tarihi güncelleme
    @PutMapping("/{id}/due-date")
    public ResponseEntity<?> updateIssueDueDate(@PathVariable Long id,
                                              @Valid @RequestBody UpdateDueDateRequest request,
                                              Authentication authentication) {
        try {
            User currentUser = userService.findByUsername(authentication.getName())
                    .orElseThrow(() -> new RuntimeException("User not found"));

            Issue issue = issueService.updateIssueDueDate(id, request.getDueDate(), currentUser);
            return ResponseEntity.ok(new IssueResponse(issue));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    // LABELS_UPDATED - Issue etiketler güncelleme
    @PutMapping("/{id}/labels")
    public ResponseEntity<?> updateIssueLabels(@PathVariable Long id,
                                             @Valid @RequestBody UpdateLabelsRequest request,
                                             Authentication authentication) {
        try {
            User currentUser = userService.findByUsername(authentication.getName())
                    .orElseThrow(() -> new RuntimeException("User not found"));

            Issue issue = issueService.updateIssueLabels(id, request.getLabels(), currentUser);
            return ResponseEntity.ok(new IssueResponse(issue));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    // COMMENT_ADDED - Issue'ya yorum ekleme
    @PostMapping("/{id}/comments")
    public ResponseEntity<?> addCommentToIssue(@PathVariable Long id,
                                             @Valid @RequestBody AddCommentRequest request,
                                             Authentication authentication) {
        try {
            User currentUser = userService.findByUsername(authentication.getName())
                    .orElseThrow(() -> new RuntimeException("User not found"));

            Comment comment = issueService.addCommentToIssue(id, request.getContent(), currentUser);
            return ResponseEntity.ok(new CommentResponse(comment));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    // Issue detaylarını getirme
    @GetMapping("/{id}")
    public ResponseEntity<?> getIssue(@PathVariable Long id, Authentication authentication) {
        try {
            User currentUser = userService.findByUsername(authentication.getName())
                    .orElseThrow(() -> new RuntimeException("User not found"));

            Issue issue = issueService.getIssue(id, currentUser);
            return ResponseEntity.ok(new IssueResponse(issue));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    // Proje issue'larını listeleme
    @GetMapping("/project/{projectId}")
    public ResponseEntity<?> getProjectIssues(@PathVariable Long projectId,
                                            @RequestParam(defaultValue = "0") int page,
                                            @RequestParam(defaultValue = "10") int size,
                                            Authentication authentication) {
        try {
            User currentUser = userService.findByUsername(authentication.getName())
                    .orElseThrow(() -> new RuntimeException("User not found"));

            Pageable pageable = PageRequest.of(page, size);
            Page<Issue> issues = issueService.getProjectIssues(projectId, currentUser, pageable);

            return ResponseEntity.ok(new IssuePageResponse(issues));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    // Kullanıcıya atanan issue'lar
    @GetMapping("/assigned")
    public ResponseEntity<?> getUserAssignedIssues(@RequestParam(defaultValue = "0") int page,
                                                  @RequestParam(defaultValue = "10") int size,
                                                  Authentication authentication) {
        try {
            User currentUser = userService.findByUsername(authentication.getName())
                    .orElseThrow(() -> new RuntimeException("User not found"));

            Pageable pageable = PageRequest.of(page, size);
            Page<Issue> issues = issueService.getUserAssignedIssues(currentUser, pageable);

            return ResponseEntity.ok(new IssuePageResponse(issues));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    // Kullanıcının rapor ettiği issue'lar
    @GetMapping("/reported")
    public ResponseEntity<?> getUserReportedIssues(@RequestParam(defaultValue = "0") int page,
                                                  @RequestParam(defaultValue = "10") int size,
                                                  Authentication authentication) {
        try {
            User currentUser = userService.findByUsername(authentication.getName())
                    .orElseThrow(() -> new RuntimeException("User not found"));

            Pageable pageable = PageRequest.of(page, size);
            Page<Issue> issues = issueService.getUserReportedIssues(currentUser, pageable);

            return ResponseEntity.ok(new IssuePageResponse(issues));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    // Request DTOs
    public static class CreateIssueRequest {
        private Long projectId;
        private String title;
        private String description;
        private Priority priority;
        private Long assigneeId;
        private LocalDate dueDate;
        private String labels;

        // Getters and setters
        public Long getProjectId() { return projectId; }
        public void setProjectId(Long projectId) { this.projectId = projectId; }
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public Priority getPriority() { return priority; }
        public void setPriority(Priority priority) { this.priority = priority; }
        public Long getAssigneeId() { return assigneeId; }
        public void setAssigneeId(Long assigneeId) { this.assigneeId = assigneeId; }
        public LocalDate getDueDate() { return dueDate; }
        public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
        public String getLabels() { return labels; }
        public void setLabels(String labels) { this.labels = labels; }
    }

    public static class UpdateStatusRequest {
        private Long statusId;
        public Long getStatusId() { return statusId; }
        public void setStatusId(Long statusId) { this.statusId = statusId; }
    }

    public static class UpdateAssigneeRequest {
        private Long assigneeId;
        public Long getAssigneeId() { return assigneeId; }
        public void setAssigneeId(Long assigneeId) { this.assigneeId = assigneeId; }
    }

    public static class UpdatePriorityRequest {
        private Priority priority;
        public Priority getPriority() { return priority; }
        public void setPriority(Priority priority) { this.priority = priority; }
    }

    public static class UpdateTitleRequest {
        private String title;
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
    }

    public static class UpdateDescriptionRequest {
        private String description;
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
    }

    public static class UpdateDueDateRequest {
        private LocalDate dueDate;
        public LocalDate getDueDate() { return dueDate; }
        public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
    }

    public static class UpdateLabelsRequest {
        private String labels;
        public String getLabels() { return labels; }
        public void setLabels(String labels) { this.labels = labels; }
    }

    public static class AddCommentRequest {
        private String content;
        public String getContent() { return content; }
        public void setContent(String content) { this.content = content; }
    }
}
