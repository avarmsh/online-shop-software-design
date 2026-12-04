package org.example.model.exception;

/** Duplicate email or phone number. */
public class DuplicateException extends DomainException {

    public DuplicateException(String message) {
        super(message);
    }
}
