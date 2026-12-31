package com.solvrae.workforcemanagement.identity.internal.security;

import java.time.Duration;
import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("app.security")
public record SecurityProperties(List<String> allowedOrigins, boolean cookieSecure, SessionConflict onSessionConflict,
        Duration sessionTimeout, Duration adminSessionTimeout, int maxFailedAttempts, Duration lockDuration,
        int loginRequestsPerMinute, int ipRequestsPerMinute) {

    public enum SessionConflict { REJECT, REPLACE }
}
