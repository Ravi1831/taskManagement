package com.rv.task.models.dtos;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.rv.task.models.Status;
import com.rv.task.models.Task;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.io.Serializable;
import java.time.LocalDate;


@Getter
@Setter
@AllArgsConstructor
@NotNull
@NoArgsConstructor
@Builder
public class TaskRequest implements Serializable {
    @NotBlank(message = "title should  not be blank")
    private String title;

    private String description;

    @Builder.Default
    private Status status = Status.PENDING;

    @NotNull(message = "Date is required")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private LocalDate dueDate;



}