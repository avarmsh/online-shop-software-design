package org.example.service;

import org.example.model.entity.Session;
import org.example.model.entity.User;
import org.example.model.exception.AuthenticationException;
import org.example.model.exception.ValidationException;

/** Login and logout (sessions are opened and closed through SessionManager). */
public class AuthService {

    private final UserService userService;
    private final SessionManager sessionService;

    public AuthService(UserService userService, SessionManager sessionService) {
        this.userService = userService;
        this.sessionService = sessionService;
    }

    public Session login(String identifier, String password) {
        if (identifier == null || identifier.isBlank() || password == null || password.isEmpty()) {
            throw new ValidationException("Email/mobile and password must not be empty");
        }
        User user = userService.findByIdentifier(identifier)
                .filter(User::isActive)
                .filter(found -> found.passwordMatches(password))
                .orElseThrow(() -> new AuthenticationException("Email/mobile or password is wrong"));
        return sessionService.open(user.getId());
    }

    public void logout(String sessionId) {
        sessionService.end(sessionId);
    }

    public boolean isSessionActive(String sessionId) {
        return sessionService.isActive(sessionId);
    }
}
