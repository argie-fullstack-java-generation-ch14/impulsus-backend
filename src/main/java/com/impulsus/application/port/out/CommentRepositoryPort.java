package com.impulsus.application.port.out;

import com.impulsus.domain.model.Comment;

import java.util.List;
import java.util.Optional;

public interface CommentRepositoryPort {

    Comment save(Comment comment);

    Optional<Comment> findById(String id);

    List<Comment> findByTaskId(Long taskId);

    void deleteById(String id);
}
