package com.synorya.repository;

import com.synorya.model.Comment;
import com.synorya.model.Issue;
import com.synorya.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CommentRepository extends JpaRepository<Comment, Long> {
    
    List<Comment> findByIssueOrderByCreatedAtAsc(Issue issue);
    
    List<Comment> findByAuthor(User author);
    
    Long countByIssue(Issue issue);
}
