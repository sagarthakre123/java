package com.epam.jmp.task10.access;

public final class AccessChecker {
    private final ServerConfig config = ServerConfig.getInstance();

    private AccessChecker() {
    }

    public static AccessChecker getInstance() {
        return InstanceHolder.INSTANCE;
    }

    public boolean mayAccess(User user, String path) {
        AccessLevel userLevel = config.getAccessLevel(user);
        AccessLevel requiredLevel = config.getRequiredAccessLevel(path);
        return userLevel != null && userLevel.meets(requiredLevel);
    }

    private static final class InstanceHolder {
        private static final AccessChecker INSTANCE = new AccessChecker();
    }
}
