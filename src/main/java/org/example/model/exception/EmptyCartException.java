package org.example.model.exception;

/** The cart is empty. */
public class EmptyCartException extends BusinessRuleException {

    public EmptyCartException() {
        super("The cart is empty.");
    }
}
