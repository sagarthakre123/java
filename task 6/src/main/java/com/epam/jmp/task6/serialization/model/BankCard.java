package com.epam.jmp.task6.serialization.model;

import java.io.Serializable;

public class BankCard implements Serializable {
    private static final long serialVersionUID = 1L;

    private String number;
    private User user;

    public BankCard() {
    }

    public BankCard(String number, User user) {
        this.number = number;
        this.user = user;
    }

    public String getNumber() {
        return number;
    }

    public User getUser() {
        return user;
    }
}
