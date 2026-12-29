package com.solvrae.workforcemanagement.identity.internal.security;

import jakarta.servlet.http.HttpServletRequest;

public final class ClientType {
    public static final String HEADER = "X-Client-Type";

    private ClientType() {
    }

    public static boolean isMobile(HttpServletRequest request) {
        return "mobile".equalsIgnoreCase(request.getHeader(HEADER));
    }
}
