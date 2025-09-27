package com.synorya.event;

import com.synorya.model.*;
import com.synorya.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class IssueActivityEventListener {

    @Autowired
    private NotificationService notificationService;

    @EventListener
    public void handleIssueActivityEvent(IssueActivityEvent event) {
        Issue issue = event.getIssue();
        User actor = event.getActor();
        ActivityType activityType = event.getActivityType();

        switch (activityType) {
            case CREATED:
                handleIssueCreated(issue, actor);
                break;
            case STATUS_CHANGED:
                handleStatusChanged(issue, actor, event.getOldValue(), event.getNewValue());
                break;
            case ASSIGNEE_CHANGED:
                handleAssigneeChanged(issue, actor, event.getOldValue(), event.getNewValue());
                break;
            case PRIORITY_CHANGED:
                handlePriorityChanged(issue, actor, event.getOldValue(), event.getNewValue());
                break;
            case DESCRIPTION_UPDATED:
                handleDescriptionUpdated(issue, actor);
                break;
            case TITLE_UPDATED:
                handleTitleUpdated(issue, actor);
                break;
            case DUE_DATE_CHANGED:
                handleDueDateChanged(issue, actor, event.getOldValue(), event.getNewValue());
                break;
            case LABELS_UPDATED:
                handleLabelsUpdated(issue, actor);
                break;
            case COMMENT_ADDED:
                handleCommentAdded(issue, actor);
                break;
        }
    }

    private void handleIssueCreated(Issue issue, User actor) {
        String title = "New Issue Created";
        String message = String.format("Issue '%s' has been created in project '%s'",
                                      issue.getTitle(), issue.getProject().getName());

        // Notify project members
        notificationService.notifyProjectMembers(issue.getProject(), actor, title, message,
                                                NotificationType.ISSUE_CREATED, issue);
    }

    private void handleStatusChanged(Issue issue, User actor, String oldStatus, String newStatus) {
        String title = "Issue Status Changed";
        String message = String.format("Issue '%s' status changed from %s to %s",
                                      issue.getTitle(), oldStatus, newStatus);

        notificationService.notifyIssueStakeholders(issue, actor, title, message,
                                                   NotificationType.ISSUE_STATUS_CHANGED);
    }

    private void handleAssigneeChanged(Issue issue, User actor, String oldAssignee, String newAssignee) {
        String title = "Issue Assignment Changed";
        String message = String.format("Issue '%s' has been assigned to %s",
                                      issue.getTitle(), newAssignee);

        // Notify new assignee
        if (issue.getAssignee() != null && !issue.getAssignee().equals(actor)) {
            notificationService.createNotification(issue.getAssignee(), title, message,
                                                   NotificationType.ISSUE_ASSIGNED, issue);
        }

        // Notify other stakeholders
        notificationService.notifyIssueStakeholders(issue, actor, title, message,
                                                   NotificationType.ISSUE_ASSIGNED);
    }

    private void handlePriorityChanged(Issue issue, User actor, String oldPriority, String newPriority) {
        String title = "Issue Priority Changed";
        String message = String.format("Issue '%s' priority changed from %s to %s",
                                      issue.getTitle(), oldPriority, newPriority);

        notificationService.notifyIssueStakeholders(issue, actor, title, message,
                                                   NotificationType.ISSUE_PRIORITY_CHANGED);
    }

    private void handleDescriptionUpdated(Issue issue, User actor) {
        String title = "Issue Description Updated";
        String message = String.format("Issue '%s' description has been updated", issue.getTitle());

        notificationService.notifyIssueStakeholders(issue, actor, title, message,
                                                   NotificationType.ISSUE_UPDATED);
    }

    private void handleTitleUpdated(Issue issue, User actor) {
        String title = "Issue Title Updated";
        String message = String.format("Issue title has been updated to '%s'", issue.getTitle());

        notificationService.notifyIssueStakeholders(issue, actor, title, message,
                                                   NotificationType.ISSUE_UPDATED);
    }

    private void handleDueDateChanged(Issue issue, User actor, String oldDueDate, String newDueDate) {
        String title = "Issue Due Date Changed";
        String message = String.format("Issue '%s' due date changed to %s",
                                      issue.getTitle(), newDueDate);

        notificationService.notifyIssueStakeholders(issue, actor, title, message,
                                                   NotificationType.ISSUE_DUE_DATE_CHANGED);
    }

    private void handleLabelsUpdated(Issue issue, User actor) {
        String title = "Issue Labels Updated";
        String message = String.format("Issue '%s' labels have been updated", issue.getTitle());

        notificationService.notifyIssueStakeholders(issue, actor, title, message,
                                                   NotificationType.ISSUE_UPDATED);
    }

    private void handleCommentAdded(Issue issue, User actor) {
        String title = "New Comment Added";
        String message = String.format("New comment added to issue '%s'", issue.getTitle());

        notificationService.notifyIssueStakeholders(issue, actor, title, message,
                                                   NotificationType.ISSUE_COMMENT_ADDED);
    }
}
