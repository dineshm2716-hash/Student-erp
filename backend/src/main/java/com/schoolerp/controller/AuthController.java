package com.schoolerp.controller;

import com.schoolerp.dto.Dtos.*;
import com.schoolerp.entity.User;
import com.schoolerp.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.time.Duration;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private static final String COOKIE = "refresh_token";
    private final AuthService auth;
    @Value("${app.cookie-secure}") private boolean secure;
    @Value("${app.cookie-same-site}") private String sameSite;
    @Value("${app.jwt.refresh-days}") private long refreshDays;

    /** Refresh token lives ONLY in an HttpOnly cookie (JavaScript cannot read it). The access token is returned in JSON. */
    private ResponseCookie cookie(String value, Duration maxAge) {
        return ResponseCookie.from(COOKIE, value).httpOnly(true).secure(secure).sameSite(sameSite).path("/api/auth").maxAge(maxAge).build();
    }
    private ResponseEntity<AuthResponse> respond(AuthService.Session s) {
        return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE, cookie(s.refreshToken(), Duration.ofDays(refreshDays)).toString()).body(s.body());
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest r) { return respond(auth.login(r)); }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refresh(@CookieValue(name = COOKIE, required = false) String token) { return respond(auth.refresh(token)); }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@CookieValue(name = COOKIE, required = false) String token) {
        auth.logout(token);
        return ResponseEntity.noContent().header(HttpHeaders.SET_COOKIE, cookie("", Duration.ZERO).toString()).build();
    }

    @PostMapping("/forgot-password")
    public Map<String, String> forgot(@Valid @RequestBody ForgotRequest r) {
        auth.forgotPassword(r.email());
        return Map.of("message", "If that email is registered, a reset link has been sent.");
    }

    @PostMapping("/reset-password")
    public Map<String, String> reset(@Valid @RequestBody ResetRequest r) {
        auth.resetPassword(r);
        return Map.of("message", "Password updated. You can now sign in.");
    }

    @GetMapping("/me")
    public UserInfo me(@AuthenticationPrincipal User u) { return auth.info(u); }

    @PostMapping("/change-password")
    public Map<String, String> change(@AuthenticationPrincipal User u, @Valid @RequestBody ChangePasswordRequest r) {
        auth.changePassword(u, r);
        return Map.of("message", "Password changed. Other devices will be signed out.");
    }
}
