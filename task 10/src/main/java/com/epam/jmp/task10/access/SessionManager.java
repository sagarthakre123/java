package com.epam.jmp.task10.access;

public final class SessionManager {
    private final AccessChecker access = AccessChecker.getInstance();

    public Session createSession(User user, String accessedPath) {
        if (access.mayAccess(user, accessedPath)) {
            return new Session(user);
        }
        throw new InsufficientRightsException(user, accessedPath);
    }
}
