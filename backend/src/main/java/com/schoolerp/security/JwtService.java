package com.schoolerp.security;

import com.schoolerp.entity.User;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Service
public class JwtService {
    private final SecretKey key;
    private final long accessMinutes;

    public JwtService(@Value("${app.jwt.secret}") String secret, @Value("${app.jwt.access-minutes}") long accessMinutes) {
        if (secret.length() < 32) throw new IllegalStateException("JWT_SECRET must be at least 32 characters");
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.accessMinutes = accessMinutes;
    }

    public String generate(User u) {
        Date now = new Date();
        return Jwts.builder()
                .subject(u.getId().toString())
                .claim("roles", u.getRoles().stream().map(r -> r.getName().name()).toList())
                .issuedAt(now)
                .expiration(new Date(now.getTime() + accessMinutes * 60_000))
                .signWith(key)
                .compact();
    }

    /** Verifies signature + expiry; throws JwtException if anything is wrong. */
    public Long parseUserId(String token) {
        String sub = Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload().getSubject();
        return Long.valueOf(sub);
    }
}
