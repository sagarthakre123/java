package com.epam.jmp.task5.cache;

import java.util.Objects;

public final class CacheEntry {
    private final String value;

    public CacheEntry(String value) {
        this.value = Objects.requireNonNull(value, "value");
    }

    public String value() {
        return value;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof CacheEntry cacheEntry)) {
            return false;
        }
        return value.equals(cacheEntry.value);
    }

    @Override
    public int hashCode() {
        return value.hashCode();
    }
}
