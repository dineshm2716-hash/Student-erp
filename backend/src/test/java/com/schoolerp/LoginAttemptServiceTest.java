package com.schoolerp;

import com.schoolerp.exception.ApiException;
import com.schoolerp.security.LoginAttemptService;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class LoginAttemptServiceTest {
    @Test void locksAfterFiveFailuresAndResetsOnSuccess() {
        LoginAttemptService s = new LoginAttemptService();
        for (int i = 0; i < 4; i++) s.recordFailure("bob");
        assertDoesNotThrow(() -> s.checkNotLocked("bob"));
        s.recordFailure("bob");
        ApiException e = assertThrows(ApiException.class, () -> s.checkNotLocked("bob"));
        assertEquals(429, e.getStatus().value());
        s.reset("bob");
        assertDoesNotThrow(() -> s.checkNotLocked("bob"));
    }
}
