package com.synorya.service;

import com.synorya.event.IssueActivityEvent;
import com.synorya.model.*;
import com.synorya.repository.ActivityLogRepository;
import com.synorya.repository.IssueRepository;
import com.synorya.repository.ProjectRepository;
import com.synorya.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@Transactional
public class IssueService {

    @Autowired
    private IssueRepository issueRepository;

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private IssueStatusService issueStatusService;

    @Autowired
    private ActivityLogRepository activityLogRepository;

    @Autowired
    private ProjectPermissionService projectPermissionService;

    @Autowired
    private ApplicationEventPublisher eventPublisher;

    public Issue createIssue(Long projectId, String title, String description,
                           Priority priority, Long assigneeId, LocalDate dueDate,
                           String labels, User reporter) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new RuntimeException("Project not found"));

        // Check permissions
        if (!projectPermissionService.hasProjectAccess(reporter, project)) {
            throw new AccessDeniedException("You don't have access to this project");
        }

        User assignee = null;
        if (assigneeId != null) {
            assignee = userRepository.findById(assigneeId)
                    .orElseThrow(() -> new RuntimeException("Assignee not found"));

            if (!projectPermissionService.hasProjectAccess(assignee, project)) {
                throw new RuntimeException("Assignee doesn't have access to this project");
            }
        }

        Issue issue = new Issue();
        issue.setTitle(title);
        issue.setDescription(description);
        issue.setProject(project);
        issue.setReporter(reporter);
        issue.setAssignee(assignee);
        issue.setPriority(priority != null ? priority : Priority.MEDIUM);
        issue.setDueDate(dueDate);
        issue.setLabels(labels);
        issue.setStatus(issueStatusService.getDefaultStatus());

        Issue savedIssue = issueRepository.save(issue);

        // Create activity log
        createActivityLog(savedIssue, reporter, ActivityType.CREATED,
                         null, null, "Issue created");

        // Publish event for notifications
        eventPublisher.publishEvent(new IssueActivityEvent(this, savedIssue, reporter,
                                   ActivityType.CREATED, null, null, "Issue created"));

        return savedIssue;
    }

    public Issue updateIssueStatus(Long issueId, IssueStatus newStatus, User user) {
        Issue issue = getIssueWithPermissionCheck(issueId, user);

        IssueStatus oldStatus = issue.getStatus();
        issue.setStatus(newStatus);
        Issue savedIssue = issueRepository.save(issue);

        // Create activity log
        createActivityLog(savedIssue, user, ActivityType.STATUS_CHANGED,
                         oldStatus.toString(), newStatus.toString(),
                         "Status changed from " + oldStatus + " to " + newStatus);

        // Publish event
        eventPublisher.publishEvent(new IssueActivityEvent(this, savedIssue, user,
                                   ActivityType.STATUS_CHANGED, oldStatus.toString(),
                                   newStatus.toString(), null));

        return savedIssue;
    }

    public Issue updateIssueAssignee(Long issueId, Long newAssigneeId, User user) {
        Issue issue = getIssueWithPermissionCheck(issueId, user);

        if (!projectPermissionService.canAssignIssues(user, issue.getProject())) {
            throw new AccessDeniedException("You don't have permission to assign issues");
        }

        User oldAssignee = issue.getAssignee();
        User newAssignee = null;

        if (newAssigneeId != null) {
            newAssignee = userRepository.findById(newAssigneeId)
                    .orElseThrow(() -> new RuntimeException("Assignee not found"));

            if (!projectPermissionService.hasProjectAccess(newAssignee, issue.getProject())) {
                throw new RuntimeException("New assignee doesn't have access to this project");
            }
        }

        issue.setAssignee(newAssignee);
        Issue savedIssue = issueRepository.save(issue);

        String oldAssigneeName = oldAssignee != null ? oldAssignee.getUsername() : "Unassigned";
        String newAssigneeName = newAssignee != null ? newAssignee.getUsername() : "Unassigned";

        // Create activity log
        createActivityLog(savedIssue, user, ActivityType.ASSIGNEE_CHANGED,
                         oldAssigneeName, newAssigneeName,
                         "Assignee changed from " + oldAssigneeName + " to " + newAssigneeName);

        // Publish event
        eventPublisher.publishEvent(new IssueActivityEvent(this, savedIssue, user,
                                   ActivityType.ASSIGNEE_CHANGED, oldAssigneeName,
                                   newAssigneeName, null));

        return savedIssue;
    }

    public Issue updateIssuePriority(Long issueId, Priority newPriority, User user) {
        Issue issue = getIssueWithPermissionCheck(issueId, user);

        Priority oldPriority = issue.getPriority();
        issue.setPriority(newPriority);
        Issue savedIssue = issueRepository.save(issue);

        // Create activity log
        createActivityLog(savedIssue, user, ActivityType.PRIORITY_CHANGED,
                         oldPriority.toString(), newPriority.toString(),
                         "Priority changed from " + oldPriority + " to " + newPriority);

        // Publish event
        eventPublisher.publishEvent(new IssueActivityEvent(this, savedIssue, user,
                                   ActivityType.PRIORITY_CHANGED, oldPriority.toString(),
                                   newPriority.toString(), null));

        return savedIssue;
    }

    public Issue updateIssueTitle(Long issueId, String newTitle, User user) {
        Issue issue = getIssueWithPermissionCheck(issueId, user);

        String oldTitle = issue.getTitle();
        issue.setTitle(newTitle);
        Issue savedIssue = issueRepository.save(issue);

        // Create activity log
        createActivityLog(savedIssue, user, ActivityType.TITLE_UPDATED,
                         oldTitle, newTitle, "Title updated");

        // Publish event
        eventPublisher.publishEvent(new IssueActivityEvent(this, savedIssue, user,
                                   ActivityType.TITLE_UPDATED, oldTitle, newTitle, null));

        return savedIssue;
    }

    public Issue updateIssueDescription(Long issueId, String newDescription, User user) {
        Issue issue = getIssueWithPermissionCheck(issueId, user);

        String oldDescription = issue.getDescription();
        issue.setDescription(newDescription);
        Issue savedIssue = issueRepository.save(issue);

        // Create activity log
        createActivityLog(savedIssue, user, ActivityType.DESCRIPTION_UPDATED,
                         null, null, "Description updated");

        // Publish event
        eventPublisher.publishEvent(new IssueActivityEvent(this, savedIssue, user,
                                   ActivityType.DESCRIPTION_UPDATED, null, null, null));

        return savedIssue;
    }

    public Issue updateIssueDueDate(Long issueId, LocalDate newDueDate, User user) {
        Issue issue = getIssueWithPermissionCheck(issueId, user);

        LocalDate oldDueDate = issue.getDueDate();
        issue.setDueDate(newDueDate);
        Issue savedIssue = issueRepository.save(issue);

        String oldDateStr = oldDueDate != null ? oldDueDate.toString() : "No due date";
        String newDateStr = newDueDate != null ? newDueDate.toString() : "No due date";

        // Create activity log
        createActivityLog(savedIssue, user, ActivityType.DUE_DATE_CHANGED,
                         oldDateStr, newDateStr,
                         "Due date changed from " + oldDateStr + " to " + newDateStr);

        // Publish event
        eventPublisher.publishEvent(new IssueActivityEvent(this, savedIssue, user,
                                   ActivityType.DUE_DATE_CHANGED, oldDateStr, newDateStr, null));

        return savedIssue;
    }

    public Issue updateIssueLabels(Long issueId, String newLabels, User user) {
        Issue issue = getIssueWithPermissionCheck(issueId, user);

        String oldLabels = issue.getLabels();
        issue.setLabels(newLabels);
        Issue savedIssue = issueRepository.save(issue);

        // Create activity log
        createActivityLog(savedIssue, user, ActivityType.LABELS_UPDATED,
                         oldLabels, newLabels, "Labels updated");

        // Publish event
        eventPublisher.publishEvent(new IssueActivityEvent(this, savedIssue, user,
                                   ActivityType.LABELS_UPDATED, oldLabels, newLabels, null));

        return savedIssue;
    }

    public Comment addCommentToIssue(Long issueId, String content, User user) {
        Issue issue = getIssueWithPermissionCheck(issueId, user);

        Comment comment = new Comment();
        comment.setContent(content);
        comment.setIssue(issue);
        comment.setAuthor(user);

        // Assuming CommentRepository exists
        // Comment savedComment = commentRepository.save(comment);

        // Create activity log
        createActivityLog(issue, user, ActivityType.COMMENT_ADDED,
                         null, null, "Comment added");

        // Publish event
        eventPublisher.publishEvent(new IssueActivityEvent(this, issue, user,
                                   ActivityType.COMMENT_ADDED, null, null, content));

        return comment;
    }

    @Transactional(readOnly = true)
    public Issue getIssue(Long issueId, User user) {
        Issue issue = issueRepository.findById(issueId)
                .orElseThrow(() -> new RuntimeException("Issue not found"));

        if (!projectPermissionService.canViewProject(user, issue.getProject())) {
            throw new AccessDeniedException("You don't have access to this issue");
        }

        return issue;
    }

    @Transactional(readOnly = true)
    public Page<Issue> getProjectIssues(Long projectId, User user, Pageable pageable) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new RuntimeException("Project not found"));

        if (!projectPermissionService.canViewProject(user, project)) {
            throw new AccessDeniedException("You don't have access to this project");
        }

        return issueRepository.findByProjectOrderByCreatedAtDesc(project, pageable);
    }

    @Transactional(readOnly = true)
    public Page<Issue> getUserAssignedIssues(User user, Pageable pageable) {
        return issueRepository.findByAssigneeOrderByCreatedAtDesc(user, pageable);
    }

    @Transactional(readOnly = true)
    public Page<Issue> getUserReportedIssues(User user, Pageable pageable) {
        return issueRepository.findByReporterOrderByCreatedAtDesc(user, pageable);
    }

    private Issue getIssueWithPermissionCheck(Long issueId, User user) {
        Issue issue = issueRepository.findById(issueId)
                .orElseThrow(() -> new RuntimeException("Issue not found"));

        if (!projectPermissionService.hasProjectAccess(user, issue.getProject())) {
            throw new AccessDeniedException("You don't have access to this issue");
        }

        return issue;
    }

    private void createActivityLog(Issue issue, User user, ActivityType activityType,
                                 String oldValue, String newValue, String description) {
        ActivityLog activityLog = new ActivityLog();
        activityLog.setIssue(issue);
        activityLog.setUser(user);
        activityLog.setActivityType(activityType);
        activityLog.setOldValue(oldValue);
        activityLog.setNewValue(newValue);
        activityLog.setDescription(description);

        activityLogRepository.save(activityLog);
    }
}
