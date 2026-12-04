package org.example.model.vo;

import java.util.Optional;
import org.example.model.exception.ValidationException;

/** How to reach a user: email or phone or both, never neither. */
public record ContactInfo(Optional<Email> email, Optional<PhoneNumber> phone) {

    public ContactInfo {
        if (email == null || phone == null || (email.isEmpty() && phone.isEmpty())) {
            throw new ValidationException("Email or mobile number is required");
        }
    }

    public static ContactInfo of(Optional<Email> email, Optional<PhoneNumber> phone) {
        return new ContactInfo(email, phone);
    }

    public String primary() {
        return email.map(Email::toString).orElseGet(() -> phone.orElseThrow().toString());
    }
}
