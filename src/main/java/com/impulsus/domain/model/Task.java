package com.impulsus.domain.model;

import com.impulsus.domain.exception.CommentNotFoundException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Task {

    private Long id;
    private String title;
    private String description;
    private Long userId;
    private String assigneeName;
    private String assigneeSrc;
    private String dueDate;
    private TaskStatus status;
    private String category;
    private final List<String> tags;
    private final List<Comment> comments;
    private final LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Task(Long id, String title, String description, Long userId, String assigneeName, String assigneeSrc,
                String dueDate, TaskStatus status, String category, List<String> tags, List<Comment> comments,
                LocalDateTime createdAt, LocalDateTime updatedAt) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Task title must not be blank");
        }
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("Task description must not be blank");
        }
        this.id = id;
        this.title = title;
        this.description = description;
        this.userId = userId;
        this.assigneeName = assigneeName;
        this.assigneeSrc = assigneeSrc;
        this.dueDate = dueDate;
        this.status = status == null ? TaskStatus.PENDING : status;
        this.category = category;
        this.tags = new ArrayList<>(tags == null ? List.of() : tags);
        this.comments = new ArrayList<>(comments == null ? List.of() : comments);
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static Task create(String title, String description, Long userId, String dueDate,
                              TaskStatus status, String category, List<String> tags) {
        LocalDateTime now = LocalDateTime.now();
        return new Task(null, title, description, userId, null, null, dueDate, status,
                category, tags, List.of(), now, now);
    }

    public void assignTo(String assigneeName, String assigneeSrc) {
        this.assigneeName = assigneeName;
        this.assigneeSrc = assigneeSrc;
        this.updatedAt = LocalDateTime.now();
    }

    public void reassignTo(Long userId, String assigneeName, String assigneeSrc) {
        this.userId = userId;
        this.assigneeName = assigneeName;
        this.assigneeSrc = assigneeSrc;
        this.updatedAt = LocalDateTime.now();
    }

    public void update(String title, String description, TaskStatus status, String category,
                       List<String> tags, String dueDate) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Task title must not be blank");
        }
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("Task description must not be blank");
        }
        this.title = title;
        this.description = description;
        if (status != null) {
            this.status = status;
        }
        this.category = category;
        this.tags.clear();
        if (tags != null) {
            this.tags.addAll(tags);
        }
        this.dueDate = dueDate;
        this.updatedAt = LocalDateTime.now();
    }

    public void changeStatus(TaskStatus newStatus) {
        if (newStatus == null) {
            throw new IllegalArgumentException("Task status must not be null");
        }
        this.status = newStatus;
        this.updatedAt = LocalDateTime.now();
    }

    public void addComment(Comment comment) {
        if (comment == null) {
            throw new IllegalArgumentException("Comment must not be null");
        }
        this.comments.add(comment);
        this.updatedAt = LocalDateTime.now();
    }

    public void updateComment(String commentId, String text) {
        Comment comment = findComment(commentId);
        comment.updateText(text);
        this.updatedAt = LocalDateTime.now();
    }

    public void deleteComment(String commentId) {
        Comment comment = findComment(commentId);
        this.comments.remove(comment);
        this.updatedAt = LocalDateTime.now();
    }

    private Comment findComment(String commentId) {
        return comments.stream()
                .filter(c -> c.getId().equals(commentId))
                .findFirst()
                .orElseThrow(() -> new CommentNotFoundException(commentId));
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public Long getUserId() { return userId; }
    public String getAssigneeName() { return assigneeName; }
    public String getAssigneeSrc() { return assigneeSrc; }
    public String getDueDate() { return dueDate; }
    public TaskStatus getStatus() { return status; }
    public String getCategory() { return category; }
    public List<String> getTags() { return List.copyOf(tags); }
    public List<Comment> getComments() { return List.copyOf(comments); }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
