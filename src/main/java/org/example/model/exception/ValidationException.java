package org.example.model.exception;

/** Invalid input. */
public class ValidationException extends DomainException {

    public ValidationException(String message) {
        super(message);
    }
}
