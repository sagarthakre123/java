package com.epam.jmp.task5.cache;

import java.util.logging.Logger;

@FunctionalInterface
public interface RemovalListener {
    void onRemoval(RemovalNotification notification);

    static RemovalListener logging() {
        Logger logger = Logger.getLogger("com.epam.jmp.task5.cache");
        return notification -> logger.info(() -> "Removed cache entry key=" + notification.key()
                + ", value=" + notification.value().value() + ", cause=" + notification.cause());
    }
}
