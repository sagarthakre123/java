package com.epam.jmp.task12.book;

import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class BookService {

    private final BookRepository repository;
    private final MeterRegistry meterRegistry;

    public BookService(BookRepository repository, MeterRegistry meterRegistry) {
        this.repository = repository;
        this.meterRegistry = meterRegistry;
    }

    @Transactional(readOnly = true)
    public List<BookResponse> findAll() {
        return repository.findAll().stream().map(BookResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public BookResponse findById(Long id) {
        return BookResponse.from(requireBook(id));
    }

    public BookResponse create(BookRequest request) {
        if (repository.existsByIsbn(request.isbn())) {
            throw new DuplicateBookIsbnException(request.isbn());
        }
        Book saved = repository.save(new Book(
                request.title(),
                request.author(),
                request.isbn(),
                request.publishedOn(),
                request.price()));
        meterRegistry.counter("books.created").increment();
        return BookResponse.from(saved);
    }

    public BookResponse update(Long id, BookRequest request) {
        Book book = requireBook(id);
        if (repository.existsByIsbnAndIdNot(request.isbn(), id)) {
            throw new DuplicateBookIsbnException(request.isbn());
        }
        book.update(request.title(), request.author(), request.isbn(), request.publishedOn(), request.price());
        return BookResponse.from(repository.save(book));
    }

    public void delete(Long id) {
        repository.delete(requireBook(id));
        meterRegistry.counter("books.deleted").increment();
    }

    private Book requireBook(Long id) {
        return repository.findById(id).orElseThrow(() -> new BookNotFoundException(id));
    }
}
