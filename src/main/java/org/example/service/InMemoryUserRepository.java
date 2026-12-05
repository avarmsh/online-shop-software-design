package org.example.service;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import org.example.model.entity.User;
import org.example.model.exception.NotFoundException;
import org.example.model.vo.Email;
import org.example.model.vo.PhoneNumber;

/** Keeps the users in memory. */
public class InMemoryUserRepository implements UserRepository {

    private final Map<String, User> usersById = new LinkedHashMap<>();

    @Override
    public void save(User user) {
        usersById.put(user.getId(), user);
    }

    @Override
    public User getById(String userId) {
        User user = usersById.get(userId);
        if (user == null) {
            throw new NotFoundException("User", userId);
        }
        return user;
    }

    @Override
    public Optional<User> findByEmail(Email email) {
        return usersById.values().stream().filter(u -> u.getEmail().filter(email::equals).isPresent()).findFirst();
    }

    @Override
    public Optional<User> findByPhone(PhoneNumber phone) {
        return usersById.values().stream().filter(u -> u.getPhone().filter(phone::equals).isPresent()).findFirst();
    }
}