package com.epam.jmp.task12.book;

import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class BookServiceTest {

    private BookRepository repository;
    private SimpleMeterRegistry meterRegistry;
    private BookService service;

    @BeforeEach
    void setUp() {
        repository = mock(BookRepository.class);
        meterRegistry = new SimpleMeterRegistry();
        service = new BookService(repository, meterRegistry);
    }

    @Test
    void createStoresBookAndIncrementsMetric() {
        BookRequest request = request("9780132350884");
        when(repository.existsByIsbn(request.isbn())).thenReturn(false);
        when(repository.save(org.mockito.ArgumentMatchers.any(Book.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        BookResponse response = service.create(request);

        assertThat(response.title()).isEqualTo("Clean Code");
        assertThat(meterRegistry.counter("books.created").count()).isEqualTo(1);
    }

    @Test
    void createRejectsDuplicateIsbn() {
        BookRequest request = request("9780132350884");
        when(repository.existsByIsbn(request.isbn())).thenReturn(true);

        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(DuplicateBookIsbnException.class);
    }

    @Test
    void findByIdReportsMissingBook() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(99L))
                .isInstanceOf(BookNotFoundException.class);
    }

    @Test
    void deleteRemovesBookAndIncrementsMetric() {
        Book book = new Book("Clean Code", "Robert C. Martin", "9780132350884",
                LocalDate.of(2008, 8, 1), new BigDecimal("42.50"));
        when(repository.findById(1L)).thenReturn(Optional.of(book));

        service.delete(1L);

        verify(repository).delete(book);
        assertThat(meterRegistry.counter("books.deleted").count()).isEqualTo(1);
    }

    private BookRequest request(String isbn) {
        return new BookRequest("Clean Code", "Robert C. Martin", isbn,
                LocalDate.of(2008, 8, 1), new BigDecimal("42.50"));
    }
}
