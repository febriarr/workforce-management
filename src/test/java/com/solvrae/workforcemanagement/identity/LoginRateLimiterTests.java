package com.solvrae.workforcemanagement.identity;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;
import com.solvrae.workforcemanagement.identity.internal.security.LoginRateLimiter;

class LoginRateLimiterTests {
    @Test
    void blocksAfterTheLimitPerKey() {
        var limiter = new LoginRateLimiter(2, Clock.fixed(Instant.EPOCH, ZoneOffset.UTC));

        assertTrue(limiter.tryAcquire("a"));
        assertTrue(limiter.tryAcquire("a"));
        assertFalse(limiter.tryAcquire("a"));
        assertTrue(limiter.tryAcquire("b"));
    }
}
