package com.solvrae.workforcemanagement.identity.internal.security;

import java.time.Clock;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import lombok.RequiredArgsConstructor;

/** Batas percobaan per kunci per menit. Disimpan di memori, jadi berlaku per instance aplikasi. */
@RequiredArgsConstructor
public class LoginRateLimiter {
    private record Window(long minute, int count) {
    }

    private final Map<String, Window> windows = new ConcurrentHashMap<>();
    private final int limit;
    private final Clock clock;

    public boolean tryAcquire(String key) {
        long minute = clock.millis() / 60_000;
        if (windows.size() > 10_000) {
            windows.values().removeIf(window -> window.minute() < minute);
        }
        Window window = windows.compute(key, (k, old) -> old == null || old.minute() != minute
                ? new Window(minute, 1) : new Window(minute, old.count() + 1));
        return window.count() <= limit;
    }
}
