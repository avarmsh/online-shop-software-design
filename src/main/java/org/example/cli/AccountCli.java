package org.example.cli;

import java.util.Optional;
import org.example.model.entity.Address;
import org.example.model.vo.AddressDetails;
import org.example.model.vo.Profile;

/** Profile and address book pages. */
public class AccountCli {

    private final ConsoleIO io;
    private final ServiceBundle services;
    private final SessionContext context;

    public AccountCli(ConsoleIO io, ServiceBundle services, SessionContext context) {
        this.io = io;
        this.services = services;
        this.context = context;
    }

    public void showProfile() {
        io.println(CliFormatter.profileText(services.users().getProfile(context.sessionId())));
    }

    public void editProfile() {
        Profile profile = services.users().getProfile(context.sessionId());
        String fullName = io.promptWithDefault("Full name", profile.fullName());
        String email = io.promptWithDefault("Email", profile.email().orElse(""));
        String phone = io.promptWithDefault("Mobile number", profile.phone().orElse(""));
        services.users().updateProfile(context.sessionId(), fullName, email, phone);
        io.println("Your profile was updated.");
    }

    public void manageAddresses() {
        new Menu("My addresses", "Back")
                .add("Show addresses", this::listAddresses)
                .add("Add address", this::addAddress)
                .add("Edit address", this::editAddress)
                .add("Remove address", this::removeAddress)
                .add("Choose default address", this::chooseDefault)
                .runLoop(io);
    }

    private void listAddresses() {
        var addresses = services.addresses().listAddresses(context.sessionId());
        if (addresses.isEmpty()) {
            io.println("You have no saved address.");
            return;
        }
        addresses.forEach(a -> io.println("- " + CliFormatter.addressLine(a)));
    }

    private void addAddress() {
        AddressDetails details = readAddressDetails(Optional.empty());
        boolean makeDefault = io.confirm("Make this your default address?");
        services.addresses().addAddress(context.sessionId(), details, makeDefault);
        io.println("The address was saved.");
    }

    private void editAddress() {
        Optional<Address> address = chooseAddress("Which address do you want to edit?");
        if (address.isPresent()) {
            AddressDetails details = readAddressDetails(Optional.of(address.get().getDetails()));
            services.addresses().updateAddress(context.sessionId(), address.get().getId(), details);
            io.println("The address was updated.");
        }
    }

    private void removeAddress() {
        Optional<Address> address = chooseAddress("Which address do you want to remove?");
        if (address.isPresent()) {
            services.addresses().removeAddress(context.sessionId(), address.get().getId());
            io.println("The address was removed.");
        }
    }

    private void chooseDefault() {
        Optional<Address> address = chooseAddress("Which address should be the default?");
        if (address.isPresent()) {
            services.addresses().setDefaultAddress(context.sessionId(), address.get().getId());
            io.println("The default address was changed.");
        }
    }

    private Optional<Address> chooseAddress(String title) {
        return io.choose(title, services.addresses().listAddresses(context.sessionId()),
                CliFormatter::addressLine);
    }

    private AddressDetails readAddressDetails(Optional<AddressDetails> old) {
        String title = io.promptWithDefault("Title (e.g. Home)", old.map(AddressDetails::title).orElse(""));
        String recipient = io.promptWithDefault("Recipient name", old.map(AddressDetails::recipientName).orElse(""));
        String phone = io.promptWithDefault("Mobile number", old.map(d -> d.phone().toString()).orElse(""));
        String country = io.promptWithDefault("Country", old.map(AddressDetails::country).orElse(""));
        String city = io.promptWithDefault("City", old.map(AddressDetails::city).orElse(""));
        String line = io.promptWithDefault("Address", old.map(AddressDetails::addressLine).orElse(""));
        String postalCode = io.promptWithDefault("Postal code", old.map(AddressDetails::postalCode).orElse(""));
        return AddressDetails.of(title, recipient, phone, country, city, line, postalCode);
    }
}
