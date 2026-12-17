package com.epam.jmp.task12.health;

import com.epam.jmp.task12.book.BookRepository;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Component;

@Component
public class BookStoreHealthIndicator implements HealthIndicator {

    private final BookRepository repository;

    public BookStoreHealthIndicator(BookRepository repository) {
        this.repository = repository;
    }

    @Override
    public Health health() {
        try {
            return Health.up().withDetail("bookCount", repository.count()).build();
        } catch (DataAccessException exception) {
            return Health.down(exception).build();
        }
    }
}
