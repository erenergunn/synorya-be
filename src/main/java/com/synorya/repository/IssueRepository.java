package com.synorya.repository;

import com.synorya.model.Issue;
import com.synorya.model.IssueStatus;
import com.synorya.model.Priority;
import com.synorya.model.Project;
import com.synorya.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface IssueRepository extends JpaRepository<Issue, Long> {
    
    List<Issue> findByProject(Project project);
    
    Page<Issue> findByProject(Project project, Pageable pageable);
    
    List<Issue> findByAssignee(User assignee);
    
    Page<Issue> findByAssignee(User assignee, Pageable pageable);
    
    List<Issue> findByReporter(User reporter);
    
    List<Issue> findByStatus(IssueStatus status);
    
    Page<Issue> findByProjectOrderByCreatedAtDesc(Project project, Pageable pageable);

    Page<Issue> findByAssigneeOrderByCreatedAtDesc(User assignee, Pageable pageable);

    Page<Issue> findByReporterOrderByCreatedAtDesc(User reporter, Pageable pageable);

    List<Issue> findByProjectAndStatus(Project project, IssueStatus status);
    
    List<Issue> findByProjectAndPriority(Project project, Priority priority);

    List<Issue> findByDueDateBefore(LocalDate date);
    
    @Query("SELECT i FROM Issue i WHERE i.project = :project AND i.assignee IS NULL")
    List<Issue> findUnassignedIssuesByProject(@Param("project") Project project);

    @Query("SELECT COUNT(i) FROM Issue i WHERE i.project = :project AND i.status = :status")
    long countByProjectAndStatus(@Param("project") Project project, @Param("status") IssueStatus status);
}
