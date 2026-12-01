package com.clearscan.backend.model;

import jakarta.persistence.*;
import java.time.Instant;

/**
 * Represents one anonymous visitor session.
 * Identity is a cryptographically random token stored in an HttpOnly cookie;
 * nothing in the payload reveals or repeats across sessions.
 */
@Entity
@Table(name = "anonymous_sessions", indexes = {
    @Index(name = "idx_session_token", columnList = "sessionToken", unique = true),
    @Index(name = "idx_session_created", columnList = "createdAt")
})
public class AnonymousSession {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    /** Opaque random identifier – this is the value placed in the session cookie. */
    @Column(nullable = false, length = 256, unique = true)
    private String sessionToken;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant lastAccessedAt;

    @PrePersist
    void prePersist() {
        if (id == null) id = java.util.UUID.randomUUID().toString();
        if (sessionToken == null || sessionToken.isBlank())
            sessionToken = generateToken();
        if (createdAt == null) createdAt = Instant.now();
        if (lastAccessedAt == null) lastAccessedAt = Instant.now();
    }

    public void touch() {
        this.lastAccessedAt = Instant.now();
    }

    public boolean isExpired(int maxAgeSeconds) {
        if (maxAgeSeconds <= 0) return false;
        return createdAt.plusSeconds(maxAgeSeconds).isBefore(Instant.now());
    }

    private static String generateToken() {
        byte[] bytes = new byte[32];
        java.security.SecureRandom.getInstanceStrong().nextBytes(bytes);
        return java.util.Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    // ── getters/setters ────────────────────────────────────────────────────────

    public String getId()           { return id; }
    public String getSessionToken() { return sessionToken; }
    public Instant getCreatedAt()   { return createdAt; }
    public Instant getLastAccessedAt() { return lastAccessedAt; }

    public void setCreatedAt(Instant createdAt)   { this.createdAt = createdAt; }
    public void setLastAccessedAt(Instant lastAccessedAt) { this.lastAccessedAt = lastAccessedAt; }
}
