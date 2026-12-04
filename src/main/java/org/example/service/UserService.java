package org.example.service;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import org.example.model.entity.Admin;
import org.example.model.entity.Customer;
import org.example.model.entity.User;
import org.example.model.exception.AccessDeniedException;
import org.example.model.exception.DuplicateException;
import org.example.model.exception.NotFoundException;
import org.example.model.exception.ValidationException;
import org.example.model.vo.ContactInfo;
import org.example.model.vo.Email;
import org.example.model.vo.PasswordHash;
import org.example.model.vo.PhoneNumber;
import org.example.model.vo.Profile;

/** Registration, profile, password change and checks of session and role. */
public class UserService {

    /** Parsed contact values; a missing value is null. */
    private record Contacts(Email email, PhoneNumber phone) {
    }

    private final SessionService sessionService;
    private final Map<String, User> usersById = new LinkedHashMap<>();
    private final IdGenerator ids = new IdGenerator("U");

    public UserService(SessionService sessionService) {
        this.sessionService = sessionService;
    }

    public Customer registerCustomer(String fullName, String email, String phone, String password) {
        ContactInfo contactInfo = parseContactInfo(email, phone, Optional.empty());
        Customer customer = new Customer(ids.next(), fullName, contactInfo,
                PasswordHash.fromPlainText(password), LocalDateTime.now());
        usersById.put(customer.getId(), customer);
        return customer;
    }

    public Admin registerAdmin(String fullName, String email, String phone, String password) {
        ContactInfo contactInfo = parseContactInfo(email, phone, Optional.empty());
        Admin admin = new Admin(ids.next(), fullName, contactInfo,
                PasswordHash.fromPlainText(password), LocalDateTime.now());
        usersById.put(admin.getId(), admin);
        return admin;
    }

    public Optional<User> findByIdentifier(String identifier) {
        if (identifier == null || identifier.isBlank()) {
            return Optional.empty();
        }
        try {
            if (identifier.contains("@")) {
                return findByEmail(Email.of(identifier));
            }
            return findByPhone(PhoneNumber.of(identifier));
        } catch (ValidationException e) {
            return Optional.empty();
        }
    }

    public User getById(String userId) {
        User user = usersById.get(userId);
        if (user == null) {
            throw new NotFoundException("User", userId);
        }
        return user;
    }

    public User requireLoggedIn(String sessionId) {
        return getById(sessionService.requireActive(sessionId).getUserId());
    }

    public Customer requireCustomer(String sessionId) {
        if (requireLoggedIn(sessionId) instanceof Customer customer) {
            return customer;
        }
        throw new AccessDeniedException("Only customers can do this");
    }

    public Admin requireAdmin(String sessionId) {
        if (requireLoggedIn(sessionId) instanceof Admin admin) {
            return admin;
        }
        throw new AccessDeniedException("Only the admin can do this");
    }

    public Profile getProfile(String sessionId) {
        return requireLoggedIn(sessionId).toProfile();
    }

    public void updateProfile(String sessionId, String fullName, String email, String phone) {
        User user = requireLoggedIn(sessionId);
        ContactInfo contactInfo = parseContactInfo(email, phone, Optional.of(user.getId()));
        user.updateProfile(fullName, contactInfo);
    }

    public void changePassword(String userId, String newPlainPassword) {
        getById(userId).changePassword(PasswordHash.fromPlainText(newPlainPassword));
    }

    private ContactInfo parseContactInfo(String email, String phone, Optional<String> ownerId) {
        Contacts contacts = new Contacts(
                isBlank(email) ? null : Email.of(email),
                isBlank(phone) ? null : PhoneNumber.of(phone));
        ContactInfo contactInfo = ContactInfo.of(Optional.ofNullable(contacts.email()),
                Optional.ofNullable(contacts.phone()));
        if (contacts.email() != null && isUsedByOther(findByEmail(contacts.email()), ownerId)) {
            throw new DuplicateException("This email is already registered");
        }
        if (contacts.phone() != null && isUsedByOther(findByPhone(contacts.phone()), ownerId)) {
            throw new DuplicateException("This mobile number is already registered");
        }
        return contactInfo;
    }

    private boolean isUsedByOther(Optional<User> holder, Optional<String> ownerId) {
        return holder.isPresent() && !(ownerId.isPresent() && holder.get().getId().equals(ownerId.get()));
    }

    private Optional<User> findByEmail(Email email) {
        return usersById.values().stream().filter(u -> u.getEmail().filter(email::equals).isPresent()).findFirst();
    }

    private Optional<User> findByPhone(PhoneNumber phone) {
        return usersById.values().stream().filter(u -> u.getPhone().filter(phone::equals).isPresent()).findFirst();
    }

    private static boolean isBlank(String text) {
        return text == null || text.isBlank();
    }
}
