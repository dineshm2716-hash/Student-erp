package com.schoolerp.service;

import com.schoolerp.dto.Dtos.*;
import com.schoolerp.entity.*;
import com.schoolerp.exception.ApiException;
import com.schoolerp.repository.*;
import com.schoolerp.security.JwtService;
import com.schoolerp.security.LoginAttemptService;
import com.schoolerp.util.TokenUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtService jwt;
    private final RefreshTokenRepository refreshTokens;
    private final PasswordResetTokenRepository resetTokens;
    private final LoginAttemptService attempts;
    private final MailService mail;
    private final StudentRepository students;
    private final TeacherRepository teachers;
    private final ParentRepository parents;
    @Value("${app.jwt.refresh-days}") private long refreshDays;

    /** Body goes to the JSON response; refreshToken goes into an HttpOnly cookie. */
    public record Session(AuthResponse body, String refreshToken) {}

    @Transactional
    public Session login(LoginRequest r) {
        String key = r.identifier().trim().toLowerCase();
        attempts.checkNotLocked(key);
        User u = users.findByUsernameOrEmail(key, key).orElse(null);
        // same message for unknown user / wrong password / disabled account -> no user enumeration
        if (u == null || !u.isEnabled() || !encoder.matches(r.password(), u.getPasswordHash())) {
            attempts.recordFailure(key);
            throw ApiException.unauthorized("Invalid username or password");
        }
        attempts.reset(key);
        return issue(u);
    }

    private Session issue(User u) {
        String raw = TokenUtil.randomToken();
        RefreshToken t = new RefreshToken();
        t.setUser(u);
        t.setTokenHash(TokenUtil.sha256(raw));
        t.setExpiresAt(LocalDateTime.now().plusDays(refreshDays));
        refreshTokens.save(t);
        return new Session(new AuthResponse(jwt.generate(u), info(u)), raw);
    }

    /** Refresh-token rotation: every refresh revokes the old token and issues a new one. */
    @Transactional
    public Session refresh(String raw) {
        if (raw == null || raw.isBlank()) throw ApiException.unauthorized("Session expired");
        RefreshToken t = refreshTokens.findByTokenHash(TokenUtil.sha256(raw)).orElseThrow(() -> ApiException.unauthorized("Session expired"));
        if (t.isRevoked() || t.getExpiresAt().isBefore(LocalDateTime.now()) || !t.getUser().isEnabled())
            throw ApiException.unauthorized("Session expired");
        t.setRevoked(true);
        return issue(t.getUser());
    }

    @Transactional
    public void logout(String raw) {
        if (raw == null) return;
        refreshTokens.findByTokenHash(TokenUtil.sha256(raw)).ifPresent(t -> t.setRevoked(true));
    }

    @Transactional
    public void forgotPassword(String email) {
        users.findByEmail(email.trim().toLowerCase()).ifPresent(u -> {
            String raw = TokenUtil.randomToken();
            PasswordResetToken t = new PasswordResetToken();
            t.setUser(u);
            t.setTokenHash(TokenUtil.sha256(raw));
            t.setExpiresAt(LocalDateTime.now().plusMinutes(30));
            resetTokens.save(t);
            mail.sendPasswordReset(u, raw);
        });   // always answer the same way, whether or not the email exists
    }

    @Transactional
    public void resetPassword(ResetRequest r) {
        PasswordResetToken t = resetTokens.findByTokenHash(TokenUtil.sha256(r.token()))
                .filter(x -> !x.isUsed() && x.getExpiresAt().isAfter(LocalDateTime.now()))
                .orElseThrow(() -> ApiException.badRequest("This reset link is invalid or has expired"));
        t.setUsed(true);   // single use
        User u = t.getUser();
        u.setPasswordHash(encoder.encode(r.newPassword()));
        refreshTokens.revokeAll(u.getId());
    }

    @Transactional
    public void changePassword(User principal, ChangePasswordRequest r) {
        User u = users.findById(principal.getId()).orElseThrow();
        if (!encoder.matches(r.currentPassword(), u.getPasswordHash())) throw ApiException.badRequest("Current password is incorrect");
        u.setPasswordHash(encoder.encode(r.newPassword()));
        refreshTokens.revokeAll(u.getId());
    }

    @Transactional(readOnly = true)
    public UserInfo info(User u) {
        Student s = students.findByUserId(u.getId()).orElse(null);
        return new UserInfo(u.getId(), u.getFullName(), u.getEmail(), u.getUsername(),
                u.getRoles().stream().map(r -> r.getName().name()).sorted().toList(),
                s == null ? null : s.getId(),
                teachers.findByUserId(u.getId()).map(Teacher::getId).orElse(null),
                parents.findByUserId(u.getId()).map(ParentGuardian::getId).orElse(null),
                s == null ? null : s.getSection().getId());
    }
}
