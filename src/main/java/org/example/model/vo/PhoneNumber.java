package org.example.model.vo;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.example.model.exception.ValidationException;

/** A valid Iranian mobile number, always stored as 09XXXXXXXXX. */
public record PhoneNumber(String value) {

    private static final Pattern FORMAT = Pattern.compile("^(?:\\+98|0098|98|0)?(9\\d{9})$");

    public PhoneNumber {
        if (value == null) {
            throw new ValidationException("Phone number must not be empty");
        }
        String cleaned = value.replaceAll("[\\s-]", "");
        Matcher matcher = FORMAT.matcher(cleaned);
        if (!matcher.matches()) {
            throw new ValidationException("Invalid mobile number: " + value);
        }
        value = "0" + matcher.group(1);
    }

    public static PhoneNumber of(String value) {
        return new PhoneNumber(value);
    }

    @Override
    public String toString() {
        return value;
    }
}
