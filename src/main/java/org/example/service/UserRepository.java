package org.example.service;

import org.example.model.entity.User;

/** Storage of users: the read operations plus saving (only UserService needs to write). */
public interface UserRepository extends UserReader {

    void save(User user);
}