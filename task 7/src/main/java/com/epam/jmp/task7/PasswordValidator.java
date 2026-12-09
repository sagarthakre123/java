package com.epam.jmp.task7;

public final class PasswordValidator {
    private static final int MINIMUM_LENGTH = 8;

    private PasswordValidator() {
    }

    public static boolean isValid(String password) {
        if (password == null || password.length() < MINIMUM_LENGTH) {
            return false;
        }
        boolean hasUppercase = false;
        boolean hasLowercase = false;
        boolean hasDigit = false;
        for (char character : password.toCharArray()) {
            if (Character.isUpperCase(character)) {
                hasUppercase = true;
            } else if (Character.isLowerCase(character)) {
                hasLowercase = true;
            } else if (Character.isDigit(character)) {
                hasDigit = true;
            }
        }
        return hasUppercase && hasLowercase && hasDigit;
    }
}
