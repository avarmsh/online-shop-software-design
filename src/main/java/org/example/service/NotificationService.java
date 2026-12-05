package org.example.service;

/** Interface of the external notification service (sends the password reset link). */
public interface NotificationService {

    void sendPasswordResetLink(String contact, String link);
}
