package com.epam.jmp.task12.book;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class BookControllerMockMvcTest {

    private BookService service;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        service = mock(BookService.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new BookController(service))
                .setControllerAdvice(new BookExceptionHandler())
                .build();
    }

    @Test
    void listsBooksAsJson() throws Exception {
        when(service.findAll()).thenReturn(List.of(new BookResponse(
                1L, "Clean Code", "Robert C. Martin", "9780132350884",
                LocalDate.of(2008, 8, 1), new BigDecimal("42.50"))));

        mockMvc.perform(get("/api/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Clean Code"))
                .andExpect(jsonPath("$[0].id").value(1));
    }

    @Test
    void returnsNotFoundForMissingBook() throws Exception {
        when(service.findById(99L)).thenThrow(new BookNotFoundException(99L));

        mockMvc.perform(get("/api/books/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Book not found: 99"));
    }
}
