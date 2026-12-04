package org.example.model.entity;

import java.time.LocalDateTime;

/** A password reset token: limited in time and usable only once. */
public class PasswordResetToken {

    private final String token;
    private final String userId;
    private final LocalDateTime expiresAt;
    private boolean used;

    public PasswordResetToken(String token, String userId, LocalDateTime expiresAt) {
        this.token = token;
        this.userId = userId;
        this.expiresAt = expiresAt;
    }

    public boolean isUsable(LocalDateTime now) {
        return !used && now.isBefore(expiresAt);
    }

    public void markUsed() {
        this.used = true;
    }

    public String getToken() {
        return token;
    }

    public String getUserId() {
        return userId;
    }
}
