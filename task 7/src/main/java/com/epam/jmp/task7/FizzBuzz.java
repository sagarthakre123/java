package com.epam.jmp.task7;

public final class FizzBuzz {
    private FizzBuzz() {
    }

    public static String fizzBuzz(int number) {
        if (number % 15 == 0) {
            return "FizzBuzz";
        }
        if (number % 3 == 0) {
            return "Fizz";
        }
        if (number % 5 == 0) {
            return "Buzz";
        }
        return Integer.toString(number);
    }

    public static String calculate(int number) {
        return fizzBuzz(number);
    }
}
