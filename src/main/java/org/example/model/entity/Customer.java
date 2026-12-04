package org.example.model.entity;

import java.time.LocalDateTime;
import org.example.model.enums.UserRole;
import org.example.model.vo.ContactInfo;
import org.example.model.vo.PasswordHash;

/** A customer of the shop; owns an address book. */
public class Customer extends User {

    private final AddressBook addressBook = new AddressBook();

    public Customer(String id, String fullName, ContactInfo contactInfo, PasswordHash passwordHash,
                    LocalDateTime createdAt) {
        super(id, fullName, contactInfo, passwordHash, createdAt);
    }

    @Override
    public UserRole getRole() {
        return UserRole.CUSTOMER;
    }

    public AddressBook getAddressBook() {
        return addressBook;
    }
}
