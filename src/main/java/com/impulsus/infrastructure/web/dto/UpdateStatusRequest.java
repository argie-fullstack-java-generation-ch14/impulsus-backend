package com.impulsus.infrastructure.web.dto;

import com.impulsus.domain.model.TaskStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateStatusRequest(@NotNull TaskStatus status) {
}
