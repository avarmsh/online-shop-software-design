package org.example.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** A test implementation that keeps the messages in memory. */
public class InMemoryNotificationService implements NotificationService, SentMessageLog {

    private final List<String> messages = new ArrayList<>();

    @Override
    public void sendPasswordResetLink(String contact, String link) {
        messages.add("To " + contact + ": " + link);
    }

    @Override
    public List<String> sentMessages() {
        return Collections.unmodifiableList(messages);
    }
}
