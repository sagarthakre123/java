package com.epam.jmp.task11.booking.domain;

import jakarta.persistence.Cacheable;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "events")
@Cacheable
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
public class Event {
    @Id
    @Positive
    private long id;

    @NotBlank
    @Size(max = 200)
    @Column(nullable = false, length = 200)
    private String title;

    @NotNull
    @Column(name = "event_time", nullable = false)
    private LocalDateTime dateTime;

    @NotNull
    @DecimalMin("0.00")
    @Column(name = "ticket_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal ticketPrice;

    protected Event() {
    }

    public Event(long id, String title, LocalDateTime dateTime, BigDecimal ticketPrice) {
        if (id <= 0) {
            throw new IllegalArgumentException("Event ID must be positive");
        }
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Event title must not be blank");
        }
        if (dateTime == null) {
            throw new IllegalArgumentException("Event date and time must not be null");
        }
        if (ticketPrice == null || ticketPrice.signum() < 0) {
            throw new IllegalArgumentException("Event ticket price must not be negative or null");
        }
        this.id = id;
        this.title = title;
        this.dateTime = dateTime;
        this.ticketPrice = ticketPrice;
    }

    public Event(long id, String title, LocalDateTime dateTime) {
        this(id, title, dateTime, BigDecimal.ZERO);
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

    public BigDecimal getTicketPrice() {
        return ticketPrice;
    }
}
