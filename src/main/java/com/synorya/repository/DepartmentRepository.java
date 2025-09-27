package com.synorya.repository;

import com.synorya.model.Department;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DepartmentRepository extends JpaRepository<Department, Long> {

    Optional<Department> findByName(String name);

    List<Department> findByParentDepartmentIsNull();

    List<Department> findByParentDepartment(Department parentDepartment);

    @Query("SELECT d FROM Department d WHERE d.parentDepartment.id = :parentId")
    List<Department> findByParentDepartmentId(@Param("parentId") Long parentId);

    @Query("SELECT d FROM Department d WHERE d.name LIKE %:name%")
    List<Department> findByNameContaining(@Param("name") String name);

    @Query(value = "WITH RECURSIVE dept_hierarchy AS (" +
           "SELECT d.id, d.name, d.description, d.parent_department_id, 0 as level " +
           "FROM departments d WHERE d.id = :departmentId " +
           "UNION ALL " +
           "SELECT d.id, d.name, d.description, d.parent_department_id, dh.level + 1 " +
           "FROM departments d " +
           "INNER JOIN dept_hierarchy dh ON d.parent_department_id = dh.id) " +
           "SELECT * FROM departments WHERE id IN (SELECT id FROM dept_hierarchy)",
           nativeQuery = true)
    List<Department> findDepartmentHierarchy(@Param("departmentId") Long departmentId);
}
