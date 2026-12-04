package org.example.model.exception;

/** Quantity is less than 1. */
public class InvalidQuantityException extends ValidationException {

    public InvalidQuantityException(String message) {
        super(message);
    }
}
