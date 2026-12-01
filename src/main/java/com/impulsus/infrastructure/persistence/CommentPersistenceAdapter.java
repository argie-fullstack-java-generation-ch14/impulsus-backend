package com.impulsus.infrastructure.persistence;

import com.impulsus.application.port.out.CommentRepositoryPort;
import com.impulsus.domain.model.Comment;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class CommentPersistenceAdapter implements CommentRepositoryPort {

    private final SpringDataCommentRepository repository;

    public CommentPersistenceAdapter(SpringDataCommentRepository repository) {
        this.repository = repository;
    }

    @Override
    public Comment save(Comment comment) {
        return toDomain(repository.save(toEntity(comment)));
    }

    @Override
    public Optional<Comment> findById(String id) {
        return repository.findById(id).map(this::toDomain);
    }

    @Override
    public List<Comment> findByTaskId(Long taskId) {
        return repository.findByTaskId(taskId).stream().map(this::toDomain).toList();
    }

    @Override
    public void deleteById(String id) {
        repository.deleteById(id);
    }

    private CommentEntity toEntity(Comment c) {
        return new CommentEntity(c.getId(), c.getTaskId(), c.getText(), c.getAuthorName(),
                c.getAuthorSrc(), c.getCreatedAt(), c.getUpdatedAt());
    }

    private Comment toDomain(CommentEntity e) {
        return new Comment(e.getId(), e.getTaskId(), e.getText(), e.getAuthorName(),
                e.getAuthorSrc(), e.getCreatedAt(), e.getUpdatedAt());
    }
}
