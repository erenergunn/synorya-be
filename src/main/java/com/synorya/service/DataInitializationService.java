package com.synorya.service;

import com.synorya.model.*;
import com.synorya.repository.DynamicRoleRepository;
import com.synorya.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class DataInitializationService implements CommandLineRunner {

    @Autowired
    private DepartmentService departmentService;

    @Autowired
    private UserService userService;

    @Autowired
    private UserRoleService userRoleService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private DynamicRoleRepository dynamicRoleRepository;

    @Override
    public void run(String... args) throws Exception {
        initializeDefaultDepartments();
        initializeDefaultAdminUser();
    }

    private void initializeDefaultDepartments() {
        // Create root departments if they don't exist
        if (!departmentService.departmentExists("Human Resources")) {
            Department hr = departmentService.createDepartment("Human Resources",
                "Manages employee relations, recruitment, and company policies", null);

            // Create HR sub-departments
            departmentService.createDepartment("Recruitment", "Handles hiring and onboarding", hr);
            departmentService.createDepartment("Employee Relations", "Manages employee satisfaction and relations", hr);
        }

        if (!departmentService.departmentExists("Information Technology")) {
            Department it = departmentService.createDepartment("Information Technology",
                "Manages company technology infrastructure and software development", null);

            // Create IT sub-departments
            departmentService.createDepartment("Software Development", "Develops and maintains software applications", it);
            departmentService.createDepartment("Infrastructure", "Manages servers, networks, and IT infrastructure", it);
            departmentService.createDepartment("Help Desk", "Provides technical support to employees", it);
        }

        if (!departmentService.departmentExists("Marketing")) {
            Department marketing = departmentService.createDepartment("Marketing",
                "Manages company marketing and promotional activities", null);

            // Create Marketing sub-departments
            departmentService.createDepartment("Digital Marketing", "Manages online marketing campaigns", marketing);
            departmentService.createDepartment("Content Marketing", "Creates and manages marketing content", marketing);
            departmentService.createDepartment("Market Research", "Conducts market analysis and research", marketing);
        }

        if (!departmentService.departmentExists("Finance")) {
            Department finance = departmentService.createDepartment("Finance",
                "Manages company finances, accounting, and budgeting", null);

            // Create Finance sub-departments
            departmentService.createDepartment("Accounting", "Handles bookkeeping and financial records", finance);
            departmentService.createDepartment("Budgeting", "Manages budget planning and analysis", finance);
        }

        if (!departmentService.departmentExists("Operations")) {
            Department operations = departmentService.createDepartment("Operations",
                "Manages day-to-day business operations", null);

            // Create Operations sub-departments
            departmentService.createDepartment("Supply Chain", "Manages procurement and logistics", operations);
            departmentService.createDepartment("Quality Assurance", "Ensures product and service quality", operations);
        }
    }

    private void initializeDefaultAdminUser() {
        // Create default admin user if it doesn't exist
        if (!userRepository.existsByUsername("admin")) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setEmail("admin@synorya.com");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setFirstName("System");
            admin.setLastName("Administrator");
            admin.setRole(Role.ADMIN);
            admin.setEnabled(true);

            User savedAdmin = userRepository.save(admin);

            // Assign System Administrator role by code
            DynamicRole adminRole = findRoleByCode("SYSTEM_ADMIN");
            if (adminRole != null) {
                userRoleService.assignUserRoleForSystemInit(
                    savedAdmin.getId(),           // userId
                    adminRole.getId(),           // roleId
                    UserRole.AssignmentScope.GLOBAL, // scope
                    null,                        // departmentId
                    null,                        // projectId
                    false,                       // inheritToSubDepartments
                    null,                        // validUntil
                    "System initialization"      // notes
                );
            }
        }

        // Create default manager users for each department
        createDefaultManagerIfNotExists("hr.manager", "hr.manager@synorya.com", "HR", "Manager", "Human Resources");
        createDefaultManagerIfNotExists("it.manager", "it.manager@synorya.com", "IT", "Manager", "Information Technology");
        createDefaultManagerIfNotExists("marketing.manager", "marketing.manager@synorya.com", "Marketing", "Manager", "Marketing");
        createDefaultManagerIfNotExists("finance.manager", "finance.manager@synorya.com", "Finance", "Manager", "Finance");
        createDefaultManagerIfNotExists("operations.manager", "operations.manager@synorya.com", "Operations", "Manager", "Operations");
    }

    private void createDefaultManagerIfNotExists(String username, String email, String firstName, String lastName, String departmentName) {
        if (!userRepository.existsByUsername(username)) {
            User manager = new User();
            manager.setUsername(username);
            manager.setEmail(email);
            manager.setPassword(passwordEncoder.encode("manager123"));
            manager.setFirstName(firstName);
            manager.setLastName(lastName);
            manager.setRole(Role.USER);  // Temel role: USER, gerçek yetkiler Dynamic Role'den gelecek
            manager.setEnabled(true);

            User savedManager = userRepository.save(manager);

            // Dynamic Role ile gerçek yetkileri ata
            departmentService.findByName(departmentName).ifPresent(department -> {
                try {
                    DynamicRole managerRole = findRoleByCode("DEPARTMENT_MANAGER");
                    if (managerRole != null) {
                        userRoleService.assignUserRoleForSystemInit(
                            savedManager.getId(),
                            managerRole.getId(),
                            UserRole.AssignmentScope.DEPARTMENT,
                            department.getId(),
                            null,
                            true,
                            null,
                            "System initialization - Department Manager role"
                        );
                    }
                } catch (Exception e) {
                    System.err.println("Error assigning manager role: " + e.getMessage());
                }
            });
        }
    }

    private DynamicRole findRoleByCode(String roleCode) {
        return dynamicRoleRepository.findByCodeAndIsActiveTrue(roleCode).orElse(null);
    }
}
