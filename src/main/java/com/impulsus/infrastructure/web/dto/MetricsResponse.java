package com.impulsus.infrastructure.web.dto;

import java.util.Map;

public record MetricsResponse(Map<String, Long> byStatus) {
}
