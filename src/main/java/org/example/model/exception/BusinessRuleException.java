package org.example.model.exception;

/** A business rule was violated. */
public class BusinessRuleException extends DomainException {

    public BusinessRuleException(String message) {
        super(message);
    }
}
