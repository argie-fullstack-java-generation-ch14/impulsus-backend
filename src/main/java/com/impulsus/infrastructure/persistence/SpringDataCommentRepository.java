package com.impulsus.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SpringDataCommentRepository extends JpaRepository<CommentEntity, String> {

    List<CommentEntity> findByTaskId(Long taskId);
}
