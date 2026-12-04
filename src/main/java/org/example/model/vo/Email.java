package org.example.model.vo;

import java.util.Locale;
import java.util.regex.Pattern;
import org.example.model.exception.ValidationException;

/** A valid email address (format checked, letters normalised to lower case). */
public record Email(String value) {

    private static final Pattern FORMAT =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}$");

    public Email {
        if (value == null) {
            throw new ValidationException("Email must not be empty");
        }
        value = value.trim().toLowerCase(Locale.ROOT);
        if (!FORMAT.matcher(value).matches()) {
            throw new ValidationException("Invalid email format: " + value);
        }
    }

    public static Email of(String value) {
        return new Email(value);
    }

    @Override
    public String toString() {
        return value;
    }
}
