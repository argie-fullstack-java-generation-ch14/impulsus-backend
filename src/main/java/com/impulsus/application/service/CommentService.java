package com.impulsus.application.service;

import com.impulsus.application.port.in.CommentUseCase;
import com.impulsus.application.port.out.CommentRepositoryPort;
import com.impulsus.application.port.out.TaskRepositoryPort;
import com.impulsus.domain.exception.CommentNotFoundException;
import com.impulsus.domain.exception.TaskNotFoundException;
import com.impulsus.domain.model.Comment;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class CommentService implements CommentUseCase {

    private final TaskRepositoryPort taskRepository;
    private final CommentRepositoryPort commentRepository;

    public CommentService(TaskRepositoryPort taskRepository, CommentRepositoryPort commentRepository) {
        this.taskRepository = taskRepository;
        this.commentRepository = commentRepository;
    }

    @Override
    public Comment addComment(Long taskId, String text, String authorName, String authorSrc) {
        ensureTaskExists(taskId);
        return commentRepository.save(Comment.create(taskId, text, authorName, authorSrc));
    }

    @Override
    public Comment updateComment(Long taskId, String commentId, String text) {
        ensureTaskExists(taskId);
        Comment comment = findComment(taskId, commentId);
        comment.updateText(text);
        return commentRepository.save(comment);
    }

    @Override
    public void deleteComment(Long taskId, String commentId) {
        ensureTaskExists(taskId);
        Comment comment = findComment(taskId, commentId);
        commentRepository.deleteById(comment.getId());
    }

    private void ensureTaskExists(Long taskId) {
        taskRepository.findById(taskId).orElseThrow(() -> new TaskNotFoundException(taskId));
    }

    private Comment findComment(Long taskId, String commentId) {
        return commentRepository.findById(commentId)
                .filter(comment -> taskId.equals(comment.getTaskId()))
                .orElseThrow(() -> new CommentNotFoundException(commentId));
    }
}
