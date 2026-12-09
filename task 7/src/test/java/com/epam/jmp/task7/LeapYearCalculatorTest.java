package com.epam.jmp.task7;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LeapYearCalculatorTest {
    @ParameterizedTest
    @ValueSource(ints = {4, 2000, 2024, 2400})
    void identifiesDivisibleYears(int year) {
        assertTrue(LeapYearCalculator.isLeapYear(year));
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 3, 100, 1900, 2019, 2100})
    void identifiesNonLeapYears(int year) {
        assertFalse(LeapYearCalculator.isLeapYear(year));
    }

    @Test
    void rejectsNonPositiveYears() {
        assertThrows(IllegalArgumentException.class, () -> LeapYearCalculator.isLeapYear(0));
        assertThrows(IllegalArgumentException.class, () -> LeapYearCalculator.isLeapYear(-2000));
    }
}
