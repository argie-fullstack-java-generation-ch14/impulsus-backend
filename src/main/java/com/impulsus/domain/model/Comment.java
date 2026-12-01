package com.impulsus.domain.model;

import java.time.LocalDateTime;
import java.util.UUID;

public class Comment {

    private final String id;
    private final Long taskId;
    private String text;
    private final String authorName;
    private final String authorSrc;
    private final LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Comment(String id, Long taskId, String text, String authorName, String authorSrc,
                   LocalDateTime createdAt, LocalDateTime updatedAt) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Comment text must not be blank");
        }
        this.id = id;
        this.taskId = taskId;
        this.text = text;
        this.authorName = authorName;
        this.authorSrc = authorSrc;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static Comment create(Long taskId, String text, String authorName, String authorSrc) {
        String id = "c-" + System.currentTimeMillis() + "-"
                + UUID.randomUUID().toString().replace("-", "").substring(0, 6);
        return new Comment(id, taskId, text, authorName, authorSrc, LocalDateTime.now(), null);
    }

    public void updateText(String text) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Comment text must not be blank");
        }
        this.text = text;
        this.updatedAt = LocalDateTime.now();
    }

    public String getId() { return id; }
    public Long getTaskId() { return taskId; }
    public String getText() { return text; }
    public String getAuthorName() { return authorName; }
    public String getAuthorSrc() { return authorSrc; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
