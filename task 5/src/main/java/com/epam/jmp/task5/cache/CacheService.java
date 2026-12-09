package com.epam.jmp.task5.cache;

import java.util.Optional;

public interface CacheService extends AutoCloseable {
    Optional<CacheEntry> get(String key);

    void put(String key, CacheEntry value);

    CacheStatistics statistics();

    int size();

    void cleanUp();

    @Override
    void close();
}
