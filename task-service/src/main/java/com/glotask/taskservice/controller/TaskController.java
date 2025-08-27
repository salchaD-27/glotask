package com.glotask.taskservice.controller;

import com.glotask.taskservice.model.Task;
import com.glotask.taskservice.model.TaskStatus;
import com.glotask.taskservice.service.TaskService;
import com.glotask.taskservice.repository.UserRepository;
import com.glotask.taskservice.model.User;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.userdetails.UsernameNotFoundException;


import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService service;
    private final UserRepository userRepository;

    public TaskController(TaskService service, UserRepository userRepository) {
        this.service = service;
        this.userRepository = userRepository;
    }

    private Long userId(Authentication auth) {
        String email = auth.getName(); // get email from auth
        // set by JwtAuthenticationFilter
        // return (Long) auth.getPrincipal();
        return userRepository.findByEmail(email)
                         .orElseThrow(() -> new UsernameNotFoundException(email))
                         .getId();
    }

    @GetMapping
    public List<Task> list(Authentication auth,
                           @RequestParam(value = "status", required = false) TaskStatus status) {
        Long uid = userId(auth);
        if (status != null) return service.listByStatus(uid, status);
        return service.list(uid);
    }

    @PostMapping
    public ResponseEntity<Task> create(Authentication auth, @Valid @RequestBody Task task) {
        Long uid = userId(auth);
        Task created = service.create(uid, task);
        return ResponseEntity.created(URI.create("/api/tasks/" + created.getId())).body(created);
    }

    @GetMapping("/{id}")
    public Task get(Authentication auth, @PathVariable Long id) {
        return service.getOwned(userId(auth), id);
    }

    @PutMapping("/{id}")
    public Task update(Authentication auth, @PathVariable Long id, @RequestBody Task updates) {
        return service.update(userId(auth), id, updates);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(Authentication auth, @PathVariable Long id) {
        service.delete(userId(auth), id);
        return ResponseEntity.noContent().build();
    }
}
