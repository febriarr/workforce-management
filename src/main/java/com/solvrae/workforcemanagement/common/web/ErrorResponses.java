package com.solvrae.workforcemanagement.common.web;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import com.solvrae.workforcemanagement.common.exception.ErrorCode;

public final class ErrorResponses {
    private ErrorResponses() {
    }

    public static ErrorResponse of(ErrorCode code) {
        return of(code, Map.of());
    }

    public static ErrorResponse of(ErrorCode code, Map<String, String> fields) {
        return new ErrorResponse(code.code(), code.publicMessage(), fields, UUID.randomUUID().toString(), Instant.now());
    }
}
