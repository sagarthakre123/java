package com.epam.jmp.task7;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PasswordValidatorTest {
    @ParameterizedTest
    @ValueSource(strings = {"Password1", "Abcdefg1", "Z9zzzzzz"})
    void acceptsPasswordsMeetingEveryRule(String password) {
        assertTrue(PasswordValidator.isValid(password));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "short", "password1", "PASSWORD1", "Password", "12345678"})
    void rejectsPasswordsMissingAnyRule(String password) {
        assertFalse(PasswordValidator.isValid(password));
    }

    @Test
    void rejectsNullPassword() {
        assertFalse(PasswordValidator.isValid(null));
    }
}
