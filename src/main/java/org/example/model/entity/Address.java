package org.example.model.entity;

import org.example.model.vo.AddressDetails;

/** A saved address with its own id. */
public class Address {

    private final String id;
    private AddressDetails details;
    private boolean defaultAddress;

    public Address(String id, AddressDetails details) {
        this.id = id;
        this.details = details;
    }

    public void changeDetails(AddressDetails newDetails) {
        this.details = newDetails;
    }

    public void markDefault(boolean value) {
        this.defaultAddress = value;
    }

    public String getId() {
        return id;
    }

    public AddressDetails getDetails() {
        return details;
    }

    public boolean isDefaultAddress() {
        return defaultAddress;
    }
}
