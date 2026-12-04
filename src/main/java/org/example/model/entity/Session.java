package org.example.model.entity;

import java.time.LocalDateTime;

/** A login session; it is closed on logout. */
public class Session {

    private final String id;
    private final String userId;
    private final LocalDateTime startedAt;
    private boolean active = true;

    public Session(String id, String userId, LocalDateTime startedAt) {
        this.id = id;
        this.userId = userId;
        this.startedAt = startedAt;
    }

    public void end() {
        this.active = false;
    }

    public String getId() {
        return id;
    }

    public String getUserId() {
        return userId;
    }

    public LocalDateTime getStartedAt() {
        return startedAt;
    }

    public boolean isActive() {
        return active;
    }
}
