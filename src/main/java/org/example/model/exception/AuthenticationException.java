package org.example.model.exception;

/** Failed login or missing session. */
public class AuthenticationException extends DomainException {

    public AuthenticationException(String message) {
        super(message);
    }
}
