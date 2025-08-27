package com.glotask.taskservice.service;

import com.glotask.taskservice.model.Task;
import com.glotask.taskservice.model.TaskStatus;
import com.glotask.taskservice.repository.TaskRepository;
import com.glotask.taskservice.web.NotFoundException;
import com.glotask.taskservice.web.ForbiddenException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class TaskService {

    private final TaskRepository repo;

    public TaskService(TaskRepository repo) {
        this.repo = repo;
    }

    public List<Task> list(Long userId) {
        return repo.findAllByUserId(userId);
    }

    public List<Task> listByStatus(Long userId, TaskStatus status) {
        return repo.findAllByUserIdAndStatus(userId, status);
    }

    @Transactional
    public Task create(Long userId, Task task) {
        task.setId(null);
        task.setUserId(userId);
        return repo.save(task);
    }

    public Task getOwned(Long userId, Long taskId) {
        return repo.findById(taskId)
                .map(task -> {
                    if (!task.getUserId().equals(userId)) throw new ForbiddenException("You don't own this task");
                    return task;
                })
                .orElseThrow(() -> new NotFoundException("Task not found"));
    }

    @Transactional
    public Task update(Long userId, Long id, Task updates) {
        Task existing = getOwned(userId, id);

        if (updates.getTitle() != null) existing.setTitle(updates.getTitle());
        if (updates.getDescription() != null) existing.setDescription(updates.getDescription());
        if (updates.getStatus() != null) existing.setStatus(updates.getStatus());
        if (updates.getPriority() != null) existing.setPriority(updates.getPriority());
        if (updates.getDueDate() != null) existing.setDueDate(updates.getDueDate());

        // simple automatic overdue rule
        LocalDate due = existing.getDueDate();
        if (due != null && due.isBefore(LocalDate.now()) && existing.getStatus() != TaskStatus.DONE) {
            existing.setStatus(TaskStatus.OVERDUE);
        }

        return repo.save(existing);
    }

    @Transactional
    public void delete(Long userId, Long id) {
        Task existing = getOwned(userId, id);
        repo.delete(existing);
    }
}
