package com.epam.jmp.task7;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PrimeNumberCheckerTest {
    @ParameterizedTest
    @ValueSource(ints = {2, 3, 5, 7, 97, 7919})
    void identifiesPrimes(int number) {
        assertTrue(PrimeNumberChecker.isPrime(number));
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0, 1, 4, 9, 100})
    void identifiesNonPrimes(int number) {
        assertFalse(PrimeNumberChecker.isPrime(number));
    }
}
