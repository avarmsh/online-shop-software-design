package org.example.service;

import java.util.List;

/** Interface of the external notification service (sends the password reset link). */
public interface NotificationService {

    void sendPasswordResetLink(String contact, String link);

    List<String> sentMessages();
}
