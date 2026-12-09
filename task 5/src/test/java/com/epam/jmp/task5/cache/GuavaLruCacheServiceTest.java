package com.epam.jmp.task5.cache;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.common.base.Ticker;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.Test;

class GuavaLruCacheServiceTest {
    @Test
    void evictsLeastRecentlyUsedAndNotifiesListener() {
        List<RemovalNotification> removals = new ArrayList<>();
        try (GuavaLruCacheService cache = new GuavaLruCacheService(
                2, Duration.ofSeconds(5), removals::add, Ticker.systemTicker())) {
            cache.put("recent", new CacheEntry("A"));
            cache.put("least-recent", new CacheEntry("B"));
            cache.get("recent");

            cache.put("new", new CacheEntry("C"));
            cache.cleanUp();

            assertTrue(cache.get("recent").isPresent());
            assertFalse(cache.get("least-recent").isPresent());
            assertTrue(cache.get("new").isPresent());
            assertEquals(1, cache.statistics().evictionCount());
            assertEquals("least-recent", removals.get(0).key());
            assertEquals(RemovalCause.SIZE, removals.get(0).cause());
        }
    }

    @Test
    void expiresEntriesAfterAccessAndRecordsStatistics() {
        AtomicLong tickerValue = new AtomicLong();
        Ticker ticker = new Ticker() {
            @Override
            public long read() {
                return tickerValue.get();
            }
        };
        List<RemovalNotification> removals = new ArrayList<>();
        try (GuavaLruCacheService cache = new GuavaLruCacheService(
                10, Duration.ofSeconds(5), removals::add, ticker)) {
            cache.put("key", new CacheEntry("value"));
            tickerValue.set(Duration.ofSeconds(4).toNanos());
            assertTrue(cache.get("key").isPresent());
            tickerValue.addAndGet(Duration.ofSeconds(6).toNanos());
            cache.cleanUp();

            assertFalse(cache.get("key").isPresent());
            assertEquals(RemovalCause.EXPIRED, removals.get(0).cause());
            assertEquals(1, cache.statistics().putCount());
            assertEquals(1, cache.statistics().evictionCount());
            assertTrue(cache.statistics().averagePutTimeNanos() >= 0);
        }
    }

    @Test
    void supportsConcurrentPutsAndGets() throws Exception {
        try (GuavaLruCacheService cache = new GuavaLruCacheService(
                1_000, Duration.ofMinutes(1), ignored -> { })) {
            SimpleLfuCacheServiceTest.runConcurrentCacheWork(cache);
            assertEquals(800, cache.size());
        }
    }
}
