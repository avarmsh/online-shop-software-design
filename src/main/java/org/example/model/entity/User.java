package org.example.model.entity;

import java.time.LocalDateTime;
import java.util.Optional;
import org.example.model.enums.UserRole;
import org.example.model.exception.ValidationException;
import org.example.model.vo.ContactInfo;
import org.example.model.vo.Email;
import org.example.model.vo.PasswordHash;
import org.example.model.vo.PhoneNumber;
import org.example.model.vo.Profile;

/** Base class of customer and admin: name, contact info, profile and password changes. */
public abstract class User {

    private final String id;
    private final LocalDateTime createdAt;
    private String fullName;
    private ContactInfo contactInfo;
    private PasswordHash passwordHash;
    private boolean active = true;

    protected User(String id, String fullName, ContactInfo contactInfo, PasswordHash passwordHash,
                   LocalDateTime createdAt) {
        requireName(fullName);
        this.id = id;
        this.fullName = fullName.trim();
        this.contactInfo = contactInfo;
        this.passwordHash = passwordHash;
        this.createdAt = createdAt;
    }

    public abstract UserRole getRole();

    public void updateProfile(String newFullName, ContactInfo newContactInfo) {
        requireName(newFullName);
        this.fullName = newFullName.trim();
        this.contactInfo = newContactInfo;
    }

    public void changePassword(PasswordHash newPasswordHash) {
        this.passwordHash = newPasswordHash;
    }

    public boolean passwordMatches(String plainText) {
        return passwordHash.matches(plainText);
    }

    public Profile toProfile() {
        return new Profile(fullName, getEmail().map(Email::toString), getPhone().map(PhoneNumber::toString),
                getRole(), createdAt);
    }

    /** A short name that hides personal information, e.g. "Ali R.". */
    public String displayAlias() {
        String[] parts = fullName.split("\\s+");
        if (parts.length == 1) {
            return parts[0];
        }
        return parts[0] + " " + parts[parts.length - 1].charAt(0) + ".";
    }

    public String primaryContact() {
        return contactInfo.primary();
    }

    public void deactivate() {
        this.active = false;
    }

    private static void requireName(String name) {
        if (name == null || name.isBlank()) {
            throw new ValidationException("Full name must not be empty");
        }
    }

    public String getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public Optional<Email> getEmail() {
        return contactInfo.email();
    }

    public Optional<PhoneNumber> getPhone() {
        return contactInfo.phone();
    }

    public boolean isActive() {
        return active;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
