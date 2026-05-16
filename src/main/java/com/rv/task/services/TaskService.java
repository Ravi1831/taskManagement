package com.rv.task.services;

import com.rv.task.models.Status;
import com.rv.task.models.dtos.PagedTaskResponse;
import com.rv.task.models.dtos.TaskRequest;
import com.rv.task.models.dtos.TaskResponse;
import com.rv.task.models.dtos.UpdateTaskRequest;

public interface TaskService {

    TaskResponse createTask(TaskRequest task);
    TaskResponse getById(String id);
    TaskResponse update(String id, UpdateTaskRequest request);
    void delete(String id);
    PagedTaskResponse getAll(Status status, int page, int size);

}
