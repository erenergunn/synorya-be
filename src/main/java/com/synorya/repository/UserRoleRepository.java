package com.synorya.repository;

import com.synorya.model.Department;
import com.synorya.model.DynamicRole;
import com.synorya.model.User;
import com.synorya.model.UserRole;
import com.synorya.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserRoleRepository extends JpaRepository<UserRole, Long> {

    List<UserRole> findByUserAndIsActiveTrue(User user);

    List<UserRole> findByDepartmentAndIsActiveTrue(Department department);

    List<UserRole> findByDynamicRoleAndIsActiveTrue(DynamicRole dynamicRole);

    Optional<UserRole> findByUserAndDynamicRoleAndDepartment(User user, DynamicRole dynamicRole, Department department);

    @Query("SELECT ur FROM UserRole ur WHERE ur.user.id = :userId AND ur.dynamicRole = :dynamicRole AND ur.isActive = true")
    List<UserRole> findActiveUserRolesByUserIdAndRole(@Param("userId") Long userId, @Param("dynamicRole") DynamicRole dynamicRole);

    @Query("SELECT ur FROM UserRole ur WHERE ur.department.id = :departmentId AND ur.isActive = true")
    List<UserRole> findActiveUserRolesByDepartmentId(@Param("departmentId") Long departmentId);

    List<UserRole> findByUserAndProject(User user, Project project);

    List<UserRole> findByProjectId(Long projectId);

    @Query("SELECT ur FROM UserRole ur WHERE ur.project.id = :projectId AND ur.isActive = true")
    List<UserRole> findActiveUserRolesByProjectId(@Param("projectId") Long projectId);

    @Query("SELECT DISTINCT ur.user FROM UserRole ur WHERE ur.department = :department AND ur.dynamicRole = :dynamicRole AND ur.isActive = true")
    List<User> findUsersByDepartmentAndRole(@Param("department") Department department, @Param("dynamicRole") DynamicRole dynamicRole);

    @Query("SELECT ur FROM UserRole ur JOIN ur.department d WHERE ur.user = :user AND ur.isActive = true AND " +
           "(d = :department OR d.parentDepartment = :department)")
    List<UserRole> findUserRolesInDepartmentHierarchy(@Param("user") User user, @Param("department") Department department);

    @Query("SELECT ur FROM UserRole ur WHERE ur.user = :user AND ur.isActive = true " +
           "AND (ur.validFrom IS NULL OR ur.validFrom <= :now) " +
           "AND (ur.validUntil IS NULL OR ur.validUntil > :now)")
    List<UserRole> findActiveAssignmentsByUser(@Param("user") User user, @Param("now") LocalDateTime now);

    @Query("SELECT ur FROM UserRole ur WHERE ur.user = :user AND ur.assignmentScope = 'GLOBAL' " +
           "AND ur.isActive = true AND (ur.validFrom IS NULL OR ur.validFrom <= :now) " +
           "AND (ur.validUntil IS NULL OR ur.validUntil > :now)")
    List<UserRole> findGlobalAssignmentsByUser(@Param("user") User user, @Param("now") LocalDateTime now);

    @Query("SELECT ur FROM UserRole ur WHERE ur.user = :user " +
           "AND (ur.assignmentScope = 'DEPARTMENT' OR ur.assignmentScope = 'BOTH') " +
           "AND ur.department = :department AND ur.isActive = true " +
           "AND (ur.validFrom IS NULL OR ur.validFrom <= :now) " +
           "AND (ur.validUntil IS NULL OR ur.validUntil > :now)")
    List<UserRole> findDepartmentAssignmentsByUser(@Param("user") User user,
                                                  @Param("department") Department department,
                                                  @Param("now") LocalDateTime now);

    @Query("SELECT ur FROM UserRole ur WHERE ur.user = :user " +
           "AND (ur.assignmentScope = 'PROJECT' OR ur.assignmentScope = 'BOTH') " +
           "AND ur.project = :project AND ur.isActive = true " +
           "AND (ur.validFrom IS NULL OR ur.validFrom <= :now) " +
           "AND (ur.validUntil IS NULL OR ur.validUntil > :now)")
    List<UserRole> findProjectAssignmentsByUser(@Param("user") User user,
                                               @Param("project") Project project,
                                               @Param("now") LocalDateTime now);

    @Query("SELECT ur FROM UserRole ur WHERE ur.dynamicRole = :dynamicRole AND ur.isActive = true")
    List<UserRole> findActiveAssignmentsByRole(@Param("dynamicRole") DynamicRole dynamicRole);

    @Query("SELECT ur FROM UserRole ur WHERE ur.project = :project AND ur.isActive = true")
    List<UserRole> findActiveAssignmentsByProject(@Param("project") Project project);

    @Query("SELECT DISTINCT ur.user FROM UserRole ur WHERE ur.dynamicRole = :dynamicRole " +
           "AND ur.isActive = true AND (ur.validFrom IS NULL OR ur.validFrom <= :now) " +
           "AND (ur.validUntil IS NULL OR ur.validUntil > :now)")
    List<User> findUsersByRole(@Param("dynamicRole") DynamicRole dynamicRole, @Param("now") LocalDateTime now);

    boolean existsByUserAndDynamicRoleAndDepartmentAndIsActiveTrue(User user, DynamicRole dynamicRole, Department department);

    boolean existsByUserAndDynamicRoleAndAssignmentScopeAndDepartmentAndProjectAndIsActiveTrue(
        User user, DynamicRole dynamicRole, UserRole.AssignmentScope scope,
        Department department, Project project);

    @Query("SELECT COUNT(ur) > 0 FROM UserRole ur WHERE ur.isActive = true AND " +
           "ur.project = :project AND " +
           "(ur.user = :user OR " +
           "(ur.department IS NOT NULL AND ur.department IN " +
           "(SELECT urd.department FROM UserRole urd WHERE urd.user = :user AND urd.isActive = true AND urd.department IS NOT NULL)))")
    boolean hasUserOrDepartmentAccessToProject(@Param("user") User user, @Param("project") Project project);

    @Query("SELECT COUNT(ur) > 0 FROM UserRole ur WHERE ur.isActive = true AND " +
           "ur.project = :project AND ur.user = :user")
    boolean hasDirectProjectAccess(@Param("user") User user, @Param("project") Project project);
}
