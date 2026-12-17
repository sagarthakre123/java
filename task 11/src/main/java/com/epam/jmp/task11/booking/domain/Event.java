package com.epam.jmp.task11.booking.domain;

import java.time.LocalDateTime;

public final class Event {
    private final long id;
    private final String title;
    private final LocalDateTime dateTime;

    public Event(long id, String title, LocalDateTime dateTime) {
        if (id <= 0) {
            throw new IllegalArgumentException("Event ID must be positive");
        }
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Event title must not be blank");
        }
        if (dateTime == null) {
            throw new IllegalArgumentException("Event date and time must not be null");
        }
        this.id = id;
        this.title = title;
        this.dateTime = dateTime;
    }

    public long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }
}
