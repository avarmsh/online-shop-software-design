package org.example.model.exception;

/** A product in the cart is unavailable or inactive. */
public class UnavailableProductException extends BusinessRuleException {

    public UnavailableProductException(String productNames) {
        super("Unavailable or inactive product(s): " + productNames);
    }
}
