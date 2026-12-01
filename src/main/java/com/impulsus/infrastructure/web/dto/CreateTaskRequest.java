package com.impulsus.infrastructure.web.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.List;

public record CreateTaskRequest(
        @NotBlank @Size(min = 9, max = 150) String title,
        @NotBlank @Size(min = 16, max = 1000) String description,
        @NotNull Long userId,
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy") LocalDate dueDate,
        String status,
        String category,
        List<String> tags) {
}
