package com.impulsus.application.port.in;

import com.impulsus.domain.model.Comment;

public interface CommentUseCase {

    Comment addComment(Long taskId, String text, String authorName, String authorSrc);

    Comment updateComment(Long taskId, String commentId, String text);

    void deleteComment(Long taskId, String commentId);
}
