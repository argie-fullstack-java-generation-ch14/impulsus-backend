package com.impulsus.infrastructure.web.dto;

import com.impulsus.domain.model.Comment;

import java.time.LocalDateTime;

public record CommentResponse(
        String id,
        String text,
        CommentAuthor author,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) {

    public static CommentResponse from(Comment c) {
        return new CommentResponse(c.getId(), c.getText(),
                new CommentAuthor(c.getAuthorName(), c.getAuthorSrc()),
                c.getCreatedAt(), c.getUpdatedAt());
    }
}
