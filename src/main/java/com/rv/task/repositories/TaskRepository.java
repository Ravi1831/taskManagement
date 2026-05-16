package com.rv.task.repositories;

import com.rv.task.models.Status;
import com.rv.task.models.Task;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaskRepository extends JpaRepository<Task, String> {

    Page<Task> findByStatus(Status status, Pageable pageable);
}
