package com.synorya.repository;

import com.synorya.model.DynamicPermission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public interface DynamicPermissionRepository extends JpaRepository<DynamicPermission, Long> {

    Optional<DynamicPermission> findByNameAndIsActiveTrue(String name);

    List<DynamicPermission> findByIsActiveTrueOrderByCategory();

    List<DynamicPermission> findByCategoryAndIsActiveTrue(String category);

    List<DynamicPermission> findByIsSystemPermissionTrue();

    @Query("SELECT p FROM DynamicPermission p WHERE p.name LIKE %:name% AND p.isActive = true")
    List<DynamicPermission> findByNameContainingAndIsActiveTrue(@Param("name") String name);

    boolean existsByNameAndIsActiveTrue(String name);

    @Query("SELECT DISTINCT p FROM DynamicPermission p " +
           "JOIN p.rolePermissions rp " +
           "JOIN rp.role r " +
           "WHERE r.id = :roleId AND rp.isActive = true AND p.isActive = true")
    List<DynamicPermission> findPermissionsByRoleId(@Param("roleId") Long roleId);

    @Query("SELECT DISTINCT p FROM DynamicPermission p " +
           "JOIN p.rolePermissions rp " +
           "JOIN rp.role r " +
           "WHERE r.id IN :roleIds AND rp.isActive = true AND p.isActive = true")
    Set<DynamicPermission> findPermissionsByRoleIds(@Param("roleIds") List<Long> roleIds);

    @Query("SELECT DISTINCT p.category FROM DynamicPermission p WHERE p.isActive = true ORDER BY p.category")
    List<String> findAllCategories();
}
