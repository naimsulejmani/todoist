package dev.naimsulejmani.todoist.repository;

import dev.naimsulejmani.todoist.domain.TaskComment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TaskCommentRepository extends JpaRepository<TaskComment, Long> {
    List<TaskComment> findByTaskIdAndActiveTrueOrderByCreatedAtDesc(Long taskId);
    List<TaskComment> findByTaskIdOrderByCreatedAtDesc(Long taskId);
    long countByTaskIdAndActiveTrue(Long taskId);
}

