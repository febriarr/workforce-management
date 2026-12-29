package com.solvrae.workforcemanagement.common.web;

import java.time.Instant;
import java.util.Map;

public record ErrorResponse(String code, String message, Map<String, String> fields, String traceId, Instant timestamp) {
}
