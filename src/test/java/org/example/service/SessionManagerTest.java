package org.example.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.example.model.entity.Session;
import org.example.model.exception.AuthenticationException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Tests for the SessionManager abstraction and its SessionService implementation. */
class SessionManagerTest {

    /** A tiny stand-in session manager: proves AuthService needs only the interface. */
    private static class RecordingSessionManager implements SessionManager {
        private final List<String> calls = new ArrayList<>();

        @Override
        public Session open(String userId) {
            calls.add("open:" + userId);
            return new Session("S-fake", userId, LocalDateTime.now());
        }

        @Override
        public void end(String sessionId) {
            calls.add("end:" + sessionId);
        }

        @Override
        public boolean isActive(String sessionId) {
            return false;
        }

        @Override
        public Session requireActive(String sessionId) {
            throw new AuthenticationException("Please log in first");
        }
    }

    @Test
    @DisplayName("An opened session is active until it is ended")
    void sessionLifecycle() {
        SessionManager manager = new SessionService();
        Session session = manager.open("U1");
        assertTrue(manager.isActive(session.getId()));
        assertEquals("U1", manager.requireActive(session.getId()).getUserId());
        manager.end(session.getId());
        assertFalse(manager.isActive(session.getId()));
    }

    @Test
    @DisplayName("Unknown, null or ended session | AuthenticationException")
    void inactiveSessionsAreRejected() {
        SessionManager manager = new SessionService();
        Session session = manager.open("U1");
        manager.end(session.getId());
        assertThrows(AuthenticationException.class, () -> manager.requireActive(session.getId()));
        assertThrows(AuthenticationException.class, () -> manager.requireActive("S99"));
        assertThrows(AuthenticationException.class, () -> manager.requireActive(null));
    }

    @Test
    @DisplayName("AuthService works with any SessionManager")
    void authServiceUsesOnlyTheInterface() {
        RecordingSessionManager fake = new RecordingSessionManager();
        InMemoryUserRepository repository = new InMemoryUserRepository();
        UserService users = new UserService(repository, new AccessService(new SessionService(), repository));
        AuthService auth = new AuthService(repository, fake);
        String userId = users.registerCustomer("Ali Rezai", "ali@x.com", "", "Customer123").getId();

        auth.login("ali@x.com", "Customer123");
        auth.logout("S-fake");

        assertEquals(List.of("open:" + userId, "end:S-fake"), fake.calls);
    }
}