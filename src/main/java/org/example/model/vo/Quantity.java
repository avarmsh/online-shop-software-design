package org.example.model.vo;

import org.example.model.exception.InvalidQuantityException;

/** A whole number of items, at least 1. */
public record Quantity(int value) {

    public Quantity {
        if (value < 1) {
            throw new InvalidQuantityException("Quantity must be at least 1");
        }
    }

    public static Quantity of(int value) {
        return new Quantity(value);
    }

    public Quantity plus(Quantity other) {
        return new Quantity(value + other.value);
    }
}
