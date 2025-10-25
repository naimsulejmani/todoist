package dev.naimsulejmani.todoist.repository;

import dev.naimsulejmani.todoist.domain.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {
    List<Task> findByBoardIdAndActiveTrue(Long boardId);
    List<Task> findByColumnIdAndActiveTrue(Long columnId);
    List<Task> findByAssignedUserIdAndActiveTrue(Long userId);
    List<Task> findByCreatedByIdAndActiveTrue(Long userId);
    List<Task> findByBoardIdAndColumnIdAndActiveTrue(Long boardId, Long columnId);
}

