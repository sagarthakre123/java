package com.epam.jmp.task10.access;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SessionManagerTest {
    private final SessionManager sessionManager = new SessionManager();

    @Test
    void createsSessionWhenUserHasRequiredAccess() {
        User user = new User("alice");

        Session session = sessionManager.createSession(user, "/profile/settings");

        assertSame(user, session.getUser());
    }

    @Test
    void createsAdminSessionForRestrictedPath() {
        User user = new User("admin");

        Session session = sessionManager.createSession(user, "/admin/users");

        assertSame(user, session.getUser());
    }

    @Test
    void rejectsUserWithoutSufficientAccess() {
        User user = new User("guest");

        InsufficientRightsException exception = assertThrows(
                InsufficientRightsException.class,
                () -> sessionManager.createSession(user, "/profile"));

        assertEquals(user, exception.getUser());
        assertEquals("/profile", exception.getAccessedPath());
    }

    @Test
    void rejectsUnknownUserAndUnconfiguredPath() {
        assertThrows(InsufficientRightsException.class,
                () -> sessionManager.createSession(new User("unknown"), "/public"));
        assertThrows(InsufficientRightsException.class,
                () -> sessionManager.createSession(new User("admin"), "/not-configured"));
    }

    @Test
    void createsADistinctSessionForEachRequest() {
        User user = new User("alice");

        Session first = sessionManager.createSession(user, "/profile");
        Session second = sessionManager.createSession(user, "/profile");

        assertNotSame(first, second);
    }

    @Test
    void singletonInstancesAreShared() {
        assertSame(AccessChecker.getInstance(), AccessChecker.getInstance());
        assertSame(ServerConfig.getInstance(), ServerConfig.getInstance());
    }
}
