package com.epam.jmp.task12.book;

public class DuplicateBookIsbnException extends RuntimeException {
    public DuplicateBookIsbnException(String isbn) {
        super("A book with ISBN " + isbn + " already exists");
    }
}
