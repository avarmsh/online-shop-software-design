package org.example.model.entity;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.example.model.exception.NotFoundException;
import org.example.model.vo.AddressDetails;

/** The address book of one customer; at most one address is the default. */
public class AddressBook {

    private final Map<String, Address> addresses = new LinkedHashMap<>();

    public void add(Address address) {
        addresses.put(address.getId(), address);
        if (address.isDefaultAddress()) {
            setDefault(address.getId());
        }
    }

    public Address get(String addressId) {
        Address address = addresses.get(addressId);
        if (address == null) {
            throw new NotFoundException("Address", addressId);
        }
        return address;
    }

    public void update(String addressId, AddressDetails newDetails) {
        get(addressId).changeDetails(newDetails);
    }

    public void remove(String addressId) {
        get(addressId);
        addresses.remove(addressId);
    }

    public void setDefault(String addressId) {
        Address chosen = get(addressId);
        addresses.values().forEach(a -> a.markDefault(false));
        chosen.markDefault(true);
    }

    public Optional<Address> defaultAddress() {
        return addresses.values().stream().filter(Address::isDefaultAddress).findFirst();
    }

    public List<Address> list() {
        return new ArrayList<>(addresses.values());
    }
}
