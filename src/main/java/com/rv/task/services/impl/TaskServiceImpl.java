package com.rv.task.services.impl;

import com.rv.task.exception.BadRequestException;
import com.rv.task.exception.TaskNotFoundException;
import com.rv.task.models.Status;
import com.rv.task.models.Task;
import com.rv.task.models.dtos.PagedTaskResponse;
import com.rv.task.models.dtos.TaskRequest;
import com.rv.task.models.dtos.TaskResponse;
import com.rv.task.models.dtos.UpdateTaskRequest;
import com.rv.task.repositories.TaskRepository;
import com.rv.task.services.TaskService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

import static com.rv.task.utils.TaskMapper.toTaskEntity;

@Service
@RequiredArgsConstructor
@Slf4j
public class TaskServiceImpl implements TaskService {

    private final TaskRepository taskRepository;

    @Override
    public TaskResponse createTask(TaskRequest request) {
        log.info("Creating request with title: {}", request.getTitle());
        Task savedTask = taskRepository.save(toTaskEntity(request));
        log.info("Task created with id: {}", savedTask.getId());
        return TaskResponse.from(savedTask);
    }

    @Override
    public TaskResponse getById(String id) {
        return TaskResponse.from(findTaskById(id));
    }

    @Override
    public TaskResponse update(String id, UpdateTaskRequest request) {
        Task task = findTaskById(id);

        if (request.getTitle() != null) task.setTitle(request.getTitle());
        if (request.getDescription() != null) task.setDescription(request.getDescription());
        if (request.getStatus() != null) task.setStatus(request.getStatus());
        if (request.getDueDate() != null) {
            if (request.getDueDate().isBefore(LocalDate.now())) {
                throw new BadRequestException("Due date must be in the future");
            }
            task.setDueDate(request.getDueDate());
        }

        return TaskResponse.from(taskRepository.save(task));
    }

    @Override
    public void delete(String id) {
        taskRepository.delete(findTaskById(id));
    }

    @Override
    public PagedTaskResponse getAll(Status status, int page, int size) {
        if (page < 0) {
            throw new BadRequestException("Page index must not be negative");
        }
        if (size < 1) {
            throw new BadRequestException("Page size must be at least 1");
        }

        Pageable pageable = PageRequest.of(page, size);
        Page<Task> taskPage = status == null
                ? taskRepository.findAll(pageable)
                : taskRepository.findByStatus(status, pageable);

        return PagedTaskResponse.builder()
                .content(taskPage.getContent().stream().map(TaskResponse::from).toList())
                .page(taskPage.getNumber())
                .size(taskPage.getSize())
                .totalElements(taskPage.getTotalElements())
                .totalPages(taskPage.getTotalPages())
                .build();
    }

    private Task findTaskById(String id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(id));
    }
}
