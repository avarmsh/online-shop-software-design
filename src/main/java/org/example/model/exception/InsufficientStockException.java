package org.example.model.exception;

/** Requested quantity is more than the stock. */
public class InsufficientStockException extends BusinessRuleException {

    public InsufficientStockException(String productName, int available) {
        super("Not enough stock for '" + productName + "'. Available: " + available);
    }
}
