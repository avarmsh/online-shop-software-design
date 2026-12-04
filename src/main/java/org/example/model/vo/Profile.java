package org.example.model.vo;

import java.time.LocalDateTime;
import java.util.Optional;
import org.example.model.enums.UserRole;

/** Read-only view of a profile, without the password. */
public record Profile(String fullName, Optional<String> email, Optional<String> phone, UserRole role,
                      LocalDateTime createdAt) {
}
