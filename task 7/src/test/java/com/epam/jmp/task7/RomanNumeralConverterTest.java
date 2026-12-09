package com.epam.jmp.task7;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RomanNumeralConverterTest {
    @ParameterizedTest
    @CsvSource({
        "1,I",
        "4,IV",
        "9,IX",
        "58,LVIII",
        "1994,MCMXCIV",
        "3999,MMMCMXCIX"
    })
    void convertsTypicalNumbers(int number, String expected) {
        assertEquals(expected, RomanNumeralConverter.toRoman(number));
    }

    @Test
    void rejectsNumbersOutsideSupportedRange() {
        assertThrows(IllegalArgumentException.class, () -> RomanNumeralConverter.toRoman(0));
        assertThrows(IllegalArgumentException.class, () -> RomanNumeralConverter.toRoman(4000));
    }
}
