package org.example.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.example.model.exception.NotFoundException;
import org.example.model.exception.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Tests for PasswordResetService and for the split between NotificationService and SentMessageLog. */
class PasswordResetServiceTest {

    /** A sender that implements ONLY the sending contract (it has no message log). */
    private static class SenderOnly implements NotificationService {
        private final List<String> contacts = new ArrayList<>();
        private final List<String> links = new ArrayList<>();

        @Override
        public void sendPasswordResetLink(String contact, String link) {
            contacts.add(contact);
            links.add(link);
        }
    }

    private UserRepository repository;
    private UserService users;
    private SenderOnly sender;
    private PasswordResetService passwordReset;
    private String userId;

    @BeforeEach
    void setUp() {
        repository = new InMemoryUserRepository();
        users = new UserService(repository, new AccessService(new SessionService(), repository));
        sender = new SenderOnly();
        passwordReset = new PasswordResetService(repository, sender);
        userId = users.registerCustomer("Ali Rezai", "ali@x.com", "", "Customer123").getId();
    }

    @Test
    @DisplayName("Reset request works with a sender that has no message log | link sent to the user")
    void requestSendsLinkThroughSenderOnly() {
        passwordReset.requestPasswordReset("ali@x.com");

        assertEquals(List.of("ali@x.com"), sender.contacts);
        assertEquals(1, sender.links.size());
        assertTrue(sender.links.get(0).startsWith("https://shop.example/reset?token="));
    }

    @Test
    @DisplayName("Reset request for an unknown user | NotFoundException and nothing is sent")
    void requestForUnknownUserIsRejected() {
        assertThrows(NotFoundException.class, () -> passwordReset.requestPasswordReset("nobody@x.com"));
        assertTrue(sender.links.isEmpty());
    }

    @Test
    @DisplayName("Reset with a null, blank or unknown token | ValidationException, password unchanged")
    void invalidTokensAreRejected() {
        passwordReset.requestPasswordReset("ali@x.com");

        assertThrows(ValidationException.class, () -> passwordReset.resetPassword(null, "NewPass123"));
        assertThrows(ValidationException.class, () -> passwordReset.resetPassword("  ", "NewPass123"));
        assertThrows(ValidationException.class, () -> passwordReset.resetPassword("no-such-token", "NewPass123"));
        assertTrue(repository.getById(userId).passwordMatches("Customer123"));
    }
}