package com.epam.jmp.task10.access;

public final class Session {
    private final User user;

    public Session(User user) {
        if (user == null) {
            throw new IllegalArgumentException("Session user must not be null");
        }
        this.user = user;
    }

    public User getUser() {
        return user;
    }
}
