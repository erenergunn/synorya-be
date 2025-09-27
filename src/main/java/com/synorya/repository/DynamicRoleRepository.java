package com.synorya.repository;

import com.synorya.model.DynamicRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface DynamicRoleRepository extends JpaRepository<DynamicRole, Long> {

    Optional<DynamicRole> findByCodeAndIsActiveTrue(String code);

    Optional<DynamicRole> findByNameAndIsActiveTrue(String name);

    List<DynamicRole> findByIsActiveTrueOrderByName();

    List<DynamicRole> findByIsSystemRoleTrue();

    List<DynamicRole> findByScopeTypeAndIsActiveTrue(DynamicRole.RoleScopeType scopeType);

    @Query("SELECT r FROM DynamicRole r WHERE r.isActive = true AND " +
           "(r.scopeType = 'GLOBAL' OR r.scopeType = :scopeType OR r.scopeType = 'BOTH')")
    List<DynamicRole> findRolesByScopeType(@Param("scopeType") DynamicRole.RoleScopeType scopeType);

    @Query("SELECT r FROM DynamicRole r WHERE r.name LIKE %:name% AND r.isActive = true")
    List<DynamicRole> findByNameContainingAndIsActiveTrue(@Param("name") String name);

    boolean existsByCodeAndIsActiveTrue(String code);

    boolean existsByNameAndIsActiveTrue(String name);

    @Query("SELECT DISTINCT r FROM DynamicRole r " +
           "JOIN r.userAssignments ua " +
           "WHERE ua.user.id = :userId AND ua.isActive = true")
    List<DynamicRole> findRolesByUserId(@Param("userId") Long userId);

    @Query("SELECT DISTINCT r FROM DynamicRole r " +
           "JOIN r.userAssignments ua " +
           "WHERE ua.user.id = :userId AND r.code = :roleCode AND ua.isActive = true " +
           "AND (ua.validFrom IS NULL OR ua.validFrom <= :now) " +
           "AND (ua.validUntil IS NULL OR ua.validUntil > :now)")
    boolean existsUserRoleByCode(@Param("userId") Long userId, @Param("roleCode") String roleCode, @Param("now") LocalDateTime now);

    @Query("SELECT DISTINCT r FROM DynamicRole r " +
           "JOIN r.userAssignments ua " +
           "WHERE (ua.user.id = :userId OR ua.department.id = :departmentId) " +
           "AND r.code = :roleCode AND ua.isActive = true " +
           "AND (ua.validFrom IS NULL OR ua.validFrom <= :now) " +
           "AND (ua.validUntil IS NULL OR ua.validUntil > :now)")
    boolean existsUserOrDepartmentRoleByCode(@Param("userId") Long userId, @Param("departmentId") Long departmentId,
                                           @Param("roleCode") String roleCode, @Param("now") LocalDateTime now);
}
