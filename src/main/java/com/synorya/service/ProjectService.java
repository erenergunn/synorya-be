package com.synorya.service;

import com.synorya.model.Project;
import com.synorya.model.ProjectStatus;
import com.synorya.model.User;
import com.synorya.repository.ProjectRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ProjectService {

    @Autowired
    private ProjectRepository projectRepository;

    public Project createProject(Project project) {
        return projectRepository.save(project);
    }

    public Optional<Project> findById(Long id) {
        return projectRepository.findById(id);
    }

    public Optional<Project> findByKey(String key) {
        return projectRepository.findByKey(key);
    }

    public List<Project> findAll() {
        return projectRepository.findAll();
    }

    public List<Project> findByStatus(ProjectStatus status) {
        return projectRepository.findByStatus(status);
    }

    public List<Project> findByLead(User lead) {
        return projectRepository.findByLead(lead);
    }

    public List<Project> findProjectsByUserInvolvement(User user) {
        return projectRepository.findByUserInvolvement(user);
    }

    public List<Project> searchProjects(ProjectStatus status, String searchTerm) {
        return projectRepository.findByStatusAndSearchTerm(status, searchTerm);
    }

    public boolean existsByKey(String key) {
        return projectRepository.existsByKey(key);
    }

    public boolean existsByName(String name) {
        return projectRepository.existsByName(name);
    }

    public Project updateProject(Project project) {
        return projectRepository.save(project);
    }

    public void deleteProject(Long id) {
        projectRepository.deleteById(id);
    }

    public Project archiveProject(Long id) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Project not found with id: " + id));
        project.setStatus(ProjectStatus.ARCHIVED);
        return projectRepository.save(project);
    }

    public Project addMemberToProject(Long projectId, User user) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new RuntimeException("Project not found with id: " + projectId));
        project.addMember(user);
        return projectRepository.save(project);
    }

    public Project removeMemberFromProject(Long projectId, User user) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new RuntimeException("Project not found with id: " + projectId));
        project.removeMember(user);
        return projectRepository.save(project);
    }
}
