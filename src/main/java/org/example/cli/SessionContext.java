package org.example.cli;

import java.util.Optional;
import org.example.model.enums.UserRole;
import org.example.model.exception.AuthenticationException;

/** Keeps the login state of the current user in the CLI (only the session id, no business data). */
public class SessionContext {

    private record Login(String sessionId, String displayName, UserRole role) {
    }

    private Optional<Login> login = Optional.empty();

    public void start(String sessionId, String displayName, UserRole role) {
        login = Optional.of(new Login(sessionId, displayName, role));
    }

    public void clear() {
        login = Optional.empty();
    }

    public boolean isLoggedIn() {
        return login.isPresent();
    }

    public boolean isCustomer() {
        return hasRole(UserRole.CUSTOMER);
    }

    public boolean isAdmin() {
        return hasRole(UserRole.ADMIN);
    }

    public String sessionId() {
        return current().sessionId();
    }

    public String displayName() {
        return current().displayName();
    }

    private boolean hasRole(UserRole role) {
        return login.map(l -> l.role() == role).orElse(false);
    }

    private Login current() {
        return login.orElseThrow(() -> new AuthenticationException("Please log in first"));
    }
}
