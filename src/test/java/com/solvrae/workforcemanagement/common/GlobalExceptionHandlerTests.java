package com.solvrae.workforcemanagement.common;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import com.solvrae.workforcemanagement.common.exception.ConflictException;
import com.solvrae.workforcemanagement.common.web.GlobalExceptionHandler;

class GlobalExceptionHandlerTests {
    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void internalDetailIsNeverSentToTheUser() {
        var response = handler.handleBusiness(new ConflictException("secret internal detail"));

        assertEquals(409, response.getStatusCode().value());
        assertFalse(response.getBody().toString().contains("secret"));
    }

    @Test
    void unexpectedErrorsAreHidden() {
        var response = handler.handleUnexpected(new IllegalStateException("jdbc password=abc"));

        assertEquals(500, response.getStatusCode().value());
        assertEquals("INTERNAL", response.getBody().code());
        assertFalse(response.getBody().toString().contains("abc"));
    }
}
