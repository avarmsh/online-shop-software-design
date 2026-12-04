package org.example.service;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import org.example.model.entity.Session;
import org.example.model.exception.AuthenticationException;

/** Keeps the login sessions; every protected service checks the session here. */
public class SessionService implements SessionManager {

    private final IdGenerator ids = new IdGenerator("S");
    private final Map<String, Session> sessions = new HashMap<>();

    @Override
    public Session open(String userId) {
        Session session = new Session(ids.next(), userId, java.time.LocalDateTime.now());
        sessions.put(session.getId(), session);
        return session;
    }

    @Override
    public void end(String sessionId) {
        find(sessionId).ifPresent(Session::end);
    }

    @Override
    public boolean isActive(String sessionId) {
        return find(sessionId).map(Session::isActive).orElse(false);
    }

    @Override
    public Session requireActive(String sessionId) {
        return find(sessionId)
                .filter(Session::isActive)
                .orElseThrow(() -> new AuthenticationException("Please log in first"));
    }

    private Optional<Session> find(String sessionId) {
        return Optional.ofNullable(sessionId).map(sessions::get);
    }
}