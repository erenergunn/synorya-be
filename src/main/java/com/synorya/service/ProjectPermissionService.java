package com.synorya.service;

import com.synorya.model.Project;
import com.synorya.model.User;
import com.synorya.model.UserRole;
import com.synorya.model.Role;
import com.synorya.repository.UserRoleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProjectPermissionService {

    @Autowired
    private UserRoleRepository userRoleRepository;

    public boolean hasProjectAccess(User user, Project project) {
        // Admin users have access to all projects
        if (isAdmin(user)) {
            return true;
        }

        // Check if user or user's department has access to project
        return userRoleRepository.hasUserOrDepartmentAccessToProject(user, project) ||
               user.getProjects().contains(project);
    }

    public boolean canAssignIssues(User user, Project project) {
        if (isAdmin(user)) {
            return true;
        }

        List<UserRole> userRoles = userRoleRepository.findByUserAndProject(user, project);
        return userRoles.stream()
                .anyMatch(userRole ->
                    "PROJECT_MANAGER".equals(userRole.getDynamicRole().getName()) ||
                    "TEAM_LEAD".equals(userRole.getDynamicRole().getName())
                );
    }

    public boolean canViewProject(User user, Project project) {
        if (isAdmin(user)) {
            return true;
        }

        return hasProjectAccess(user, project);
    }

    private boolean isAdmin(User user) {
        // Check if user has admin role
        return Role.ADMIN.equals(user.getRole());
    }
}
