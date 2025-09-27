package com.synorya.service;

import com.synorya.model.Department;
import com.synorya.repository.DepartmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class DepartmentService {

    @Autowired
    private DepartmentRepository departmentRepository;

    public List<Department> findAll() {
        return departmentRepository.findAll();
    }

    public Optional<Department> findById(Long id) {
        return departmentRepository.findById(id);
    }

    public Optional<Department> findByName(String name) {
        return departmentRepository.findByName(name);
    }

    public List<Department> findRootDepartments() {
        return departmentRepository.findByParentDepartmentIsNull();
    }

    public List<Department> findSubDepartments(Department parentDepartment) {
        return departmentRepository.findByParentDepartment(parentDepartment);
    }

    public List<Department> findByNameContaining(String name) {
        return departmentRepository.findByNameContaining(name);
    }

    public Department save(Department department) {
        return departmentRepository.save(department);
    }

    public Department createDepartment(String name, String description, Department parentDepartment) {
        Department department = new Department(name, description);
        department.setParentDepartment(parentDepartment);
        return departmentRepository.save(department);
    }

    public Department updateDepartment(Long id, String name, String description, Department parentDepartment) {
        Optional<Department> existingDept = departmentRepository.findById(id);
        if (existingDept.isPresent()) {
            Department department = existingDept.get();
            department.setName(name);
            department.setDescription(description);
            department.setParentDepartment(parentDepartment);
            return departmentRepository.save(department);
        }
        throw new RuntimeException("Department not found with id: " + id);
    }

    public void deleteDepartment(Long id) {
        if (departmentRepository.existsById(id)) {
            departmentRepository.deleteById(id);
        } else {
            throw new RuntimeException("Department not found with id: " + id);
        }
    }

    public boolean departmentExists(String name) {
        return departmentRepository.findByName(name).isPresent();
    }

    public List<Department> getDepartmentHierarchy(Long departmentId) {
        return departmentRepository.findDepartmentHierarchy(departmentId);
    }

    public boolean isValidParentChild(Department parent, Department child) {
        if (parent == null) {
            return true; // Root department
        }

        // Prevent circular references
        Department current = parent;
        while (current != null) {
            if (current.getId().equals(child.getId())) {
                return false;
            }
            current = current.getParentDepartment();
        }
        return true;
    }
}
