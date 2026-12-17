package com.epam.jmp.task11.booking.dao;

import java.util.List;
import java.util.Optional;

public interface EntityDao<T> {
    T save(T entity);

    Optional<T> findById(long id);

    List<T> findAll();

    boolean deleteById(long id);
}
