package com.rv.task.controller;

import com.rv.task.models.Status;
import com.rv.task.models.dtos.PagedTaskResponse;
import com.rv.task.models.dtos.TaskRequest;
import com.rv.task.models.dtos.TaskResponse;
import com.rv.task.models.dtos.UpdateTaskRequest;
import com.rv.task.services.TaskService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/tasks")
@RequiredArgsConstructor
public class TaskController {


    private final TaskService service;


    @PostMapping
    public ResponseEntity<TaskResponse> create(@Valid @RequestBody TaskRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.createTask(req));
    }

    @GetMapping("/{id}")
    public TaskResponse get(@PathVariable String id) {
        return service.getById(id);
    }

    @PutMapping("/{id}")
    public TaskResponse update(@PathVariable String id, @RequestBody UpdateTaskRequest req) {
        return service.update(id, req);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public PagedTaskResponse getAll(
            @RequestParam(required = false) Status status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return service.getAll(status, page, size);
    }

}
