package com.rv.task.utils;

import com.rv.task.models.Status;
import com.rv.task.models.Task;
import com.rv.task.models.dtos.TaskRequest;

public class TaskMapper {

    public static Task toTaskEntity(TaskRequest task) {
        return Task.builder()
                .title(task.getTitle())
                .description(task.getDescription())
                .dueDate(task.getDueDate())
                .status(Status.PENDING)
                .build();
    }

}
