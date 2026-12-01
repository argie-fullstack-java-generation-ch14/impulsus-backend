package com.impulsus.infrastructure.web;

import com.impulsus.application.port.in.CommentUseCase;
import com.impulsus.application.port.in.TaskUseCase;
import com.impulsus.domain.model.Task;
import com.impulsus.infrastructure.web.dto.CommentRequest;
import com.impulsus.infrastructure.web.dto.CommentResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/api/tasks/{taskId}/comments")
public class CommentController {

    private final CommentUseCase commentUseCase;
    private final TaskUseCase taskUseCase;

    public CommentController(CommentUseCase commentUseCase, TaskUseCase taskUseCase) {
        this.commentUseCase = commentUseCase;
        this.taskUseCase = taskUseCase;
    }

    @PostMapping
    public ResponseEntity<CommentResponse> add(@PathVariable Long taskId,
                                               @Valid @RequestBody CommentRequest request) {
        Task task = taskUseCase.getById(taskId);
        CommentResponse created = CommentResponse.from(commentUseCase.addComment(
                taskId, request.text(), task.getAssigneeName(), task.getAssigneeSrc()));
        return ResponseEntity.created(URI.create("/api/tasks/" + taskId + "/comments/" + created.id()))
                .body(created);
    }

    @PutMapping("/{commentId}")
    public CommentResponse update(@PathVariable Long taskId, @PathVariable String commentId,
                                  @Valid @RequestBody CommentRequest request) {
        return CommentResponse.from(commentUseCase.updateComment(taskId, commentId, request.text()));
    }

    @DeleteMapping("/{commentId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long taskId, @PathVariable String commentId) {
        commentUseCase.deleteComment(taskId, commentId);
    }
}
