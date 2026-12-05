package org.example.service;

import java.util.Optional;
import org.example.model.entity.User;
import org.example.model.exception.ValidationException;
import org.example.model.vo.Email;
import org.example.model.vo.PhoneNumber;

/** Read-only view of the stored users (ISP: most services only need to look users up). */
public interface UserReader {

    User getById(String userId);

    Optional<User> findByEmail(Email email);

    Optional<User> findByPhone(PhoneNumber phone);

    /** Finds a user by email (contains "@") or by mobile number; invalid text means "not found". */
    default Optional<User> findByIdentifier(String identifier) {
        if (identifier == null || identifier.isBlank()) {
            return Optional.empty();
        }
        try {
            if (identifier.contains("@")) {
                return findByEmail(Email.of(identifier));
            }
            return findByPhone(PhoneNumber.of(identifier));
        } catch (ValidationException e) {
            return Optional.empty();
        }
    }
}