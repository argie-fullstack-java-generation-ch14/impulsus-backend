package com.impulsus.infrastructure.persistence;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "task_comments")
public class CommentEntity {

    @Id
    @Column(length = 100)
    private String id;

    @Column(name = "task_id", nullable = false)
    private Long taskId;

    @Lob
    @Column(nullable = false, columnDefinition = "TEXT")
    private String text;

    @Column(name = "author_name", length = 100)
    private String authorName;

    @Column(name = "author_src", length = 500)
    private String authorSrc;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    protected CommentEntity() {
    }

    public CommentEntity(String id, Long taskId, String text, String authorName, String authorSrc,
                         LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.taskId = taskId;
        this.text = text;
        this.authorName = authorName;
        this.authorSrc = authorSrc;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public String getId() { return id; }
    public Long getTaskId() { return taskId; }
    public String getText() { return text; }
    public String getAuthorName() { return authorName; }
    public String getAuthorSrc() { return authorSrc; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
