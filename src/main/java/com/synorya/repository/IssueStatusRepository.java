package com.synorya.repository;

import com.synorya.model.IssueStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface IssueStatusRepository extends JpaRepository<IssueStatus, Long> {

    Optional<IssueStatus> findByName(String name);

    List<IssueStatus> findByIsActiveTrueOrderByDisplayOrder();

    @Query("SELECT s FROM IssueStatus s WHERE s.isActive = true ORDER BY s.displayOrder")
    List<IssueStatus> findAllActiveOrderByDisplayOrder();

    @Query("SELECT s FROM IssueStatus s WHERE s.isFinal = true AND s.isActive = true")
    List<IssueStatus> findAllFinalStatuses();

    boolean existsByName(String name);

    @Query("SELECT COALESCE(MAX(s.displayOrder), 0) FROM IssueStatus s")
    Integer findMaxDisplayOrder();
}
