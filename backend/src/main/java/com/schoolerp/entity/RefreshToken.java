package com.schoolerp.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

@Entity @Table(name = "refresh_tokens") @Getter @Setter
public class RefreshToken extends BaseEntity {
    @ManyToOne(optional = false) private User user;
    @Column(nullable = false, unique = true, length = 64) private String tokenHash;   // only the SHA-256 hash is stored
    @Column(nullable = false) private LocalDateTime expiresAt;
    private boolean revoked;
}
