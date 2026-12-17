package com.epam.jmp.task11.booking.domain;

import java.math.BigDecimal;

public final class Ticket {
    private final long id;
    private final long userId;
    private final long eventId;
    private final Category category;
    private final int place;
    private final BigDecimal price;
    private final Status status;

    public Ticket(
            long id,
            long userId,
            long eventId,
            Category category,
            int place,
            BigDecimal price,
            Status status) {
        if (id <= 0 || userId <= 0 || eventId <= 0 || place <= 0) {
            throw new IllegalArgumentException("Ticket, user, event, and place IDs must be positive");
        }
        if (category == null || status == null) {
            throw new IllegalArgumentException("Ticket category and status must not be null");
        }
        if (price == null || price.signum() < 0) {
            throw new IllegalArgumentException("Ticket price must not be negative or null");
        }
        this.id = id;
        this.userId = userId;
        this.eventId = eventId;
        this.category = category;
        this.place = place;
        this.price = price;
        this.status = status;
    }

    public long getId() {
        return id;
    }

    public long getUserId() {
        return userId;
    }

    public long getEventId() {
        return eventId;
    }

    public Category getCategory() {
        return category;
    }

    public int getPlace() {
        return place;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public Status getStatus() {
        return status;
    }

    public Ticket cancel() {
        if (status == Status.CANCELLED) {
            throw new IllegalStateException("Ticket " + id + " has already been cancelled");
        }
        return new Ticket(id, userId, eventId, category, place, price, Status.CANCELLED);
    }

    public enum Category {
        STANDARD,
        VIP
    }

    public enum Status {
        BOOKED,
        CANCELLED
    }
}
