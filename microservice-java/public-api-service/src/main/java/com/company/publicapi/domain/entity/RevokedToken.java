package com.company.publicapi.domain.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "revoked_tokens")
public class RevokedToken {

    @Id
    @Column(name = "jti", nullable = false, updatable = false, length = 36)
    private String jti;

    @Column(name = "revoked_at", nullable = false, updatable = false)
    private LocalDateTime revokedAt;

    @Column(name = "expires_at", nullable = false, updatable = false)
    private LocalDateTime expiresAt;

    protected RevokedToken() {}

    public RevokedToken(String jti, LocalDateTime expiresAt) {
        this.jti = jti;
        this.revokedAt = LocalDateTime.now();
        this.expiresAt = expiresAt;
    }

    public String getJti() { return jti; }
    public LocalDateTime getRevokedAt() { return revokedAt; }
    public LocalDateTime getExpiresAt() { return expiresAt; }
}