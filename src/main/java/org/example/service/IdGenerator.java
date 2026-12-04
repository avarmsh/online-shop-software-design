package org.example.service;

import java.util.concurrent.atomic.AtomicInteger;

/** Makes readable ids such as 1P and 2O (counter followed by a prefix). */
public class IdGenerator {

    private final String prefix;
    private final AtomicInteger counter = new AtomicInteger();

    public IdGenerator(String prefix) {
        this.prefix = prefix;
    }

    public String next() {
        return counter.incrementAndGet() + prefix;
    }
}
