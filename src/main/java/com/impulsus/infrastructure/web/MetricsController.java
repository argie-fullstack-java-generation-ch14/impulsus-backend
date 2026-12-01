package com.impulsus.infrastructure.web;

import com.impulsus.application.port.in.TaskUseCase;
import com.impulsus.domain.model.Task;
import com.impulsus.infrastructure.web.dto.MetricsResponse;
import com.impulsus.infrastructure.web.dto.StatusResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/metrics")
public class MetricsController {

    private final TaskUseCase taskUseCase;

    public MetricsController(TaskUseCase taskUseCase) {
        this.taskUseCase = taskUseCase;
    }

    @GetMapping
    public MetricsResponse metrics() {
        Map<String, Long> byStatus = new LinkedHashMap<>();
        for (StatusResponse status : StatusCatalog.all()) {
            byStatus.put(status.key(), 0L);
        }
        for (Task task : taskUseCase.listAll()) {
            byStatus.merge(StatusCatalog.keyOf(task.getStatus()), 1L, Long::sum);
        }
        return new MetricsResponse(byStatus);
    }
}
