package com.rv.task.models;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
public class Task {

    @Id
    private String id;

    @Column(nullable = false)
    @Size(min = 3,message = "min 3 character required")
    private String title;

    private String description;

    private Status status;

    @Column(nullable = false)
    @NotNull(message = "Due date is required")
    @JsonFormat(shape = JsonFormat.Shape.STRING,pattern = "yyyy-MM-dd")
    private LocalDate dueDate;

    @PrePersist
    public void generateId(){
        this.id = UUID.randomUUID().toString();
    }
}
