package org.example.model.exception;

/** Stock would go below zero. */
public class NegativeStockException extends BusinessRuleException {

    public NegativeStockException(int currentStock, int change) {
        super("Stock cannot go below zero (current: " + currentStock + ", change: " + change + ")");
    }
}
