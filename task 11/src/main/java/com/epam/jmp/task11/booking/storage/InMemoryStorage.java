package com.epam.jmp.task11.booking.storage;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public final class InMemoryStorage {
    private final Map<String, Object> data = new ConcurrentHashMap<>();
    private final Map<String, AtomicLong> idSequences = new ConcurrentHashMap<>();

    public void put(String namespace, long id, Object entity) {
        validateNamespace(namespace);
        if (id <= 0 || entity == null) {
            throw new IllegalArgumentException("Storage ID must be positive and entity must not be null");
        }
        data.put(key(namespace, id), entity);
        idSequences.computeIfAbsent(namespace, ignored -> new AtomicLong())
                .accumulateAndGet(id, Math::max);
    }

    public <T> Optional<T> get(String namespace, long id, Class<T> entityType) {
        validateNamespace(namespace);
        Object value = data.get(key(namespace, id));
        if (value == null) {
            return Optional.empty();
        }
        return Optional.of(entityType.cast(value));
    }

    public <T> List<T> list(String namespace, Class<T> entityType) {
        validateNamespace(namespace);
        String prefix = namespace + ":";
        List<Map.Entry<String, Object>> entries = new ArrayList<>();
        data.entrySet().stream()
                .filter(entry -> entry.getKey().startsWith(prefix))
                .forEach(entries::add);
        entries.sort(Comparator.comparingLong(entry ->
                Long.parseLong(entry.getKey().substring(prefix.length()))));
        return entries.stream()
                .map(Map.Entry::getValue)
                .map(entityType::cast)
                .toList();
    }

    public boolean delete(String namespace, long id) {
        validateNamespace(namespace);
        return data.remove(key(namespace, id)) != null;
    }

    public long nextId(String namespace) {
        validateNamespace(namespace);
        return idSequences.computeIfAbsent(namespace, ignored -> new AtomicLong()).incrementAndGet();
    }

    public Map<String, Object> snapshot() {
        return Map.copyOf(data);
    }

    private static String key(String namespace, long id) {
        return namespace + ":" + id;
    }

    private static void validateNamespace(String namespace) {
        if (namespace == null || namespace.isBlank() || namespace.contains(":")) {
            throw new IllegalArgumentException("Storage namespace must be a non-empty label");
        }
    }
}
