package org.example.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.util.Optional;
import org.example.model.entity.Customer;
import org.example.model.exception.NotFoundException;
import org.example.model.vo.ContactInfo;
import org.example.model.vo.Email;
import org.example.model.vo.PasswordHash;
import org.example.model.vo.PhoneNumber;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Focused tests for the user storage extracted from UserService. */
class InMemoryUserRepositoryTest {

    private InMemoryUserRepository repository;
    private Customer ali;

    @BeforeEach
    void setUp() {
        repository = new InMemoryUserRepository();
        ContactInfo contact = ContactInfo.of(Optional.of(Email.of("ali@x.com")),
                Optional.of(PhoneNumber.of("09121234567")));
        ali = new Customer("U1", "Ali Rezai", contact, PasswordHash.fromPlainText("Customer123"),
                LocalDateTime.now());
        repository.save(ali);
    }

    @Test
    @DisplayName("A saved user is found by id")
    void findsSavedUserById() {
        assertSame(ali, repository.getById("U1"));
    }

    @Test
    @DisplayName("An unknown id | NotFoundException")
    void unknownIdIsRejected() {
        assertThrows(NotFoundException.class, () -> repository.getById("U99"));
    }

    @Test
    @DisplayName("A saved user is found by email and by phone")
    void findsByEmailAndPhone() {
        assertEquals(Optional.of(ali), repository.findByEmail(Email.of("ali@x.com")));
        assertEquals(Optional.of(ali), repository.findByPhone(PhoneNumber.of("09121234567")));
        assertTrue(repository.findByEmail(Email.of("other@x.com")).isEmpty());
    }

    @Test
    @DisplayName("findByIdentifier accepts email or phone and ignores bad text")
    void findsByIdentifier() {
        assertEquals(Optional.of(ali), repository.findByIdentifier("ali@x.com"));
        assertEquals(Optional.of(ali), repository.findByIdentifier("09121234567"));
        assertTrue(repository.findByIdentifier("not-a-number").isEmpty());
        assertTrue(repository.findByIdentifier("  ").isEmpty());
        assertTrue(repository.findByIdentifier(null).isEmpty());
    }
}