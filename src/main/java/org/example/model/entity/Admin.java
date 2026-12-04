package org.example.model.entity;

import java.time.LocalDateTime;
import org.example.model.enums.UserRole;
import org.example.model.vo.ContactInfo;
import org.example.model.vo.PasswordHash;

/** The shop admin; only an admin can open the management area. */
public class Admin extends User {

    public Admin(String id, String fullName, ContactInfo contactInfo, PasswordHash passwordHash,
                 LocalDateTime createdAt) {
        super(id, fullName, contactInfo, passwordHash, createdAt);
    }

    @Override
    public UserRole getRole() {
        return UserRole.ADMIN;
    }
}
