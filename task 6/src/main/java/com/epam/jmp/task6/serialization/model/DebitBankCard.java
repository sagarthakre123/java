package com.epam.jmp.task6.serialization.model;

public class DebitBankCard extends BankCard {
    private static final long serialVersionUID = 1L;
    private static long counter = 1;

    public DebitBankCard() {
        super();
    }

    public DebitBankCard(User user) {
        super("DEBIT-" + counter++, user);
    }
}
