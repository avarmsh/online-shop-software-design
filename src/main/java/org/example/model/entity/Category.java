package org.example.model.entity;

import org.example.model.exception.ValidationException;

/** A product category (active or inactive). */
public class Category {

    private final String id;
    private final String name;
    private boolean active = true;

    public Category(String id, String name) {
        if (name == null || name.isBlank()) {
            throw new ValidationException("Category name must not be empty");
        }
        this.id = id;
        this.name = name.trim();
    }

    public void deactivate() {
        this.active = false;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public boolean isActive() {
        return active;
    }
}
