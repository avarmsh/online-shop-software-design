package org.example.model.exception;

/** Parent of all domain errors. */
public class DomainException extends RuntimeException {

    public DomainException(String message) {
        super(message);
    }
}
