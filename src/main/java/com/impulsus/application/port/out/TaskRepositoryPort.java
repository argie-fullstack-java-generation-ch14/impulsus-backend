package com.impulsus.application.port.out;

import com.impulsus.domain.model.Task;
import com.impulsus.domain.model.TaskStatus;

import java.util.List;
import java.util.Optional;

public interface TaskRepositoryPort {

    Task save(Task task);

    Optional<Task> findById(Long id);

    List<Task> findAll();

    List<Task> findByStatus(TaskStatus status);

    void deleteById(Long id);
}
