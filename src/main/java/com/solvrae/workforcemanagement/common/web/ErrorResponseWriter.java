package com.solvrae.workforcemanagement.common.web;

import java.io.IOException;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;
import com.solvrae.workforcemanagement.common.exception.ErrorCode;

/** Dipakai oleh filter, yang berjalan di luar jangkauan exception handler. */
@Component
@RequiredArgsConstructor
public class ErrorResponseWriter {
    private final JsonMapper json;

    public void write(HttpServletResponse response, ErrorCode code) throws IOException {
        response.setStatus(code.status().value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.getWriter().write(json.writeValueAsString(ErrorResponses.of(code)));
    }
}
