package dev.naimsulejmani.todoist.service;

import dev.naimsulejmani.todoist.domain.Task;
import dev.naimsulejmani.todoist.repository.TaskRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TaskService {
    private final TaskRepository taskRepository;

    public List<Task> findAll() {
        return taskRepository.findAll();
    }

    public List<Task> findByBoardId(Long boardId) {
        return taskRepository.findByBoardIdAndActiveTrue(boardId);
    }

    public List<Task> findByColumnId(Long columnId) {
        return taskRepository.findByColumnIdAndActiveTrue(columnId);
    }

    public List<Task> findByAssignedUserId(Long userId) {
        return taskRepository.findByAssignedUserIdAndActiveTrue(userId);
    }

    public List<Task> findByCreatedById(Long userId) {
        return taskRepository.findByCreatedByIdAndActiveTrue(userId);
    }

    public Task findById(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Task not found with id: " + id));
    }

    @Transactional
    public Task create(Task task) {
        return taskRepository.save(task);
    }

    @Transactional
    public Task update(Long id, Task task) {
        Task existing = findById(id);
        existing.setTitle(task.getTitle());
        existing.setDescription(task.getDescription());
        existing.setPriority(task.getPriority());
        existing.setColumn(task.getColumn());
        existing.setAssignedUser(task.getAssignedUser());
        existing.setDueDate(task.getDueDate());
        existing.setActive(task.getActive());
        return taskRepository.save(existing);
    }

    @Transactional
    public Task moveToColumn(Long taskId, Long columnId) {
        Task task = findById(taskId);
        BoardColumnService columnService = new BoardColumnService(null);
        task.setColumn(columnService.findById(columnId));
        return taskRepository.save(task);
    }

    @Transactional
    public void delete(Long id) {
        Task task = findById(id);
        task.setActive(false);
        taskRepository.save(task);
    }
}

