package com.synorya.service;

import com.synorya.model.*;
import com.synorya.repository.NotificationRepository;
import com.synorya.repository.UserRoleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.HashSet;

@Service
@Transactional
public class NotificationService {

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private UserRoleRepository userRoleRepository;

    public Notification createNotification(User user, String title, String message,
                                         NotificationType type, Issue issue) {
        Notification notification = new Notification(user, title, message, type, issue);
        return notificationRepository.save(notification);
    }

    public void notifyIssueStakeholders(Issue issue, User actor, String title, String message,
                                      NotificationType type) {
        Set<User> stakeholders = new HashSet<>();

        // Add reporter
        if (issue.getReporter() != null && !issue.getReporter().equals(actor)) {
            stakeholders.add(issue.getReporter());
        }

        // Add assignee
        if (issue.getAssignee() != null && !issue.getAssignee().equals(actor)) {
            stakeholders.add(issue.getAssignee());
        }

        // Add project members with appropriate roles
        List<UserRole> projectRoles = userRoleRepository.findActiveUserRolesByProjectId(issue.getProject().getId());
        for (UserRole userRole : projectRoles) {
            if (!userRole.getUser().equals(actor)) {
                stakeholders.add(userRole.getUser());
            }
        }

        // Create notifications for all stakeholders
        for (User user : stakeholders) {
            createNotification(user, title, message, type, issue);
        }
    }

    public void notifyProjectMembers(Project project, User actor, String title, String message,
                                   NotificationType type, Issue issue) {
        List<UserRole> projectRoles = userRoleRepository.findActiveUserRolesByProjectId(project.getId());

        for (UserRole userRole : projectRoles) {
            if (!userRole.getUser().equals(actor)) {
                createNotification(userRole.getUser(), title, message, type, issue);
            }
        }
    }

    @Transactional(readOnly = true)
    public Page<Notification> getUserNotifications(User user, Pageable pageable) {
        return notificationRepository.findByUserOrderByCreatedAtDesc(user, pageable);
    }

    @Transactional(readOnly = true)
    public List<Notification> getUnreadNotifications(User user) {
        return notificationRepository.findByUserAndIsReadFalseOrderByCreatedAtDesc(user);
    }

    @Transactional(readOnly = true)
    public long getUnreadCount(User user) {
        return notificationRepository.countUnreadByUser(user);
    }

    public boolean markAsRead(Long notificationId, User user) {
        return notificationRepository.markAsReadByIdAndUser(notificationId, user) > 0;
    }

    public int markAllAsRead(User user) {
        return notificationRepository.markAllAsReadByUser(user);
    }
}
