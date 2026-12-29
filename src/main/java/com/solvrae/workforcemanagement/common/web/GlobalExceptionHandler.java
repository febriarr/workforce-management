package com.solvrae.workforcemanagement.common.web;

import java.util.LinkedHashMap;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import com.solvrae.workforcemanagement.common.exception.BaseException;
import com.solvrae.workforcemanagement.common.exception.CommonError;
import com.solvrae.workforcemanagement.common.exception.ErrorCode;

/** Satu-satunya tempat exception diubah menjadi respons. Detail teknis tidak pernah dikirim ke user. */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {
    @ExceptionHandler(BaseException.class)
    public ResponseEntity<ErrorResponse> handleBusiness(BaseException ex) {
        ErrorResponse body = ErrorResponses.of(ex.errorCode());
        if (ex.errorCode().status().is5xxServerError()) {
            log.error("traceId={} code={}", body.traceId(), body.code(), ex);
        } else {
            log.info("traceId={} code={} detail={}", body.traceId(), body.code(), ex.getMessage());
        }
        return ResponseEntity.status(ex.errorCode().status()).body(body);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleDenied(AccessDeniedException ex) {
        return respond(CommonError.FORBIDDEN);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleIntegrity(DataIntegrityViolationException ex) {
        log.warn("Data integrity violation", ex);
        return respond(CommonError.CONFLICT);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpected(Exception ex) {
        ErrorResponse body = ErrorResponses.of(CommonError.INTERNAL);
        log.error("traceId={} unexpected error", body.traceId(), ex);
        return ResponseEntity.status(500).body(body);
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        Map<String, String> fields = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(error -> fields.putIfAbsent(error.getField(), error.getDefaultMessage()));
        return ResponseEntity.status(status).body(ErrorResponses.of(CommonError.VALIDATION_FAILED, fields));
    }

    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception ex, Object body, HttpHeaders headers,
            HttpStatusCode status, WebRequest request) {
        ErrorCode code = status.value() == 404 ? CommonError.NOT_FOUND
                : status.is5xxServerError() ? CommonError.INTERNAL : CommonError.BAD_REQUEST;
        return ResponseEntity.status(status).headers(headers).body(ErrorResponses.of(code));
    }

    private ResponseEntity<ErrorResponse> respond(ErrorCode code) {
        return ResponseEntity.status(code.status()).body(ErrorResponses.of(code));
    }
}
