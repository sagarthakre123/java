package com.epam.jmp.task12.book;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class BookRepositoryTest {

    @Autowired
    private BookRepository repository;

    @Test
    void savesAndFindsBookByIsbn() {
        Book saved = repository.save(new Book(
                "Clean Code",
                "Robert C. Martin",
                "9780132350884",
                LocalDate.of(2008, 8, 1),
                new BigDecimal("42.50")));

        assertThat(repository.findById(saved.getId())).contains(saved);
        assertThat(repository.existsByIsbn("9780132350884")).isTrue();
    }
}
