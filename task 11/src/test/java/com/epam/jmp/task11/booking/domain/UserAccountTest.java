package com.epam.jmp.task11.booking.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class UserAccountTest {
    @Test
    void refillsAndWithdrawsUsingExactDecimalAmounts() {
        UserAccount account = new UserAccount(
                new User(1, "Ada", "ada@example.com"), new BigDecimal("20.00"));

        account.refill(new BigDecimal("15.25"));
        account.withdraw(new BigDecimal("10.10"));

        assertEquals(new BigDecimal("25.15"), account.getBalance());
    }

    @Test
    void rejectsNonPositiveRefillsAndWithdrawalsThatExceedBalance() {
        UserAccount account = new UserAccount(
                new User(1, "Ada", "ada@example.com"), new BigDecimal("20.00"));

        assertThrows(IllegalArgumentException.class, () -> account.refill(BigDecimal.ZERO));
        assertThrows(InsufficientFundsException.class,
                () -> account.withdraw(new BigDecimal("20.01")));
        assertEquals(new BigDecimal("20.00"), account.getBalance());
    }
}
