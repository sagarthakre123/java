package com.epam.jmp.task11.booking.domain;

public final class User {
    private final long id;
    private final String name;
    private final String email;

    public User(long id, String name, String email) {
        if (id <= 0) {
            throw new IllegalArgumentException("User ID must be positive");
        }
        this.id = id;
        this.name = requireText(name, "name");
        this.email = requireText(email, "email");
    }

    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("User " + field + " must not be blank");
        }
        return value;
    }
}
