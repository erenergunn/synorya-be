package com.synorya.service;

import com.synorya.model.*;
import com.synorya.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class UserRoleService {

    @Autowired
    private UserRoleRepository userRoleRepository;

    @Autowired
    private DynamicAccessControlService accessControlService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DynamicRoleRepository dynamicRoleRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private ProjectRepository projectRepository;

    public List<UserRole> findAll() {
        return userRoleRepository.findAll();
    }

    public Optional<UserRole> findById(Long id) {
        return userRoleRepository.findById(id);
    }

    public List<UserRole> findByUser(User user) {
        return userRoleRepository.findByUserAndIsActiveTrue(user);
    }

    public List<UserRole> findByDepartment(Department department) {
        return userRoleRepository.findByDepartmentAndIsActiveTrue(department);
    }

    public List<UserRole> findByRole(DynamicRole role) {
        return userRoleRepository.findByDynamicRoleAndIsActiveTrue(role);
    }

    public UserRole assignUserRole(Long userId, Long roleId, UserRole.AssignmentScope scope,
                                 Long departmentId, Long projectId, boolean inheritToSubDepartments,
                                 LocalDateTime validUntil, String notes, User assignedBy) {

        // Validate assignment permissions
        validateAssignmentPermissions(assignedBy, scope, departmentId, projectId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        DynamicRole role = dynamicRoleRepository.findById(roleId)
                .orElseThrow(() -> new IllegalArgumentException("Role not found"));

        Department department = null;
        if (departmentId != null) {
            department = departmentRepository.findById(departmentId)
                    .orElseThrow(() -> new IllegalArgumentException("Department not found"));
        }

        Project project = null;
        if (projectId != null) {
            project = projectRepository.findById(projectId)
                    .orElseThrow(() -> new IllegalArgumentException("Project not found"));
        }

        // Validate scope and context consistency
        validateScopeAndContext(scope, role, department, project);

        // Check if assignment already exists
        if (userRoleRepository.existsByUserAndDynamicRoleAndAssignmentScopeAndDepartmentAndProjectAndIsActiveTrue(
                user, role, scope, department, project)) {
            throw new IllegalArgumentException("User already has this role assignment");
        }

        UserRole userRole = new UserRole(user, role, scope);
        userRole.setDepartment(department);
        userRole.setProject(project);
        userRole.setInheritToSubDepartments(inheritToSubDepartments);
        userRole.setValidUntil(validUntil);
        userRole.setAssignmentNotes(notes);
        userRole.setAssignedBy(assignedBy);

        return userRoleRepository.save(userRole);
    }

    public UserRole updateUserRole(Long id, UserRole.AssignmentScope scope,
                                 Long departmentId, Long projectId, boolean inheritToSubDepartments,
                                 LocalDateTime validUntil, String notes, User updatedBy) {

        UserRole userRole = userRoleRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("UserRole not found"));

        // Check permissions
        validateAssignmentPermissions(updatedBy, scope, departmentId, projectId);

        Department department = null;
        if (departmentId != null) {
            department = departmentRepository.findById(departmentId)
                    .orElseThrow(() -> new IllegalArgumentException("Department not found"));
        }

        Project project = null;
        if (projectId != null) {
            project = projectRepository.findById(projectId)
                    .orElseThrow(() -> new IllegalArgumentException("Project not found"));
        }

        validateScopeAndContext(scope, userRole.getDynamicRole(), department, project);

        userRole.setAssignmentScope(scope);
        userRole.setDepartment(department);
        userRole.setProject(project);
        userRole.setInheritToSubDepartments(inheritToSubDepartments);
        userRole.setValidUntil(validUntil);
        userRole.setAssignmentNotes(notes);
        userRole.setAssignedBy(updatedBy);

        return userRoleRepository.save(userRole);
    }

    public void deactivateUserRole(Long id, User deactivatedBy) {
        UserRole userRole = userRoleRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("UserRole not found"));

        // Check if user can manage this assignment
        if (!canManageAssignment(deactivatedBy, userRole)) {
            throw new SecurityException("Insufficient permissions to deactivate this assignment");
        }

        userRole.setActive(false);
        userRoleRepository.save(userRole);
    }

    public void activateUserRole(Long id, User activatedBy) {
        UserRole userRole = userRoleRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("UserRole not found"));

        // Check if user can manage this assignment
        if (!canManageAssignment(activatedBy, userRole)) {
            throw new SecurityException("Insufficient permissions to activate this assignment");
        }

        userRole.setActive(true);
        userRoleRepository.save(userRole);
    }

    public List<User> getUsersByDepartmentAndRole(Department department, DynamicRole role) {
        return userRoleRepository.findUsersByDepartmentAndRole(department, role);
    }

    public List<UserRole> getUserRolesInDepartmentHierarchy(User user, Department department) {
        return userRoleRepository.findUserRolesInDepartmentHierarchy(user, department);
    }

    public List<User> getUsersByRole(DynamicRole role) {
        return userRoleRepository.findUsersByRole(role, LocalDateTime.now());
    }

    public boolean userHasRoleInDepartment(User user, DynamicRole role, Department department) {
        return userRoleRepository.existsByUserAndDynamicRoleAndDepartmentAndIsActiveTrue(user, role, department);
    }

    public void removeUserFromDepartment(User user, Department department, User removedBy) {
        List<UserRole> userRoles = userRoleRepository.findActiveUserRolesByDepartmentId(department.getId())
                .stream()
                .filter(ur -> ur.getUser().equals(user))
                .toList();

        for (UserRole userRole : userRoles) {
            if (!canManageAssignment(removedBy, userRole)) {
                throw new RuntimeException("You don't have permission to remove this user from the department");
            }
            userRole.setActive(false);
            userRoleRepository.save(userRole);
        }
    }

    private void validateAssignmentPermissions(User assignedBy, UserRole.AssignmentScope scope,
                                             Long departmentId, Long projectId) {
        // Check basic role assignment permission
        if (!accessControlService.hasGlobalPermission(assignedBy, "ASSIGN_ROLES")) {
            throw new SecurityException("Insufficient permissions to assign roles");
        }

        // For department-scoped assignments, check department management permission
        if ((scope == UserRole.AssignmentScope.DEPARTMENT ||
             scope == UserRole.AssignmentScope.BOTH) && departmentId != null) {

            Department department = departmentRepository.findById(departmentId).orElse(null);
            if (department != null &&
                !accessControlService.hasPermissionInDepartment(assignedBy, "MANAGE_DEPARTMENT_ROLES", department)) {
                throw new SecurityException("Insufficient permissions to assign roles in this department");
            }
        }

        // For project-scoped assignments, check project management permission
        if ((scope == UserRole.AssignmentScope.PROJECT ||
             scope == UserRole.AssignmentScope.BOTH) && projectId != null) {

            Project project = projectRepository.findById(projectId).orElse(null);
            if (project != null &&
                !accessControlService.hasPermissionInProject(assignedBy, "MANAGE_PROJECT_ROLES", project)) {
                throw new SecurityException("Insufficient permissions to assign roles in this project");
            }
        }
    }

    private void validateScopeAndContext(UserRole.AssignmentScope scope, DynamicRole role,
                                       Department department, Project project) {
        // Validate that the role supports the assignment scope
        switch (scope) {
            case GLOBAL:
                if (role.getScopeType() != DynamicRole.RoleScopeType.GLOBAL &&
                    role.getScopeType() != DynamicRole.RoleScopeType.BOTH) {
                    throw new IllegalArgumentException("Role does not support global assignments");
                }
                break;
            case DEPARTMENT:
                if (role.getScopeType() != DynamicRole.RoleScopeType.DEPARTMENT &&
                    role.getScopeType() != DynamicRole.RoleScopeType.BOTH) {
                    throw new IllegalArgumentException("Role does not support department assignments");
                }
                if (department == null) {
                    throw new IllegalArgumentException("Department is required for department-scoped assignments");
                }
                break;
            case PROJECT:
                if (role.getScopeType() != DynamicRole.RoleScopeType.PROJECT &&
                    role.getScopeType() != DynamicRole.RoleScopeType.BOTH) {
                    throw new IllegalArgumentException("Role does not support project assignments");
                }
                if (project == null) {
                    throw new IllegalArgumentException("Project is required for project-scoped assignments");
                }
                break;
            case BOTH:
                if (role.getScopeType() != DynamicRole.RoleScopeType.BOTH) {
                    throw new IllegalArgumentException("Role does not support combined department/project assignments");
                }
                if (department == null || project == null) {
                    throw new IllegalArgumentException("Both department and project are required for combined assignments");
                }
                break;
        }
    }

    private boolean canManageAssignment(User user, UserRole assignment) {
        // Global administrators can manage any assignment
        if (accessControlService.hasGlobalPermission(user, "ADMIN")) {
            return true;
        }

        // Check based on assignment scope
        switch (assignment.getAssignmentScope()) {
            case GLOBAL:
                return accessControlService.hasGlobalPermission(user, "ASSIGN_ROLES");
            case DEPARTMENT:
                return assignment.getDepartment() != null &&
                       accessControlService.hasPermissionInDepartment(user, "MANAGE_DEPARTMENT_ROLES", assignment.getDepartment());
            case PROJECT:
                return assignment.getProject() != null &&
                       accessControlService.hasPermissionInProject(user, "MANAGE_PROJECT_ROLES", assignment.getProject());
            case BOTH:
                boolean deptPermission = assignment.getDepartment() != null &&
                                       accessControlService.hasPermissionInDepartment(user, "MANAGE_DEPARTMENT_ROLES", assignment.getDepartment());
                boolean projPermission = assignment.getProject() != null &&
                                       accessControlService.hasPermissionInProject(user, "MANAGE_PROJECT_ROLES", assignment.getProject());
                return deptPermission || projPermission;
            default:
                return false;
        }
    }

    // System initialization bypass method - no permission checks
    public UserRole assignUserRoleForSystemInit(Long userId, Long roleId, UserRole.AssignmentScope scope,
                                               Long departmentId, Long projectId, boolean inheritToSubDepartments,
                                               LocalDateTime validUntil, String notes) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        DynamicRole role = dynamicRoleRepository.findById(roleId)
                .orElseThrow(() -> new IllegalArgumentException("Role not found"));

        Department department = null;
        if (departmentId != null) {
            department = departmentRepository.findById(departmentId)
                    .orElseThrow(() -> new IllegalArgumentException("Department not found"));
        }

        Project project = null;
        if (projectId != null) {
            project = projectRepository.findById(projectId)
                    .orElseThrow(() -> new IllegalArgumentException("Project not found"));
        }

        // Validate scope and context consistency
        validateScopeAndContext(scope, role, department, project);

        // Check for existing assignments
        if (existsByUserAndRoleAndContext(user, role, scope, department, project)) {
            throw new IllegalStateException("User already has this role assignment");
        }

        // Create new assignment
        UserRole userRole = new UserRole();
        userRole.setUser(user);
        userRole.setDynamicRole(role);
        userRole.setAssignmentScope(scope);
        userRole.setDepartment(department);
        userRole.setProject(project);
        userRole.setInheritToSubDepartments(inheritToSubDepartments);
        userRole.setValidUntil(validUntil);
        userRole.setAssignmentNotes(notes);  // Correct field name
        userRole.setActive(true);
        userRole.setValidFrom(LocalDateTime.now());

        return userRoleRepository.save(userRole);
    }

    private boolean existsByUserAndRoleAndContext(User user, DynamicRole role, UserRole.AssignmentScope scope,
                                                Department department, Project project) {
        return userRoleRepository.existsByUserAndDynamicRoleAndAssignmentScopeAndDepartmentAndProjectAndIsActiveTrue(
                user, role, scope, department, project);
    }
}
