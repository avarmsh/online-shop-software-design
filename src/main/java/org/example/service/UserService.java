package org.example.service;

import java.time.LocalDateTime;
import java.util.Optional;
import org.example.model.entity.Admin;
import org.example.model.entity.Customer;
import org.example.model.entity.User;
import org.example.model.exception.DuplicateException;
import org.example.model.vo.ContactInfo;
import org.example.model.vo.Email;
import org.example.model.vo.PasswordHash;
import org.example.model.vo.PhoneNumber;
import org.example.model.vo.Profile;

/** Registration and profile of users (storage and access checks live in other classes). */
public class UserService {

    /** Parsed contact values; a missing value is null. */
    private record Contacts(Email email, PhoneNumber phone) {
    }

    private final UserRepository users;
    private final AccessGuard access;
    private final IdGenerator ids = new IdGenerator("U");

    public UserService(UserRepository users, AccessGuard access) {
        this.users = users;
        this.access = access;
    }

    public Customer registerCustomer(String fullName, String email, String phone, String password) {
        ContactInfo contactInfo = parseContactInfo(email, phone, Optional.empty());
        Customer customer = new Customer(ids.next(), fullName, contactInfo,
                PasswordHash.fromPlainText(password), LocalDateTime.now());
        users.save(customer);
        return customer;
    }

    public Admin registerAdmin(String fullName, String email, String phone, String password) {
        ContactInfo contactInfo = parseContactInfo(email, phone, Optional.empty());
        Admin admin = new Admin(ids.next(), fullName, contactInfo,
                PasswordHash.fromPlainText(password), LocalDateTime.now());
        users.save(admin);
        return admin;
    }

    public Profile getProfile(String sessionId) {
        return access.requireLoggedIn(sessionId).toProfile();
    }

    public void updateProfile(String sessionId, String fullName, String email, String phone) {
        User user = access.requireLoggedIn(sessionId);
        ContactInfo contactInfo = parseContactInfo(email, phone, Optional.of(user.getId()));
        user.updateProfile(fullName, contactInfo);
    }

    private ContactInfo parseContactInfo(String email, String phone, Optional<String> ownerId) {
        Contacts contacts = new Contacts(
                isBlank(email) ? null : Email.of(email),
                isBlank(phone) ? null : PhoneNumber.of(phone));
        ContactInfo contactInfo = ContactInfo.of(Optional.ofNullable(contacts.email()),
                Optional.ofNullable(contacts.phone()));
        if (contacts.email() != null && isUsedByOther(users.findByEmail(contacts.email()), ownerId)) {
            throw new DuplicateException("This email is already registered");
        }
        if (contacts.phone() != null && isUsedByOther(users.findByPhone(contacts.phone()), ownerId)) {
            throw new DuplicateException("This mobile number is already registered");
        }
        return contactInfo;
    }

    private boolean isUsedByOther(Optional<User> holder, Optional<String> ownerId) {
        return holder.isPresent() && !(ownerId.isPresent() && holder.get().getId().equals(ownerId.get()));
    }

    private static boolean isBlank(String text) {
        return text == null || text.isBlank();
    }
}