package com.solvrae.workforcemanagement.identity.internal.security;

import java.time.Clock;
import org.springframework.stereotype.Component;
import com.solvrae.workforcemanagement.common.exception.TooManyRequestsException;

/**
 * Batas percobaan per akun. Login dibatasi per pasangan IP dan loginId supaya karyawan yang memakai
 * Wi-Fi yang sama tidak saling menghabiskan jatah.
 */
@Component
public class AccountThrottle {
    private final LoginRateLimiter limiter;

    public AccountThrottle(SecurityProperties properties) {
        this.limiter = new LoginRateLimiter(properties.loginRequestsPerMinute(), Clock.systemUTC());
    }

    public void check(String key) {
        if (!limiter.tryAcquire(key)) {
            throw new TooManyRequestsException("Throttled " + key);
        }
    }
}
