package org.example.service;

import org.example.model.entity.Admin;
import org.example.model.entity.Customer;
import org.example.model.entity.User;

/** Checks that a session is active and that its user has the needed role. */
public interface AccessGuard {

    User requireLoggedIn(String sessionId);

    Customer requireCustomer(String sessionId);

    Admin requireAdmin(String sessionId);
}