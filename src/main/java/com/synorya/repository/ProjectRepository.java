package com.synorya.repository;

import com.synorya.model.Project;
import com.synorya.model.ProjectStatus;
import com.synorya.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {
    
    Optional<Project> findByKey(String key);
    
    Boolean existsByKey(String key);
    
    Boolean existsByName(String name);
    
    List<Project> findByStatus(ProjectStatus status);
    
    List<Project> findByLead(User lead);
    
    @Query("SELECT p FROM Project p WHERE p.lead = :user OR :user MEMBER OF p.members")
    List<Project> findByUserInvolvement(@Param("user") User user);
    
    @Query("SELECT p FROM Project p WHERE p.status = :status AND " +
           "(LOWER(p.name) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(p.key) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(p.description) LIKE LOWER(CONCAT('%', :search, '%')))")
    List<Project> findByStatusAndSearchTerm(@Param("status") ProjectStatus status, @Param("search") String search);
}
