package com.epam.jmp.task5.cache;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.TreeMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.LongAdder;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.LongSupplier;

public final class SimpleLfuCacheService implements CacheService {
    public static final int DEFAULT_MAX_SIZE = 100_000;
    public static final Duration DEFAULT_TTL = Duration.ofSeconds(5);

    private final int maxSize;
    private final long ttlNanos;
    private final RemovalListener removalListener;
    private final LongSupplier ticker;
    private final ReentrantLock lock = new ReentrantLock();
    private final Map<String, Node> entries = new java.util.HashMap<>();
    private final TreeMap<Long, LinkedHashSet<String>> keysByFrequency = new TreeMap<>();
    private final LongAdder putCount = new LongAdder();
    private final LongAdder totalPutNanos = new LongAdder();
    private final LongAdder evictionCount = new LongAdder();
    private final ScheduledExecutorService cleaner;

    public SimpleLfuCacheService() {
        this(DEFAULT_MAX_SIZE, DEFAULT_TTL, RemovalListener.logging());
    }

    public SimpleLfuCacheService(int maxSize, Duration ttl, RemovalListener removalListener) {
        this(maxSize, ttl, removalListener, System::nanoTime, true);
    }

    SimpleLfuCacheService(
            int maxSize,
            Duration ttl,
            RemovalListener removalListener,
            LongSupplier ticker,
            boolean scheduleCleanup) {
        if (maxSize <= 0) {
            throw new IllegalArgumentException("maxSize must be positive");
        }
        this.maxSize = maxSize;
        this.ttlNanos = Objects.requireNonNull(ttl, "ttl").toNanos();
        if (ttlNanos <= 0) {
            throw new IllegalArgumentException("ttl must be positive");
        }
        this.removalListener = Objects.requireNonNull(removalListener, "removalListener");
        this.ticker = Objects.requireNonNull(ticker, "ticker");
        if (scheduleCleanup) {
            cleaner = Executors.newSingleThreadScheduledExecutor(task -> {
                Thread thread = new Thread(task, "simple-lfu-cache-cleaner");
                thread.setDaemon(true);
                return thread;
            });
            long cleanupIntervalNanos = Math.max(
                    1,
                    Math.min(TimeUnit.MILLISECONDS.toNanos(100), ttlNanos / 10));
            cleaner.scheduleWithFixedDelay(
                    this::cleanUp,
                    cleanupIntervalNanos,
                    cleanupIntervalNanos,
                    TimeUnit.NANOSECONDS);
        } else {
            cleaner = null;
        }
    }

    @Override
    public Optional<CacheEntry> get(String key) {
        Objects.requireNonNull(key, "key");
        List<RemovalNotification> removals = new ArrayList<>(1);
        Optional<CacheEntry> result;
        lock.lock();
        try {
            Node node = entries.get(key);
            if (node == null) {
                result = Optional.empty();
            } else if (isExpired(node, ticker.getAsLong())) {
                removeLocked(key, node, RemovalCause.EXPIRED, removals);
                result = Optional.empty();
            } else {
                recordAccess(key, node, ticker.getAsLong());
                result = Optional.of(node.value);
            }
        } finally {
            lock.unlock();
        }
        notifyRemovals(removals);
        return result;
    }

    @Override
    public void put(String key, CacheEntry value) {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(value, "value");
        long started = ticker.getAsLong();
        List<RemovalNotification> removals = new ArrayList<>();
        lock.lock();
        try {
            long now = ticker.getAsLong();
            Node existing = entries.get(key);
            if (existing != null && isExpired(existing, now)) {
                removeLocked(key, existing, RemovalCause.EXPIRED, removals);
                existing = null;
            }
            if (existing != null) {
                existing.value = value;
                recordAccess(key, existing, now);
            } else {
                if (entries.size() >= maxSize) {
                    expireEntriesLocked(now, removals);
                }
                if (entries.size() >= maxSize) {
                    evictLeastFrequentlyUsed(removals);
                }
                Node added = new Node(value, now);
                entries.put(key, added);
                addToFrequency(key, added.frequency);
            }
        } finally {
            lock.unlock();
            putCount.increment();
            totalPutNanos.add(Math.max(0, ticker.getAsLong() - started));
        }
        notifyRemovals(removals);
    }

    @Override
    public CacheStatistics statistics() {
        long count = putCount.sum();
        double average = count == 0 ? 0.0 : (double) totalPutNanos.sum() / count;
        return new CacheStatistics(count, average, evictionCount.sum());
    }

    @Override
    public int size() {
        cleanUp();
        lock.lock();
        try {
            return entries.size();
        } finally {
            lock.unlock();
        }
    }

    @Override
    public void cleanUp() {
        List<RemovalNotification> removals = new ArrayList<>();
        lock.lock();
        try {
            expireEntriesLocked(ticker.getAsLong(), removals);
        } finally {
            lock.unlock();
        }
        notifyRemovals(removals);
    }

    @Override
    public void close() {
        if (cleaner != null) {
            cleaner.shutdownNow();
        }
    }

    private void recordAccess(String key, Node node, long now) {
        removeFromFrequency(key, node.frequency);
        node.frequency = Math.incrementExact(node.frequency);
        node.lastAccessNanos = now;
        addToFrequency(key, node.frequency);
    }

    private void addToFrequency(String key, long frequency) {
        keysByFrequency.computeIfAbsent(frequency, ignored -> new LinkedHashSet<>()).add(key);
    }

    private void removeFromFrequency(String key, long frequency) {
        LinkedHashSet<String> keys = keysByFrequency.get(frequency);
        keys.remove(key);
        if (keys.isEmpty()) {
            keysByFrequency.remove(frequency);
        }
    }

    private void evictLeastFrequentlyUsed(List<RemovalNotification> removals) {
        Map.Entry<Long, LinkedHashSet<String>> leastFrequent = keysByFrequency.firstEntry();
        String key = leastFrequent.getValue().iterator().next();
        Node node = entries.get(key);
        removeLocked(key, node, RemovalCause.SIZE, removals);
    }

    private void expireEntriesLocked(long now, List<RemovalNotification> removals) {
        Iterator<Map.Entry<String, Node>> iterator = entries.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<String, Node> entry = iterator.next();
            if (isExpired(entry.getValue(), now)) {
                iterator.remove();
                removeFromFrequency(entry.getKey(), entry.getValue().frequency);
                evictionCount.increment();
                removals.add(new RemovalNotification(entry.getKey(), entry.getValue().value, RemovalCause.EXPIRED));
            }
        }
    }

    private void removeLocked(
            String key,
            Node node,
            RemovalCause cause,
            List<RemovalNotification> removals) {
        entries.remove(key);
        removeFromFrequency(key, node.frequency);
        if (cause == RemovalCause.SIZE || cause == RemovalCause.EXPIRED) {
            evictionCount.increment();
        }
        removals.add(new RemovalNotification(key, node.value, cause));
    }

    private boolean isExpired(Node node, long now) {
        return now - node.lastAccessNanos >= ttlNanos;
    }

    private void notifyRemovals(List<RemovalNotification> removals) {
        removals.forEach(removalListener::onRemoval);
    }

    private static final class Node {
        private CacheEntry value;
        private long frequency = 1;
        private long lastAccessNanos;

        private Node(CacheEntry value, long lastAccessNanos) {
            this.value = value;
            this.lastAccessNanos = lastAccessNanos;
        }
    }
}
