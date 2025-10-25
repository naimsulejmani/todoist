package dev.naimsulejmani.todoist.repository;

import dev.naimsulejmani.todoist.domain.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {
    List<Project> findByActiveTrue();
    List<Project> findByActiveTrueOrderByCreatedAtDesc();
}

