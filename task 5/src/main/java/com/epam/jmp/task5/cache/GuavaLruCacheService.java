package com.epam.jmp.task5.cache;

import com.google.common.base.Ticker;
import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import java.time.Duration;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.LongAdder;

public final class GuavaLruCacheService implements CacheService {
    private final Cache<String, CacheEntry> cache;
    private final RemovalListener removalListener;
    private final LongAdder putCount = new LongAdder();
    private final LongAdder totalPutNanos = new LongAdder();

    public GuavaLruCacheService() {
        this(SimpleLfuCacheService.DEFAULT_MAX_SIZE,
                SimpleLfuCacheService.DEFAULT_TTL,
                RemovalListener.logging(),
                Ticker.systemTicker());
    }

    public GuavaLruCacheService(int maxSize, Duration ttl, RemovalListener removalListener) {
        this(maxSize, ttl, removalListener, Ticker.systemTicker());
    }

    GuavaLruCacheService(int maxSize, Duration ttl, RemovalListener removalListener, Ticker ticker) {
        if (maxSize <= 0) {
            throw new IllegalArgumentException("maxSize must be positive");
        }
        long ttlNanos = Objects.requireNonNull(ttl, "ttl").toNanos();
        if (ttlNanos <= 0) {
            throw new IllegalArgumentException("ttl must be positive");
        }
        this.removalListener = Objects.requireNonNull(removalListener, "removalListener");
        cache = CacheBuilder.newBuilder()
                .maximumSize(maxSize)
                .concurrencyLevel(1)
                .expireAfterAccess(ttlNanos, TimeUnit.NANOSECONDS)
                .ticker(Objects.requireNonNull(ticker, "ticker"))
                .recordStats()
                .removalListener((com.google.common.cache.RemovalListener<String, CacheEntry>) notification -> notifyRemoval(
                        notification.getKey(), notification.getValue(), notification.getCause()))
                .build();
    }

    @Override
    public Optional<CacheEntry> get(String key) {
        return Optional.ofNullable(cache.getIfPresent(Objects.requireNonNull(key, "key")));
    }

    @Override
    public void put(String key, CacheEntry value) {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(value, "value");
        long started = System.nanoTime();
        try {
            cache.put(key, value);
        } finally {
            putCount.increment();
            totalPutNanos.add(Math.max(0, System.nanoTime() - started));
        }
    }

    @Override
    public CacheStatistics statistics() {
        long count = putCount.sum();
        double average = count == 0 ? 0.0 : (double) totalPutNanos.sum() / count;
        return new CacheStatistics(count, average, cache.stats().evictionCount());
    }

    @Override
    public int size() {
        cleanUp();
        return (int) cache.size();
    }

    @Override
    public void cleanUp() {
        cache.cleanUp();
    }

    @Override
    public void close() {
        cleanUp();
    }

    private void notifyRemoval(String key, CacheEntry value, com.google.common.cache.RemovalCause cause) {
        com.google.common.cache.RemovalCause actualCause = Objects.requireNonNull(cause, "cause");
        com.epam.jmp.task5.cache.RemovalCause mappedCause = switch (actualCause) {
            case SIZE -> com.epam.jmp.task5.cache.RemovalCause.SIZE;
            case EXPIRED -> com.epam.jmp.task5.cache.RemovalCause.EXPIRED;
            case REPLACED -> com.epam.jmp.task5.cache.RemovalCause.REPLACED;
            case EXPLICIT -> com.epam.jmp.task5.cache.RemovalCause.EXPLICIT;
            case COLLECTED -> com.epam.jmp.task5.cache.RemovalCause.COLLECTED;
        };
        removalListener.onRemoval(new RemovalNotification(key, value, mappedCause));
    }
}
