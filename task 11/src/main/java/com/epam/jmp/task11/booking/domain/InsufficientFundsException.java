package com.epam.jmp.task11.booking.domain;

import java.math.BigDecimal;

public class InsufficientFundsException extends IllegalStateException {
    public InsufficientFundsException(long userId, BigDecimal balance, BigDecimal amount) {
        super("Account for user " + userId + " has " + balance + " but needs " + amount);
    }
}
