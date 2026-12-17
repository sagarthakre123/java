package com.epam.jmp.task12.book;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "books")
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(max = 200)
    @Column(nullable = false, length = 200)
    private String title;

    @NotBlank
    @Size(max = 160)
    @Column(nullable = false, length = 160)
    private String author;

    @NotBlank
    @Size(max = 32)
    @Column(nullable = false, unique = true, length = 32)
    private String isbn;

    @NotNull
    @Column(name = "published_on", nullable = false)
    private LocalDate publishedOn;

    @NotNull
    @DecimalMin("0.00")
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    protected Book() {
    }

    public Book(String title, String author, String isbn, LocalDate publishedOn, BigDecimal price) {
        this.title = title;
        this.author = author;
        this.isbn = isbn;
        this.publishedOn = publishedOn;
        this.price = price;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public String getIsbn() {
        return isbn;
    }

    public LocalDate getPublishedOn() {
        return publishedOn;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void update(String title, String author, String isbn, LocalDate publishedOn, BigDecimal price) {
        this.title = title;
        this.author = author;
        this.isbn = isbn;
        this.publishedOn = publishedOn;
        this.price = price;
    }
}
