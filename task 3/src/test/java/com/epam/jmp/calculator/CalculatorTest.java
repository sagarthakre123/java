package com.epam.jmp.calculator;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CalculatorTest {
    private final Calculator calculator = new Calculator();

    @Test
    void performsAdditionWithTwoThreeAndFourArguments() {
        assertEquals(7, calculator.add(3, 4));
        assertEquals(12, calculator.add(3, 4, 5));
        assertEquals(18, calculator.add(3, 4, 5, 6));
    }

    @Test
    void performsSubtractionDivisionAndMultiplication() {
        assertEquals(2, calculator.sub(5, 3));
        assertEquals(3, calculator.div(9, 3));
        assertEquals(24, calculator.mult(6, 4));
    }

    @Test
    void calculatesSquareRoot() {
        assertEquals(3.0, calculator.sqrt(9), 0.000001);
    }
}
