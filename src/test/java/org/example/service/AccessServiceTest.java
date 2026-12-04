package org.example.service;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDateTime;
import java.util.Optional;
import org.example.model.entity.Admin;
import org.example.model.entity.Customer;
import org.example.model.entity.Session;
import org.example.model.exception.AccessDeniedException;
import org.example.model.exception.AuthenticationException;
import org.example.model.vo.ContactInfo;
import org.example.model.vo.Email;
import org.example.model.vo.PasswordHash;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Focused tests for the session and role checks extracted from UserService. */
class AccessServiceTest {

    private SessionManager sessions;
    private AccessGuard access;
    private Customer customer;
    private Admin admin;
    private String customerSession;
    private String adminSession;

    @BeforeEach
    void setUp() {
        sessions = new SessionService();
        InMemoryUserRepository repository = new InMemoryUserRepository();
        access = new AccessService(sessions, repository);

        customer = new Customer("U1", "Ali Rezai", contact("ali@x.com"),
                PasswordHash.fromPlainText("Customer123"), LocalDateTime.now());
        admin = new Admin("U2", "Shop Admin", contact("admin@x.com"),
                PasswordHash.fromPlainText("Admin12345"), LocalDateTime.now());
        repository.save(customer);
        repository.save(admin);

        customerSession = sessions.open(customer.getId()).getId();
        adminSession = sessions.open(admin.getId()).getId();
    }

    private static ContactInfo contact(String email) {
        return ContactInfo.of(Optional.of(Email.of(email)), Optional.empty());
    }

    @Test
    @DisplayName("requireLoggedIn returns the user of an active session")
    void loggedInUserIsReturned() {
        assertSame(customer, access.requireLoggedIn(customerSession));
        assertSame(admin, access.requireLoggedIn(adminSession));
    }

    @Test
    @DisplayName("Ended, unknown or null session | AuthenticationException")
    void inactiveSessionIsRejected() {
        Session ended = sessions.open(customer.getId());
        sessions.end(ended.getId());
        assertThrows(AuthenticationException.class, () -> access.requireLoggedIn(ended.getId()));
        assertThrows(AuthenticationException.class, () -> access.requireLoggedIn("S99"));
        assertThrows(AuthenticationException.class, () -> access.requireLoggedIn(null));
    }

    @Test
    @DisplayName("requireCustomer accepts a customer and rejects an admin")
    void customerRoleIsChecked() {
        assertSame(customer, access.requireCustomer(customerSession));
        assertThrows(AccessDeniedException.class, () -> access.requireCustomer(adminSession));
    }

    @Test
    @DisplayName("requireAdmin accepts an admin and rejects a customer")
    void adminRoleIsChecked() {
        assertSame(admin, access.requireAdmin(adminSession));
        assertThrows(AccessDeniedException.class, () -> access.requireAdmin(customerSession));
    }

    @Test
    @DisplayName("Role checks also need an active session | AuthenticationException")
    void roleChecksNeedASession() {
        assertThrows(AuthenticationException.class, () -> access.requireCustomer("S99"));
        assertThrows(AuthenticationException.class, () -> access.requireAdmin(null));
    }
}