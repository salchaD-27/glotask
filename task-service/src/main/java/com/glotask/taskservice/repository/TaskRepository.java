package com.glotask.taskservice.repository;

import com.glotask.taskservice.model.Task;
import com.glotask.taskservice.model.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TaskRepository extends JpaRepository<Task, Long> {
    List<Task> findAllByUserId(Long userId);
    Optional<Task> findByIdAndUserId(Long id, Long userId);
    List<Task> findAllByUserIdAndStatus(Long userId, TaskStatus status);
}
