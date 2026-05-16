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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {


    @Mock
    private TaskRepository taskRepository;

    @InjectMocks
    private TaskServiceImpl taskService;

    @Test
    void shouldCreateTaskWithDefaultStatusAndReturnSavedTask() {
        //Arrange
        TaskRequest taskRequest = new TaskRequest(
                "Test Task",
                "saved task",
                Status.PENDING,
                LocalDate.of(2026, 6, 1)
        );

        Task savedTask = new Task();
        savedTask.setId("1");
        savedTask.setTitle("Test Task");
        savedTask.setDueDate(LocalDate.of(2026, 6, 1));
        savedTask.setStatus(Status.PENDING);

        when(taskRepository.save(any(Task.class))).thenReturn(savedTask);

        //act
        TaskResponse result = taskService.createTask(taskRequest);

        //assert
        assertNotNull(result);
        assertEquals("1", result.getId());
        assertEquals("Test Task", result.getTitle());
        assertEquals(Status.PENDING, result.getStatus());

    }

    @Test
    void shouldReturnTaskById() {
        Task task = new Task();
        task.setId("1");
        task.setTitle("Test Task");

        when(taskRepository.findById("1")).thenReturn(Optional.of(task));

        TaskResponse result = taskService.getById("1");

        assertEquals("1", result.getId());
        assertEquals("Test Task", result.getTitle());
    }

    @Test
    void shouldThrowTaskExceptionWhenTaskNotFound() {
        String taskId = "99";

        when(taskRepository.findById(taskId)).thenReturn(Optional.empty());

        TaskNotFoundException exception = assertThrows(
                TaskNotFoundException.class,
                () -> taskService.getById(taskId)
        );

        assertEquals("Task not found with id: 99", exception.getMessage());
        verify(taskRepository).findById(taskId);
    }

    @Test
    void shouldUpdateTaskTitle() {
        Task existing = new Task();
        existing.setId("1");
        existing.setTitle("Old");

        when(taskRepository.findById("1")).thenReturn(Optional.of(existing));
        when(taskRepository.save(any(Task.class))).thenAnswer(inv -> inv.getArgument(0));

        UpdateTaskRequest request = new UpdateTaskRequest();
        request.setTitle("New");

        TaskResponse result = taskService.update("1", request);

        assertEquals("New", result.getTitle());
        verify(taskRepository).save(existing);
    }

    @Test
    void shouldThrowBadRequestWhenDueDateIsInPast() {
        Task existing = new Task();
        existing.setId("1");
        when(taskRepository.findById("1")).thenReturn(Optional.of(existing));

        UpdateTaskRequest request = new UpdateTaskRequest();
        request.setDueDate(LocalDate.now().minusDays(1));

        assertThrows(BadRequestException.class, () -> taskService.update("1", request));
    }

    @Test
    void shouldDeleteTask() {
        Task task = new Task();
        task.setId("1");

        when(taskRepository.findById("1")).thenReturn(Optional.of(task));

        taskService.delete("1");

        verify(taskRepository).delete(task);
    }

    @Test
    void shouldReturnPagedTasks() {
        Task task = new Task();
        task.setId("1");
        task.setTitle("Task A");
        task.setStatus(Status.PENDING);

        Page<Task> page = new PageImpl<>(List.of(task), PageRequest.of(0, 10), 1);
        when(taskRepository.findAll(any(Pageable.class))).thenReturn(page);

        PagedTaskResponse result = taskService.getAll(null, 0, 10);

        assertEquals(1, result.getContent().size());
        assertEquals("Task A", result.getContent().get(0).getTitle());
        assertEquals(0, result.getPage());
        assertEquals(10, result.getSize());
        assertEquals(1, result.getTotalElements());
        assertEquals(1, result.getTotalPages());
    }

    @Test
    void shouldFilterTasksByStatus() {
        Task task = new Task();
        task.setId("1");
        task.setTitle("In Progress Task");
        task.setStatus(Status.IN_PROGRESS);

        Page<Task> page = new PageImpl<>(List.of(task), PageRequest.of(0, 10), 1);
        when(taskRepository.findByStatus(eq(Status.IN_PROGRESS), any(Pageable.class))).thenReturn(page);

        PagedTaskResponse result = taskService.getAll(Status.IN_PROGRESS, 0, 10);

        assertEquals(1, result.getContent().size());
        assertEquals(Status.IN_PROGRESS, result.getContent().get(0).getStatus());
        verify(taskRepository).findByStatus(eq(Status.IN_PROGRESS), any(Pageable.class));
        verify(taskRepository, never()).findAll(any(Pageable.class));
    }

    @Test
    void shouldReturnPagedSubset() {
        Task task = new Task();
        task.setId("3");
        task.setTitle("Task C");

        Page<Task> page = new PageImpl<>(List.of(task), PageRequest.of(1, 2), 3);
        when(taskRepository.findAll(any(Pageable.class))).thenReturn(page);

        PagedTaskResponse result = taskService.getAll(null, 1, 2);

        assertEquals(1, result.getContent().size());
        assertEquals(1, result.getPage());
        assertEquals(2, result.getSize());
        assertEquals(3, result.getTotalElements());
        assertEquals(2, result.getTotalPages());
    }

    @Test
    void shouldThrowBadRequestWhenPageIsNegative() {
        assertThrows(BadRequestException.class, () -> taskService.getAll(null, -1, 10));
    }

    @Test
    void shouldThrowBadRequestWhenSizeIsInvalid() {
        assertThrows(BadRequestException.class, () -> taskService.getAll(null, 0, 0));
    }

}