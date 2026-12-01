package com.impulsus.infrastructure.persistence;

import com.impulsus.application.port.out.TaskRepositoryPort;
import com.impulsus.domain.model.Comment;
import com.impulsus.domain.model.Task;
import com.impulsus.domain.model.TaskStatus;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

@Component
public class TaskPersistenceAdapter implements TaskRepositoryPort {

    private static final DateTimeFormatter DUE_DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final SpringDataTaskRepository repository;
    private final SpringDataUserRepository userRepository;
    private final SpringDataCommentRepository commentRepository;

    public TaskPersistenceAdapter(SpringDataTaskRepository repository,
                                  SpringDataUserRepository userRepository,
                                  SpringDataCommentRepository commentRepository) {
        this.repository = repository;
        this.userRepository = userRepository;
        this.commentRepository = commentRepository;
    }

    @Override
    public Task save(Task task) {
        TaskEntity saved = repository.save(toEntity(task));
        List<CommentEntity> comments = task.getComments().stream().map(this::toCommentEntity).toList();
        if (!comments.isEmpty()) {
            commentRepository.saveAll(comments);
        }
        return toDomain(saved);
    }

    @Override
    public Optional<Task> findById(Long id) {
        return repository.findById(id).map(this::toDomain);
    }

    @Override
    public List<Task> findAll() {
        return repository.findAll().stream().map(this::toDomain).toList();
    }

    @Override
    public List<Task> findByStatus(TaskStatus status) {
        return repository.findByStatus(status).stream().map(this::toDomain).toList();
    }

    @Override
    public void deleteById(Long id) {
        repository.deleteById(id);
    }

    private TaskEntity toEntity(Task t) {
        return new TaskEntity(t.getId(), t.getTitle(), t.getDescription(), t.getUserId(),
                parseDueDate(t.getDueDate()), t.getStatus(), t.getCategory(), t.getTags(),
                t.getCreatedAt(), t.getUpdatedAt());
    }

    private Task toDomain(TaskEntity e) {
        String assigneeName = null;
        String assigneeSrc = null;
        if (e.getUserId() != null) {
            Optional<UserEntity> user = userRepository.findById(e.getUserId());
            if (user.isPresent()) {
                assigneeName = user.get().getName();
                assigneeSrc = user.get().getSrc();
            }
        }
        List<Comment> comments = commentRepository.findByTaskId(e.getId()).stream()
                .map(this::toCommentDomain)
                .toList();
        return new Task(e.getId(), e.getTitle(), e.getDescription(), e.getUserId(),
                assigneeName, assigneeSrc, formatDueDate(e.getDueDate()), e.getStatus(),
                e.getCategory(), e.getTags(), comments, e.getCreatedAt(), e.getUpdatedAt());
    }

    private CommentEntity toCommentEntity(Comment c) {
        return new CommentEntity(c.getId(), c.getTaskId(), c.getText(), c.getAuthorName(),
                c.getAuthorSrc(), c.getCreatedAt(), c.getUpdatedAt());
    }

    private Comment toCommentDomain(CommentEntity e) {
        return new Comment(e.getId(), e.getTaskId(), e.getText(), e.getAuthorName(),
                e.getAuthorSrc(), e.getCreatedAt(), e.getUpdatedAt());
    }

    private LocalDate parseDueDate(String dueDate) {
        if (dueDate == null || dueDate.isBlank()) {
            return null;
        }
        return LocalDate.parse(dueDate.trim(), DUE_DATE_FORMAT);
    }

    private String formatDueDate(LocalDate dueDate) {
        return dueDate == null ? null : dueDate.format(DUE_DATE_FORMAT);
    }
}
