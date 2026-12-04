package org.example.model.vo;

import org.example.model.exception.ValidationException;

/** Details of an address (title, recipient, phone, country, city, address line, postal code). */
public record AddressDetails(String title, String recipientName, PhoneNumber phone, String country,
                             String city, String addressLine, String postalCode) {

    public AddressDetails {
        requireText(title, "Address title");
        requireText(recipientName, "Recipient name");
        requireText(country, "Country");
        requireText(city, "City");
        requireText(addressLine, "Address");
        requireText(postalCode, "Postal code");
        if (phone == null) {
            throw new ValidationException("Phone number is required");
        }
    }

    public static AddressDetails of(String title, String recipientName, String phone, String country,
                                    String city, String addressLine, String postalCode) {
        return new AddressDetails(title, recipientName, PhoneNumber.of(phone), country, city,
                addressLine, postalCode);
    }

    private static void requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new ValidationException(field + " must not be empty");
        }
    }
}
