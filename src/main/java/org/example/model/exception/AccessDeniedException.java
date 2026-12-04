package org.example.model.exception;

/** The user is not allowed to do this. */
public class AccessDeniedException extends DomainException {

    public AccessDeniedException(String message) {
        super(message);
    }
}
