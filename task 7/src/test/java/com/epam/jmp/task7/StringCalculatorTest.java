package com.epam.jmp.task7;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class StringCalculatorTest {
    @Test
    void emptyStringReturnsZero() {
        assertEquals(0, StringCalculator.add(""));
    }

    @Test
    void addsCommaSeparatedNumbers() {
        assertEquals(6, StringCalculator.add("1,2,3"));
    }

    @Test
    void supportsNewlines() {
        assertEquals(6, StringCalculator.add("1\n2,3"));
    }

    @Test
    void supportsCustomDelimiter() {
        assertEquals(3, StringCalculator.add("//;\n1;2"));
    }

    @Test
    void ignoresNumbersGreaterThanOneThousand() {
        assertEquals(2, StringCalculator.add("2,1001"));
    }

    @Test
    void rejectsNegativeNumbersWithTheCompleteList() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> StringCalculator.add("1,-2,3,-4"));
        assertEquals("Negative numbers are not allowed: [-2, -4]", exception.getMessage());
    }
}
