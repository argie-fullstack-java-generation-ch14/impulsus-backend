package com.impulsus.infrastructure.web;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public final class DueDateFormatter {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private DueDateFormatter() {
    }

    public static LocalDate parse(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return LocalDate.parse(value.trim(), FORMATTER);
    }

    public static String format(LocalDate value) {
        return value == null ? null : value.format(FORMATTER);
    }
}
