package com.schoolerp.security;

import com.schoolerp.exception.ApiException;
import org.springframework.stereotype.Service;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Brute-force protection: 5 wrong passwords lock that login for 15 minutes (in-memory; use Redis if you run several servers). */
@Service
public class LoginAttemptService {
    private static final int MAX = 5;
    private static final Duration LOCK = Duration.ofMinutes(15);
    private record State(int count, Instant lockedUntil) {}
    private final Map<String, State> attempts = new ConcurrentHashMap<>();

    public void checkNotLocked(String key) {
        State s = attempts.get(key);
        if (s != null && s.lockedUntil() != null && s.lockedUntil().isAfter(Instant.now()))
            throw ApiException.tooMany("Too many failed attempts. Please try again in 15 minutes.");
    }
    public void recordFailure(String key) {
        attempts.merge(key, new State(1, null), (old, ignored) -> {
            int c = old.count() + 1;
            return c >= MAX ? new State(0, Instant.now().plus(LOCK)) : new State(c, null);
        });
    }
    public void reset(String key) { attempts.remove(key); }
}
