package com.impulsus.application.port.in;

import com.impulsus.domain.model.Task;
import com.impulsus.domain.model.TaskStatus;

import java.util.List;

public interface TaskUseCase {

    Task create(String title, String description, Long userId, String dueDate,
                TaskStatus status, String category, List<String> tags);

    Task getById(Long id);

    List<Task> listAll();

    List<Task> listByStatus(TaskStatus status);

    Task update(Long id, String title, String description, Long userId, TaskStatus status,
                String category, List<String> tags, String dueDate);

    Task changeStatus(Long id, TaskStatus status);

    void delete(Long id);
}
