package com.epam.jmp.task7;

public final class RomanNumeralConverter {
    private static final int[] VALUES = {1000, 900, 500, 400, 100, 90, 50, 40, 10, 9, 5, 4, 1};
    private static final String[] NUMERALS = {
        "M", "CM", "D", "CD", "C", "XC", "L", "XL", "X", "IX", "V", "IV", "I"
    };

    private RomanNumeralConverter() {
    }

    public static String toRoman(int number) {
        if (number < 1 || number > 3999) {
            throw new IllegalArgumentException("Roman numeral range is 1 to 3999.");
        }
        StringBuilder result = new StringBuilder();
        int remaining = number;
        for (int index = 0; index < VALUES.length; index++) {
            while (remaining >= VALUES[index]) {
                result.append(NUMERALS[index]);
                remaining -= VALUES[index];
            }
        }
        return result.toString();
    }
}
