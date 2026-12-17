package com.epam.jmp.task10.access;

public enum AccessLevel {
    GUEST(0),
    USER(1),
    ADMIN(2);

    private final int rank;

    AccessLevel(int rank) {
        this.rank = rank;
    }

    public boolean meets(AccessLevel requiredLevel) {
        return requiredLevel != null && rank >= requiredLevel.rank;
    }
}
