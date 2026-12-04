package org.example.service;

import org.example.model.entity.Session;

/** Opening, closing and checking login sessions. */
public interface SessionManager {

    Session open(String userId);

    void end(String sessionId);

    boolean isActive(String sessionId);

    Session requireActive(String sessionId);
}