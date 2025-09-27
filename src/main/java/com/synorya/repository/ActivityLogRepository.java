package com.synorya.repository;

import com.synorya.model.ActivityLog;
import com.synorya.model.ActivityType;
import com.synorya.model.Issue;
import com.synorya.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ActivityLogRepository extends JpaRepository<ActivityLog, Long> {
    
    List<ActivityLog> findByIssueOrderByCreatedAtDesc(Issue issue);
    
    List<ActivityLog> findByUser(User user);
    
    List<ActivityLog> findByActivityType(ActivityType activityType);
    
    List<ActivityLog> findByIssueAndActivityType(Issue issue, ActivityType activityType);
}
