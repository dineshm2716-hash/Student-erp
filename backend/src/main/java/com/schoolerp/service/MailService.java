package com.schoolerp.service;

import com.schoolerp.entity.User;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/** DEV STUB: prints the reset link to the console. In production replace with JavaMailSender and never log the link. */
@Service
@Slf4j
public class MailService {
    @Value("${app.frontend-url}") private String frontendUrl;

    public void sendPasswordReset(User u, String rawToken) {
        log.warn("[DEV MAIL] Password reset for {} -> {}/reset-password?token={}", u.getEmail(), frontendUrl, rawToken);
    }
}
