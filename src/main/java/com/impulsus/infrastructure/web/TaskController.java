package com.impulsus.infrastructure.web;

import com.impulsus.application.port.in.TaskUseCase;
import com.impulsus.domain.model.TaskStatus;
import com.impulsus.infrastructure.web.dto.CreateTaskRequest;
import com.impulsus.infrastructure.web.dto.TaskResponse;
import com.impulsus.infrastructure.web.dto.UpdateTaskRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskUseCase taskUseCase;

    public TaskController(TaskUseCase taskUseCase) {
        this.taskUseCase = taskUseCase;
    }

    @GetMapping
    public List<TaskResponse> list(@RequestParam(required = false) String status) {
        TaskStatus filter = StatusCatalog.fromKeyOrNull(status);
        return taskUseCase.listByStatus(filter).stream().map(TaskResponse::from).toList();
    }

    @GetMapping("/{id}")
    public TaskResponse get(@PathVariable Long id) {
        return TaskResponse.from(taskUseCase.getById(id));
    }

    @PostMapping
    public ResponseEntity<TaskResponse> create(@Valid @RequestBody CreateTaskRequest request) {
        TaskResponse created = TaskResponse.from(taskUseCase.create(
                request.title(), request.description(), request.userId(),
                DueDateFormatter.format(request.dueDate()), StatusCatalog.fromKeyOrDefault(request.status()),
                request.category(), request.tags()));
        return ResponseEntity.created(URI.create("/api/tasks/" + created.id())).body(created);
    }

    @PutMapping("/{id}")
    public TaskResponse update(@PathVariable Long id, @Valid @RequestBody UpdateTaskRequest request) {
        return TaskResponse.from(taskUseCase.update(id, request.title(), request.description(),
                request.userId(), StatusCatalog.fromKeyOrNull(request.status()), request.category(),
                request.tags(), DueDateFormatter.format(request.dueDate())));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        taskUseCase.delete(id);
    }
}
