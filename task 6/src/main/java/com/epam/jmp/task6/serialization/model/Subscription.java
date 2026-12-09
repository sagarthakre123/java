package com.epam.jmp.task6.serialization.model;

import java.io.Serializable;
import java.time.LocalDate;

public class Subscription implements Serializable {
    private static final long serialVersionUID = 1L;

    private String bankcardNumber;
    private LocalDate startDate;

    public Subscription() {
    }

    public Subscription(String bankcardNumber, LocalDate startDate) {
        this.bankcardNumber = bankcardNumber;
        this.startDate = startDate;
    }

    public String getBankcardNumber() {
        return bankcardNumber;
    }

    public LocalDate getStartDate() {
        return startDate;
    }
}
