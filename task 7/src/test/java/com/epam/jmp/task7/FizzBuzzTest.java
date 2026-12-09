package com.epam.jmp.task7;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FizzBuzzTest {
    @ParameterizedTest
    @CsvSource({
        "1,1",
        "3,Fizz",
        "5,Buzz",
        "15,FizzBuzz",
        "30,FizzBuzz",
        "7,7"
    })
    void convertsNumbers(int number, String expected) {
        assertEquals(expected, FizzBuzz.fizzBuzz(number));
        assertEquals(expected, FizzBuzz.calculate(number));
    }

    @Test
    void handlesNegativeMultiples() {
        assertEquals("Fizz", FizzBuzz.fizzBuzz(-3));
        assertEquals("Buzz", FizzBuzz.fizzBuzz(-5));
    }
}
