package com.synorya.service;

import com.synorya.model.IssueStatus;
import com.synorya.repository.IssueStatusRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class IssueStatusService {

    @Autowired
    private IssueStatusRepository issueStatusRepository;

    public List<IssueStatus> getAllActiveStatuses() {
        return issueStatusRepository.findByIsActiveTrueOrderByDisplayOrder();
    }

    public List<IssueStatus> getAllStatuses() {
        return issueStatusRepository.findAll();
    }

    public Optional<IssueStatus> getStatusById(Long id) {
        return issueStatusRepository.findById(id);
    }

    public Optional<IssueStatus> getStatusByName(String name) {
        return issueStatusRepository.findByName(name);
    }

    public IssueStatus createStatus(String name, String description, String color, Integer displayOrder) {
        if (issueStatusRepository.existsByName(name)) {
            throw new IllegalArgumentException("Status with name '" + name + "' already exists");
        }

        if (displayOrder == null) {
            displayOrder = issueStatusRepository.findMaxDisplayOrder() + 1;
        }

        IssueStatus status = new IssueStatus(name, description, color, displayOrder);
        return issueStatusRepository.save(status);
    }

    public IssueStatus updateStatus(Long id, String name, String description, String color,
                                   Integer displayOrder, Boolean isActive, Boolean isFinal) {
        IssueStatus status = issueStatusRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Status not found with id: " + id));

        // Check if name is being changed and if new name already exists
        if (!status.getName().equals(name) && issueStatusRepository.existsByName(name)) {
            throw new IllegalArgumentException("Status with name '" + name + "' already exists");
        }

        status.setName(name);
        status.setDescription(description);
        status.setColor(color);
        status.setDisplayOrder(displayOrder);
        status.setIsActive(isActive);
        status.setIsFinal(isFinal);

        return issueStatusRepository.save(status);
    }

    public void deleteStatus(Long id) {
        IssueStatus status = issueStatusRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Status not found with id: " + id));

        // Check if status is being used by any issues
        if (!status.getIssues().isEmpty()) {
            throw new IllegalStateException("Cannot delete status that is being used by issues");
        }

        issueStatusRepository.delete(status);
    }

    public IssueStatus getDefaultStatus() {
        // Return the first active status as default, or create one if none exists
        List<IssueStatus> activeStatuses = getAllActiveStatuses();
        if (!activeStatuses.isEmpty()) {
            return activeStatuses.get(0);
        }

        // Create default statuses if none exist
        return createDefaultStatuses().get(0);
    }

    public List<IssueStatus> createDefaultStatuses() {
        List<IssueStatus> defaultStatuses = List.of(
            new IssueStatus("To Do", "Tasks that need to be started", "#6B7280", 1),
            new IssueStatus("In Progress", "Tasks currently being worked on", "#3B82F6", 2),
            new IssueStatus("In Review", "Tasks waiting for review", "#F59E0B", 3),
            new IssueStatus("Done", "Completed tasks", "#10B981", 4)
        );

        // Set the last status as final
        defaultStatuses.get(defaultStatuses.size() - 1).setIsFinal(true);

        return issueStatusRepository.saveAll(defaultStatuses);
    }

    public List<IssueStatus> getFinalStatuses() {
        return issueStatusRepository.findAllFinalStatuses();
    }
}
