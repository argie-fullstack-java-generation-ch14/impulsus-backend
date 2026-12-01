package com.impulsus.application.service;

import com.impulsus.application.port.in.TaskUseCase;
import com.impulsus.application.port.out.TaskRepositoryPort;
import com.impulsus.application.port.out.UserRepositoryPort;
import com.impulsus.domain.exception.TaskNotFoundException;
import com.impulsus.domain.exception.UserNotFoundException;
import com.impulsus.domain.model.Task;
import com.impulsus.domain.model.TaskStatus;
import com.impulsus.domain.model.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class TaskService implements TaskUseCase {

    private final TaskRepositoryPort taskRepository;
    private final UserRepositoryPort userRepository;

    public TaskService(TaskRepositoryPort taskRepository, UserRepositoryPort userRepository) {
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
    }

    @Override
    public Task create(String title, String description, Long userId, String dueDate,
                       TaskStatus status, String category, List<String> tags) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));
        Task task = Task.create(title, description, userId, dueDate, status, category, tags);
        task.assignTo(user.getName(), user.getSrc());
        return taskRepository.save(task);
    }

    @Override
    @Transactional(readOnly = true)
    public Task getById(Long id) {
        return taskRepository.findById(id).orElseThrow(() -> new TaskNotFoundException(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Task> listAll() {
        return taskRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Task> listByStatus(TaskStatus status) {
        if (status == null) {
            return taskRepository.findAll();
        }
        return taskRepository.findByStatus(status);
    }

    @Override
    public Task update(Long id, String title, String description, Long userId, TaskStatus status,
                       String category, List<String> tags, String dueDate) {
        Task task = getById(id);
        if (userId == null) {
            task.reassignTo(null, null, null);
        } else if (!userId.equals(task.getUserId())) {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new UserNotFoundException(userId));
            task.reassignTo(user.getId(), user.getName(), user.getSrc());
        }
        task.update(title, description, status, category, tags, dueDate);
        return taskRepository.save(task);
    }

    @Override
    public Task changeStatus(Long id, TaskStatus status) {
        Task task = getById(id);
        task.changeStatus(status);
        return taskRepository.save(task);
    }

    @Override
    public void delete(Long id) {
        getById(id);
        taskRepository.deleteById(id);
    }
}
