package org.example.model.vo;

import java.math.BigDecimal;
import java.math.RoundingMode;
import org.example.model.exception.ValidationException;

/** An amount of money with two decimals; it does addition and multiplication itself. */
public record Money(BigDecimal amount) implements Comparable<Money> {

    public static final Money ZERO = new Money(BigDecimal.ZERO);

    public Money {
        if (amount == null) {
            throw new ValidationException("Amount must not be null");
        }
        amount = amount.setScale(2, RoundingMode.HALF_UP);
    }

    public static Money of(long value) {
        return new Money(BigDecimal.valueOf(value));
    }

    public static Money parse(String text) {
        if (text == null || text.isBlank()) {
            throw new ValidationException("Amount must not be empty");
        }
        try {
            return new Money(new BigDecimal(text.trim().replace(",", "")));
        } catch (NumberFormatException e) {
            throw new ValidationException("Invalid amount: " + text);
        }
    }

    public Money plus(Money other) {
        return new Money(amount.add(other.amount));
    }

    public Money times(int factor) {
        return new Money(amount.multiply(BigDecimal.valueOf(factor)));
    }

    public boolean isNegative() {
        return amount.signum() < 0;
    }

    @Override
    public int compareTo(Money other) {
        return amount.compareTo(other.amount);
    }

    @Override
    public String toString() {
        return amount.toPlainString();
    }
}
