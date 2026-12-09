package com.epam.jmp.task6.serialization.model;

public class CreditBankCard extends BankCard {
    private static final long serialVersionUID = 1L;
    private static long counter = 1;

    public CreditBankCard() {
        super();
    }

    public CreditBankCard(User user) {
        super("CREDIT-" + counter++, user);
    }
}
