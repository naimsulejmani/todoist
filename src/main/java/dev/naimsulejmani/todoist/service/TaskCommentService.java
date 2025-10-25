package dev.naimsulejmani.todoist.service;

import dev.naimsulejmani.todoist.domain.TaskComment;
import dev.naimsulejmani.todoist.repository.TaskCommentRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TaskCommentService {
    private final TaskCommentRepository taskCommentRepository;

    public List<TaskComment> findByTaskId(Long taskId) {
        return taskCommentRepository.findByTaskIdAndActiveTrueOrderByCreatedAtDesc(taskId);
    }

    public TaskComment findById(Long id) {
        return taskCommentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Comment not found with id: " + id));
    }

    public long countByTaskId(Long taskId) {
        return taskCommentRepository.countByTaskIdAndActiveTrue(taskId);
    }

    @Transactional
    public TaskComment create(TaskComment comment) {
        return taskCommentRepository.save(comment);
    }

    @Transactional
    public void delete(Long id) {
        TaskComment comment = findById(id);
        comment.setActive(false);
        taskCommentRepository.save(comment);
    }
}

