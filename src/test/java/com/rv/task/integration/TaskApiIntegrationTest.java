package com.rv.task.integration;

import com.rv.task.repositories.TaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.ObjectMapper;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class TaskApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private TaskRepository taskRepository;

    @BeforeEach
    void setUp() {
        taskRepository.deleteAll();
    }

    private String createTaskJson(String title, String description, String dueDate) {
        return """
                {
                  "title": "%s",
                  "description": "%s",
                  "dueDate": "%s"
                }
                """.formatted(title, description, dueDate);
    }

    private String extractId(MvcResult result) throws Exception {
        return objectMapper.readTree(result.getResponse().getContentAsString())
                .get("id")
                .asText();
    }

    @Test
    void createTask_shouldReturn201AndPersistedTask() throws Exception {
        mockMvc.perform(post("/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createTaskJson("Integration Task", "desc", "2026-06-01")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.title").value("Integration Task"))
                .andExpect(jsonPath("$.description").value("desc"))
                .andExpect(jsonPath("$.dueDate").value("2026-06-01"))
                .andExpect(jsonPath("$.status").value("PENDING"));

        assertEquals(1, taskRepository.count());
    }

    @Test
    void createTask_shouldReturn400WhenTitleMissing() throws Exception {
        mockMvc.perform(post("/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "description": "desc",
                                  "dueDate": "2026-06-01"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.validationErrors.title").exists());
    }

    @Test
    void createTask_shouldReturn400WhenDueDateInvalidFormat() throws Exception {
        mockMvc.perform(post("/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createTaskJson("Task", "desc", "2026-06-2")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("INVALID_JSON"));
    }

    @Test
    void getTaskById_shouldReturn200WhenExists() throws Exception {
        MvcResult created = mockMvc.perform(post("/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createTaskJson("Get Me", "d", "2026-07-01")))
                .andExpect(status().isCreated())
                .andReturn();

        String id = extractId(created);

        mockMvc.perform(get("/tasks/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.title").value("Get Me"));
    }

    @Test
    void getTaskById_shouldReturn404WhenNotFound() throws Exception {
        mockMvc.perform(get("/tasks/{id}", "non-existent-id"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("TASK_NOT_FOUND"))
                .andExpect(jsonPath("$.message").value(containsString("non-existent-id")));
    }

    @Test
    void updateTask_shouldReturn200AndUpdatedFields() throws Exception {
        MvcResult created = mockMvc.perform(post("/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createTaskJson("Old Title", "old", "2026-08-01")))
                .andExpect(status().isCreated())
                .andReturn();

        String id = extractId(created);

        mockMvc.perform(put("/tasks/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "New Title",
                                  "status": "IN_PROGRESS"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("New Title"))
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));
    }

    @Test
    void updateTask_shouldReturn404WhenNotFound() throws Exception {
        mockMvc.perform(put("/tasks/{id}", "missing-id")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "X"
                                }
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("TASK_NOT_FOUND"));
    }

    @Test
    void updateTask_shouldReturn400WhenDueDateInPast() throws Exception {
        MvcResult created = mockMvc.perform(post("/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createTaskJson("Task", "d", "2026-12-01")))
                .andExpect(status().isCreated())
                .andReturn();

        String id = extractId(created);

        mockMvc.perform(put("/tasks/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "dueDate": "2020-01-01"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("BAD_REQUEST"))
                .andExpect(jsonPath("$.message").value("Due date must be in the future"));
    }

    @Test
    void deleteTask_shouldReturn204AndRemoveFromDatabase() throws Exception {
        MvcResult created = mockMvc.perform(post("/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createTaskJson("To Delete", "d", "2026-09-01")))
                .andExpect(status().isCreated())
                .andReturn();

        String id = extractId(created);

        mockMvc.perform(delete("/tasks/{id}", id))
                .andExpect(status().isNoContent());

        assertEquals(0, taskRepository.count());

        mockMvc.perform(get("/tasks/{id}", id))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteTask_shouldReturn404WhenNotFound() throws Exception {
        mockMvc.perform(delete("/tasks/{id}", "ghost-id"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("TASK_NOT_FOUND"));
    }

    @Test
    void getAllTasks_shouldReturn200AndPagedTasks() throws Exception {
        mockMvc.perform(post("/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createTaskJson("Task A", "a", "2026-06-01")))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createTaskJson("Task B", "b", "2026-06-02")))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.content[*].title", containsInAnyOrder("Task A", "Task B")))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(10))
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.totalPages").value(1));
    }

    @Test
    void getAllTasks_shouldFilterByStatus() throws Exception {
        mockMvc.perform(post("/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createTaskJson("Pending Task", "p", "2026-06-01")))
                .andExpect(status().isCreated())
                .andReturn();

        MvcResult inProgressTask = mockMvc.perform(post("/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createTaskJson("Active Task", "a", "2026-06-02")))
                .andExpect(status().isCreated())
                .andReturn();

        String inProgressId = extractId(inProgressTask);

        mockMvc.perform(put("/tasks/{id}", inProgressId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "status": "IN_PROGRESS"
                                }
                                """))
                .andExpect(status().isOk());

        mockMvc.perform(get("/tasks").param("status", "PENDING"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].title").value("Pending Task"))
                .andExpect(jsonPath("$.totalElements").value(1));

        mockMvc.perform(get("/tasks").param("status", "IN_PROGRESS"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].title").value("Active Task"))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void getAllTasks_shouldPaginateResults() throws Exception {
        mockMvc.perform(post("/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createTaskJson("Task A", "a", "2026-06-01")))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createTaskJson("Task B", "b", "2026-06-02")))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createTaskJson("Task C", "c", "2026-06-03")))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/tasks").param("page", "0").param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(2))
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.totalPages").value(2));

        mockMvc.perform(get("/tasks").param("page", "1").param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.page").value(1))
                .andExpect(jsonPath("$.totalElements").value(3));
    }
}
