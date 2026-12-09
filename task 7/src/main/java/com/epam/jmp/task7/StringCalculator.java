package com.epam.jmp.task7;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public final class StringCalculator {
    private StringCalculator() {
    }

    public static int add(String numbers) {
        if (numbers == null) {
            throw new IllegalArgumentException("Input must not be null.");
        }
        if (numbers.isEmpty()) {
            return 0;
        }

        String content = numbers;
        String separator = "[,\\n]";
        if (numbers.startsWith("//")) {
            int delimiterEnd = numbers.indexOf('\n');
            if (delimiterEnd < 0) {
                throw new IllegalArgumentException("Custom delimiter must be followed by a newline.");
            }
            String delimiter = numbers.substring(2, delimiterEnd);
            if (delimiter.isEmpty()) {
                throw new IllegalArgumentException("Custom delimiter must not be empty.");
            }
            separator = Pattern.quote(delimiter);
            content = numbers.substring(delimiterEnd + 1);
        }

        if (content.isEmpty()) {
            return 0;
        }

        List<Integer> negatives = new ArrayList<>();
        int sum = 0;
        for (String token : content.split(separator, -1)) {
            if (token.isBlank()) {
                throw new IllegalArgumentException("Numbers must not be empty.");
            }
            int number = Integer.parseInt(token.trim());
            if (number < 0) {
                negatives.add(number);
            } else if (number <= 1000) {
                sum += number;
            }
        }
        if (!negatives.isEmpty()) {
            throw new IllegalArgumentException("Negative numbers are not allowed: " + negatives);
        }
        return sum;
    }
}
