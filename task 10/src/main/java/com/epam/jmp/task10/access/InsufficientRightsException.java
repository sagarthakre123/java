package com.epam.jmp.task10.access;

public final class InsufficientRightsException extends RuntimeException {
    private final User user;
    private final String accessedPath;

    public InsufficientRightsException(User user, String accessedPath) {
        super("User " + user + " does not have access to " + accessedPath);
        this.user = user;
        this.accessedPath = accessedPath;
    }

    public User getUser() {
        return user;
    }

    public String getAccessedPath() {
        return accessedPath;
    }
}
