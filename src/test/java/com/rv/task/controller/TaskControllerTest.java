package com.rv.task.controller;

import com.rv.task.exception.TaskNotFoundException;
import com.rv.task.exception.globalExceptionHandler.GlobalExceptionHandler;
import com.rv.task.models.Status;
import com.rv.task.models.Task;
import com.rv.task.models.dtos.PagedTaskResponse;
import com.rv.task.models.dtos.TaskRequest;
import com.rv.task.models.dtos.TaskResponse;
import com.rv.task.models.dtos.UpdateTaskRequest;
import com.rv.task.services.TaskService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TaskController.class)
@Import(GlobalExceptionHandler.class)
class TaskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TaskService taskService;

    @Autowired
    private ObjectMapper objectMapper;


    @Test
    void shouldCreateTask() throws Exception{
        Task task = new Task();
        task.setId("1");
        task.setTitle("Test Task");
        task.setDescription("desc");
        task.setDueDate(LocalDate.of(2026, 6, 1));
        task.setStatus(Status.PENDING);

        when(taskService.createTask(any())).thenReturn(TaskResponse.from(task));
        TaskRequest taskRequest = new TaskRequest(
                "Test Task",
                "desc",
                Status.PENDING,
                LocalDate.of(2026,6,1)
        );

        mockMvc.perform(post("/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(taskRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("1"))
                .andExpect(jsonPath("$.title").value("Test Task"));
    }

    @Test
    void shouldReturn400WhenTitleIsNull() throws Exception {
        mockMvc.perform(post("/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                    {
                        "description": "saved task",
                        "dueDate": "2026-06-01"
                    }
                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.title").exists());
    }

    @Test
    void shouldReturn400WhenTitleIsBlank() throws Exception {
        String json = """
            {
                "title": "",
                "description": "desc",
                "dueDate": "2026-06-01"
            }
        """;

        mockMvc.perform(post("/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.title").exists());
    }

    @Test
    void shouldReturn400WhenDueDateIsNull() throws Exception {
        mockMvc.perform(post("/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                    {
                        "title": "Task",
                        "description": "saved task"
                    }
                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.dueDate").exists());
    }

    @Test
    void shouldReturnTaskById() throws Exception {
        Task task = new Task();
        task.setId("1");
        task.setTitle("Task");
        task.setDueDate(LocalDate.of(2026, 6, 1));

        when(taskService.getById("1")).thenReturn(TaskResponse.from(task));

        mockMvc.perform(get("/tasks/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("1"));
    }

    @Test
    void shouldReturn404WhenTaskNotFound() throws Exception {
        when(taskService.getById("1"))
                .thenThrow(new TaskNotFoundException("1"));

        mockMvc.perform(get("/tasks/1"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("TASK_NOT_FOUND"));
    }

    @Test
    void shouldUpdateTask() throws Exception {
        Task task = new Task();
        task.setId("1");
        task.setTitle("Updated Task");

        when(taskService.update(eq("1"), any())).thenReturn(TaskResponse.from(task));

        UpdateTaskRequest request = new UpdateTaskRequest();
        request.setTitle("Updated Task");

        mockMvc.perform(put("/tasks/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated Task"));
    }

    @Test
    void shouldReturn404WhenUpdatingNonExistingTask() throws Exception {
        when(taskService.update(eq("1"), any()))
                .thenThrow(new TaskNotFoundException("1"));

        mockMvc.perform(put("/tasks/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("TASK_NOT_FOUND"));
    }

    @Test
    void shouldDeleteTask() throws Exception {
        doNothing().when(taskService).delete("1");

        mockMvc.perform(delete("/tasks/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void shouldReturn404WhenDeletingNonExistingTask() throws Exception {
        doThrow(new TaskNotFoundException("1"))
                .when(taskService).delete("1");

        mockMvc.perform(delete("/tasks/1"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("TASK_NOT_FOUND"));
    }

    @Test
    void shouldReturnAllTasks() throws Exception {
        Task task = new Task();
        task.setId("1");
        task.setTitle("Task");

        PagedTaskResponse paged = PagedTaskResponse.builder()
                .content(List.of(TaskResponse.from(task)))
                .page(0)
                .size(10)
                .totalElements(1)
                .totalPages(1)
                .build();

        when(taskService.getAll(isNull(), eq(0), eq(10))).thenReturn(paged);

        mockMvc.perform(get("/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value("1"))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(10))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void shouldReturnTasksFilteredByStatus() throws Exception {
        Task task = new Task();
        task.setId("1");
        task.setTitle("Pending Task");
        task.setStatus(Status.PENDING);

        PagedTaskResponse paged = PagedTaskResponse.builder()
                .content(List.of(TaskResponse.from(task)))
                .page(0)
                .size(10)
                .totalElements(1)
                .totalPages(1)
                .build();

        when(taskService.getAll(eq(Status.PENDING), eq(0), eq(10))).thenReturn(paged);

        mockMvc.perform(get("/tasks")
                        .param("status", "PENDING"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].status").value("PENDING"))
                .andExpect(jsonPath("$.totalElements").value(1));
    }
}