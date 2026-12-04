package org.example.model.exception;

/** The paid amount does not match the order. */
public class PaymentMismatchException extends BusinessRuleException {

    public PaymentMismatchException() {
        super("The paid amount does not match the order amount.");
    }
}
