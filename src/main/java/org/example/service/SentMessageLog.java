package org.example.service;

import java.util.List;

/** Lets the simulated program (and the tests) read what was "sent"; a real sender needs no log. */
public interface SentMessageLog {

    List<String> sentMessages();
}
