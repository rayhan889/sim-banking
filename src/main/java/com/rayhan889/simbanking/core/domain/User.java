package com.rayhan889.simbanking.core.domain;

import java.time.Instant;
import java.util.UUID;

public record User(
        UUID id,
        String email,
        String passwordHash,
        Role role,
        UserStatus status,
        int failedLogins,
        Instant lockedUntil,
        Instant createdAt) {

    public User {
        if (id == null || role == null || status == null || createdAt == null) {
            throw new IllegalArgumentException("id, role, status and createdAt are required");
        }
        if (email == null || email.isBlank() || !email.equals(email.toLowerCase())) {
            throw new IllegalArgumentException("email must be non-blank and lower case");
        }
        if (passwordHash == null || passwordHash.isBlank()) {
            throw new IllegalArgumentException("passwordHash is required");
        }
        if (failedLogins < 0) {
            throw new IllegalArgumentException("failedLogins must not be negative");
        }
    }

    public boolean isLockedAt(Instant now) {
        return status == UserStatus.LOCKED && lockedUntil != null && lockedUntil.isAfter(now);
    }
}
