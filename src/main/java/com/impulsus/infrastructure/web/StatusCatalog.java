package com.impulsus.infrastructure.web;

import com.impulsus.domain.model.TaskStatus;
import com.impulsus.infrastructure.web.dto.StatusResponse;

import java.util.List;
import java.util.Map;

public final class StatusCatalog {

    private static final List<StatusResponse> STATUSES = List.of(
            new StatusResponse("pending", "Pendiente"),
            new StatusResponse("in-progress", "En progreso"),
            new StatusResponse("in-review", "En revisión"),
            new StatusResponse("blocked", "Bloqueado"),
            new StatusResponse("paused", "En pausa"),
            new StatusResponse("done", "Completado"));

    private static final Map<String, TaskStatus> BY_KEY = Map.of(
            "pending", TaskStatus.PENDING,
            "in-progress", TaskStatus.IN_PROGRESS,
            "in-review", TaskStatus.IN_REVIEW,
            "blocked", TaskStatus.BLOCKED,
            "paused", TaskStatus.PAUSED,
            "done", TaskStatus.DONE);

    private StatusCatalog() {
    }

    public static List<StatusResponse> all() {
        return STATUSES;
    }

    public static String keyOf(TaskStatus status) {
        return switch (status) {
            case PENDING -> "pending";
            case IN_PROGRESS -> "in-progress";
            case IN_REVIEW -> "in-review";
            case BLOCKED -> "blocked";
            case PAUSED -> "paused";
            case DONE -> "done";
        };
    }

    public static TaskStatus fromKey(String key) {
        TaskStatus status = BY_KEY.get(key);
        if (status == null) {
            throw new IllegalArgumentException("Unknown task status: " + key);
        }
        return status;
    }

    public static TaskStatus fromKeyOrNull(String key) {
        if (key == null || key.isBlank()) {
            return null;
        }
        return fromKey(key.trim());
    }

    public static TaskStatus fromKeyOrDefault(String key) {
        TaskStatus status = fromKeyOrNull(key);
        return status == null ? TaskStatus.PENDING : status;
    }
}
