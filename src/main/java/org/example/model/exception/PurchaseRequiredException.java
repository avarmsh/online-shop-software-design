package org.example.model.exception;

/** Review without buying the product. */
public class PurchaseRequiredException extends BusinessRuleException {

    public PurchaseRequiredException() {
        super("Only customers who bought this product can review it.");
    }
}
