package dev.naimsulejmani.todoist.service;

import dev.naimsulejmani.todoist.domain.Project;
import dev.naimsulejmani.todoist.repository.ProjectRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProjectService {
    private final ProjectRepository projectRepository;

    public List<Project> findAll() {
        return projectRepository.findAll();
    }

    public List<Project> findAllActive() {
        return projectRepository.findByActiveTrueOrderByCreatedAtDesc();
    }

    public Project findById(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Project not found with id: " + id));
    }

    @Transactional
    public Project create(Project project) {
        return projectRepository.save(project);
    }

    @Transactional
    public Project update(Long id, Project project) {
        Project existing = findById(id);
        existing.setName(project.getName());
        existing.setDescription(project.getDescription());
        existing.setActive(project.getActive());
        return projectRepository.save(existing);
    }

    @Transactional
    public void delete(Long id) {
        Project project = findById(id);
        project.setActive(false);
        projectRepository.save(project);
    }
}

