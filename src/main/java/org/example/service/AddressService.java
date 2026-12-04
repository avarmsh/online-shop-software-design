package org.example.service;

import java.util.List;
import org.example.model.entity.Address;
import org.example.model.entity.AddressBook;
import org.example.model.vo.AddressDetails;

/** Manages the address book of the logged-in customer. */
public class AddressService {

    private final UserService userService;
    private final IdGenerator ids = new IdGenerator("A");

    public AddressService(UserService userService) {
        this.userService = userService;
    }

    public Address addAddress(String sessionId, AddressDetails details, boolean makeDefault) {
        AddressBook book = bookOf(sessionId);
        Address address = new Address(ids.next(), details);
        book.add(address);
        if (makeDefault) {
            book.setDefault(address.getId());
        }
        return address;
    }

    public void updateAddress(String sessionId, String addressId, AddressDetails details) {
        bookOf(sessionId).update(addressId, details);
    }

    public void removeAddress(String sessionId, String addressId) {
        bookOf(sessionId).remove(addressId);
    }

    public void setDefaultAddress(String sessionId, String addressId) {
        bookOf(sessionId).setDefault(addressId);
    }

    public List<Address> listAddresses(String sessionId) {
        return bookOf(sessionId).list();
    }

    private AddressBook bookOf(String sessionId) {
        return userService.requireCustomer(sessionId).getAddressBook();
    }
}
