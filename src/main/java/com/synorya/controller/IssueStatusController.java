package com.synorya.controller;

import com.synorya.model.IssueStatus;
import com.synorya.model.User;
import com.synorya.service.IssueStatusService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;

@RestController
@RequestMapping("/api/issue-statuses")
public class IssueStatusController {

    @Autowired
    private IssueStatusService issueStatusService;

    @GetMapping
    public ResponseEntity<List<IssueStatus>> getAllActiveStatuses() {
        List<IssueStatus> statuses = issueStatusService.getAllActiveStatuses();
        return ResponseEntity.ok(statuses);
    }

    @GetMapping("/all")
    public ResponseEntity<List<IssueStatus>> getAllStatuses() {
        List<IssueStatus> statuses = issueStatusService.getAllStatuses();
        return ResponseEntity.ok(statuses);
    }

    @GetMapping("/{id}")
    public ResponseEntity<IssueStatus> getStatusById(@PathVariable Long id) {
        return issueStatusService.getStatusById(id)
                .map(status -> ResponseEntity.ok(status))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> createStatus(@Valid @RequestBody CreateStatusRequest request,
                                         @AuthenticationPrincipal User user) {
        try {
            IssueStatus status = issueStatusService.createStatus(
                    request.getName(),
                    request.getDescription(),
                    request.getColor(),
                    request.getDisplayOrder()
            );
            return ResponseEntity.ok(status);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateStatus(@PathVariable Long id,
                                         @Valid @RequestBody UpdateStatusRequest request,
                                         @AuthenticationPrincipal User user) {
        try {
            IssueStatus status = issueStatusService.updateStatus(
                    id,
                    request.getName(),
                    request.getDescription(),
                    request.getColor(),
                    request.getDisplayOrder(),
                    request.getIsActive(),
                    request.getIsFinal()
            );
            return ResponseEntity.ok(status);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteStatus(@PathVariable Long id,
                                         @AuthenticationPrincipal User user) {
        try {
            issueStatusService.deleteStatus(id);
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/init-defaults")
    public ResponseEntity<List<IssueStatus>> initializeDefaultStatuses() {
        List<IssueStatus> statuses = issueStatusService.createDefaultStatuses();
        return ResponseEntity.ok(statuses);
    }

    @GetMapping("/final")
    public ResponseEntity<List<IssueStatus>> getFinalStatuses() {
        List<IssueStatus> finalStatuses = issueStatusService.getFinalStatuses();
        return ResponseEntity.ok(finalStatuses);
    }

    // Request DTOs
    public static class CreateStatusRequest {
        @NotBlank
        @Size(max = 100)
        private String name;

        @Size(max = 500)
        private String description;

        @Size(max = 7)
        private String color = "#6B7280";

        private Integer displayOrder;

        // Getters and Setters
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }

        public String getColor() { return color; }
        public void setColor(String color) { this.color = color; }

        public Integer getDisplayOrder() { return displayOrder; }
        public void setDisplayOrder(Integer displayOrder) { this.displayOrder = displayOrder; }
    }

    public static class UpdateStatusRequest {
        @NotBlank
        @Size(max = 100)
        private String name;

        @Size(max = 500)
        private String description;

        @Size(max = 7)
        private String color;

        private Integer displayOrder;
        private Boolean isActive = true;
        private Boolean isFinal = false;

        // Getters and Setters
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }

        public String getColor() { return color; }
        public void setColor(String color) { this.color = color; }

        public Integer getDisplayOrder() { return displayOrder; }
        public void setDisplayOrder(Integer displayOrder) { this.displayOrder = displayOrder; }

        public Boolean getIsActive() { return isActive; }
        public void setIsActive(Boolean isActive) { this.isActive = isActive; }

        public Boolean getIsFinal() { return isFinal; }
        public void setIsFinal(Boolean isFinal) { this.isFinal = isFinal; }
    }
}
