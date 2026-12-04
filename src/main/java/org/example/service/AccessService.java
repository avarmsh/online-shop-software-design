package org.example.service;

import org.example.model.entity.Admin;
import org.example.model.entity.Customer;
import org.example.model.entity.User;
import org.example.model.exception.AccessDeniedException;

/** Session and role checks used by every protected service. */
public class AccessService implements AccessGuard {

    private final SessionManager sessionService;
    private final UserReader users;

    public AccessService(SessionManager sessionService, UserReader users) {
        this.sessionService = sessionService;
        this.users = users;
    }

    @Override
    public User requireLoggedIn(String sessionId) {
        return users.getById(sessionService.requireActive(sessionId).getUserId());
    }

    @Override
    public Customer requireCustomer(String sessionId) {
        return requireRole(sessionId, Customer.class, "Only customers can do this");
    }

    @Override
    public Admin requireAdmin(String sessionId) {
        return requireRole(sessionId, Admin.class, "Only the admin can do this");
    }

    private <T extends User> T requireRole(String sessionId, Class<T> role, String message) {
        User user = requireLoggedIn(sessionId);
        if (!role.isInstance(user)) {
            throw new AccessDeniedException(message);
        }
        return role.cast(user);
    }
}