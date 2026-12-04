package org.example.model.exception;

/** A paid order cannot be paid again. */
public class AlreadyPaidException extends BusinessRuleException {

    public AlreadyPaidException() {
        super("This order is already paid.");
    }
}
