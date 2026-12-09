package com.epam.jmp.task5.cache;

import java.util.Objects;

public record RemovalNotification(String key, CacheEntry value, RemovalCause cause) {
    public RemovalNotification {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(value, "value");
        Objects.requireNonNull(cause, "cause");
    }
}
