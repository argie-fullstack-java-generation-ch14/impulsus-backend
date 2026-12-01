package com.impulsus.infrastructure.web.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.impulsus.domain.model.Task;
import com.impulsus.infrastructure.web.DueDateFormatter;
import com.impulsus.infrastructure.web.StatusCatalog;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record TaskResponse(
        Long id,
        String title,
        String description,
        TaskAssignee assignee,
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy") LocalDate dueDate,
        String status,
        String category,
        List<String> tags,
        List<CommentResponse> comments,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) {

    public static TaskResponse from(Task t) {
        TaskAssignee assignee = t.getUserId() == null ? null
                : new TaskAssignee(t.getUserId(), t.getAssigneeName(), t.getAssigneeSrc());
        List<CommentResponse> comments = t.getComments().stream().map(CommentResponse::from).toList();
        return new TaskResponse(t.getId(), t.getTitle(), t.getDescription(), assignee,
                DueDateFormatter.parse(t.getDueDate()), StatusCatalog.keyOf(t.getStatus()),
                t.getCategory(), t.getTags(), comments, t.getCreatedAt(), t.getUpdatedAt());
    }
}
