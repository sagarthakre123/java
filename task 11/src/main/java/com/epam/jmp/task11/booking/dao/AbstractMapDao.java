package com.epam.jmp.task11.booking.dao;

import com.epam.jmp.task11.booking.storage.InMemoryStorage;

import java.util.List;
import java.util.Optional;

public abstract class AbstractMapDao<T> implements EntityDao<T> {
    private InMemoryStorage storage;

    public void setStorage(InMemoryStorage storage) {
        this.storage = storage;
    }

    protected abstract String namespace();

    protected abstract Class<T> entityType();

    protected abstract long idOf(T entity);

    @Override
    public T save(T entity) {
        storage.put(namespace(), idOf(entity), entity);
        return entity;
    }

    @Override
    public Optional<T> findById(long id) {
        return storage.get(namespace(), id, entityType());
    }

    @Override
    public List<T> findAll() {
        return storage.list(namespace(), entityType());
    }

    @Override
    public boolean deleteById(long id) {
        return storage.delete(namespace(), id);
    }

    public long nextId() {
        return storage.nextId(namespace());
    }
}
