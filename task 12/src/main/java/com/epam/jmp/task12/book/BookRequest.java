package com.epam.jmp.task12.book;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record BookRequest(
        @NotBlank @Size(max = 200) String title,
        @NotBlank @Size(max = 160) String author,
        @NotBlank @Size(max = 32) String isbn,
        @NotNull LocalDate publishedOn,
        @NotNull @DecimalMin("0.00") BigDecimal price) {
}
