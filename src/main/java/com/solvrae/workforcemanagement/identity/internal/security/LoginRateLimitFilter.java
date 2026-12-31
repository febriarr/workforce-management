package com.solvrae.workforcemanagement.identity.internal.security;

import java.io.IOException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.filter.OncePerRequestFilter;
import com.solvrae.workforcemanagement.common.exception.CommonError;
import com.solvrae.workforcemanagement.common.web.ErrorResponseWriter;

@RequiredArgsConstructor
class LoginRateLimitFilter extends OncePerRequestFilter {
    private final LoginRateLimiter limiter;
    private final ErrorResponseWriter errors;

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getServletPath();
        return !"POST".equals(request.getMethod())
                || !(path.equals("/api/v1/auth/login") || path.equals("/api/v1/auth/change-password"));
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        if (!limiter.tryAcquire(request.getRemoteAddr())) {
            errors.write(response, CommonError.TOO_MANY_REQUESTS);
            return;
        }
        chain.doFilter(request, response);
    }
}
