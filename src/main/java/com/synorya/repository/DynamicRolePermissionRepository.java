package com.synorya.repository;

import com.synorya.model.DynamicRolePermission;
import com.synorya.model.DynamicRole;
import com.synorya.model.DynamicPermission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DynamicRolePermissionRepository extends JpaRepository<DynamicRolePermission, Long> {

    List<DynamicRolePermission> findByRoleAndIsActiveTrue(DynamicRole role);

    List<DynamicRolePermission> findByPermissionAndIsActiveTrue(DynamicPermission permission);

    Optional<DynamicRolePermission> findByRoleAndPermissionAndIsActiveTrue(DynamicRole role, DynamicPermission permission);

    boolean existsByRoleAndPermissionAndIsActiveTrue(DynamicRole role, DynamicPermission permission);

    @Query("SELECT rp FROM DynamicRolePermission rp WHERE rp.role.id = :roleId AND rp.isActive = true")
    List<DynamicRolePermission> findActiveByRoleId(@Param("roleId") Long roleId);

    @Query("SELECT rp FROM DynamicRolePermission rp WHERE rp.permission.id = :permissionId AND rp.isActive = true")
    List<DynamicRolePermission> findActiveByPermissionId(@Param("permissionId") Long permissionId);

    @Query("SELECT rp FROM DynamicRolePermission rp WHERE rp.role.id IN :roleIds AND rp.isActive = true")
    List<DynamicRolePermission> findActiveByRoleIds(@Param("roleIds") List<Long> roleIds);

    void deleteByRoleAndPermission(DynamicRole role, DynamicPermission permission);
}
