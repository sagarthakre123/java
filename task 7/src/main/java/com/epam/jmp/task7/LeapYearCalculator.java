package com.epam.jmp.task7;

public final class LeapYearCalculator {
    private LeapYearCalculator() {
    }

    public static boolean isLeapYear(int year) {
        if (year <= 0) {
            throw new IllegalArgumentException("Year must be a positive integer.");
        }
        return year % 400 == 0 || (year % 4 == 0 && year % 100 != 0);
    }
}
