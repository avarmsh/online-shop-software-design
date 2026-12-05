package org.example.service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.example.model.entity.PasswordResetToken;
import org.example.model.entity.User;
import org.example.model.exception.NotFoundException;
import org.example.model.exception.ValidationException;

/** Password recovery: creates reset links and uses them to set a new password. */
public class PasswordResetService {

    private static final long RESET_LINK_MINUTES = 30;
    private static final String RESET_URL = "https://shop.example/reset?token=";

    private final UserService userService;
    private final NotificationService notificationService;
    private final Map<String, PasswordResetToken> resetTokens = new HashMap<>();

    public PasswordResetService(UserService userService, NotificationService notificationService) {
        this.userService = userService;
        this.notificationService = notificationService;
    }

    public void requestPasswordReset(String identifier) {
        User user = userService.findByIdentifier(identifier)
                .orElseThrow(() -> new NotFoundException("User", String.valueOf(identifier)));
        String token = UUID.randomUUID().toString();
        resetTokens.put(token, new PasswordResetToken(token, user.getId(),
                LocalDateTime.now().plusMinutes(RESET_LINK_MINUTES)));
        notificationService.sendPasswordResetLink(user.primaryContact(), RESET_URL + token);
    }

    public void resetPassword(String token, String newPassword) {
        resetPassword(token, newPassword, LocalDateTime.now());
    }

    void resetPassword(String token, String newPassword, LocalDateTime now) {
        PasswordResetToken resetToken = resetTokens.get(token == null ? "" : token.trim());
        if (resetToken == null || !resetToken.isUsable(now)) {
            throw new ValidationException("The reset link is invalid, expired or already used");
        }
        userService.changePassword(resetToken.getUserId(), newPassword);
        resetToken.markUsed();
    }
}
