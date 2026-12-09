package com.epam.jmp.task5.cache;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.Test;

class SimpleLfuCacheServiceTest {
    @Test
    void evictsLeastFrequentlyUsedAndNotifiesListener() {
        List<RemovalNotification> removals = new ArrayList<>();
        try (SimpleLfuCacheService cache = new SimpleLfuCacheService(
                2, Duration.ofSeconds(5), removals::add, System::nanoTime, false)) {
            cache.put("popular", new CacheEntry("A"));
            cache.put("rare", new CacheEntry("B"));
            cache.get("popular");
            cache.get("popular");

            cache.put("new", new CacheEntry("C"));

            assertTrue(cache.get("popular").isPresent());
            assertFalse(cache.get("rare").isPresent());
            assertTrue(cache.get("new").isPresent());
            assertEquals(1, cache.statistics().evictionCount());
            assertEquals("rare", removals.get(0).key());
            assertEquals(RemovalCause.SIZE, removals.get(0).cause());
        }
    }

    @Test
    void expiresEntriesAfterFiveSecondsOfIdleTimeAndCountsEviction() {
        AtomicLong ticker = new AtomicLong();
        List<RemovalNotification> removals = new ArrayList<>();
        try (SimpleLfuCacheService cache = new SimpleLfuCacheService(
                10, Duration.ofSeconds(5), removals::add, ticker::get, false)) {
            cache.put("key", new CacheEntry("value"));
            ticker.set(Duration.ofSeconds(4).toNanos());
            assertTrue(cache.get("key").isPresent());
            ticker.addAndGet(Duration.ofSeconds(4).toNanos());
            assertTrue(cache.get("key").isPresent());

            ticker.addAndGet(Duration.ofSeconds(5).toNanos());
            cache.cleanUp();

            assertFalse(cache.get("key").isPresent());
            assertEquals(RemovalCause.EXPIRED, removals.get(0).cause());
            assertEquals(1, cache.statistics().evictionCount());
        }
    }

    @Test
    void recordsPutCountAndAverageDuration() {
        try (SimpleLfuCacheService cache = new SimpleLfuCacheService(
                10, Duration.ofSeconds(5), ignored -> { }, System::nanoTime, false)) {
            cache.put("one", new CacheEntry("1"));
            cache.put("two", new CacheEntry("2"));

            assertEquals(2, cache.statistics().putCount());
            assertTrue(cache.statistics().averagePutTimeNanos() >= 0);
        }
    }

    @Test
    void supportsConcurrentPutsAndGets() throws Exception {
        try (SimpleLfuCacheService cache = new SimpleLfuCacheService(
                1_000, Duration.ofMinutes(1), ignored -> { })) {
            runConcurrentCacheWork(cache);
            assertEquals(800, cache.size());
        }
    }

    static void runConcurrentCacheWork(CacheService cache) throws Exception {
        int threadCount = 4;
        int entriesPerThread = 200;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<?>> tasks = new ArrayList<>();
        try {
            for (int thread = 0; thread < threadCount; thread++) {
                int threadId = thread;
                tasks.add(executor.submit(() -> {
                    start.await();
                    for (int index = 0; index < entriesPerThread; index++) {
                        String key = threadId + "-" + index;
                        cache.put(key, new CacheEntry(key));
                        assertTrue(cache.get(key).isPresent());
                    }
                    return null;
                }));
            }
            start.countDown();
            for (Future<?> task : tasks) {
                task.get();
            }
        } finally {
            executor.shutdownNow();
        }
    }
}
