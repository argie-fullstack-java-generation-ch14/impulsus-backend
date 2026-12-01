package com.impulsus.infrastructure.persistence;

import com.impulsus.domain.model.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SpringDataTaskRepository extends JpaRepository<TaskEntity, Long> {

    List<TaskEntity> findByUserId(Long userId);

    List<TaskEntity> findByStatus(TaskStatus status);
}
