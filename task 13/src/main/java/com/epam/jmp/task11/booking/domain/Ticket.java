package com.epam.jmp.task11.booking.domain;

import jakarta.persistence.Cacheable;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

import java.math.BigDecimal;

@Entity
@Table(name = "tickets")
@Cacheable
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
public class Ticket {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "event_id", nullable = false)
    private Event event;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private Category category;

    @Positive
    @Column(nullable = false)
    private int place;

    @NotNull
    @DecimalMin("0.00")
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private Status status;

    protected Ticket() {
    }

    public Ticket(User user, Event event, Category category, int place, BigDecimal price, Status status) {
        this(null, user, event, category, place, price, status);
    }

    public Ticket(
            Long id,
            User user,
            Event event,
            Category category,
            int place,
            BigDecimal price,
            Status status) {
        if (id != null && id <= 0 || user == null || event == null || place <= 0) {
            throw new IllegalArgumentException("Ticket, user, event, and place values must be valid");
        }
        if (category == null || status == null) {
            throw new IllegalArgumentException("Ticket category and status must not be null");
        }
        if (price == null || price.signum() < 0) {
            throw new IllegalArgumentException("Ticket price must not be negative or null");
        }
        this.id = id;
        this.user = user;
        this.event = event;
        this.category = category;
        this.place = place;
        this.price = price;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public long getUserId() {
        return user.getId();
    }

    public long getEventId() {
        return event.getId();
    }

    public User getUser() {
        return user;
    }

    public Event getEvent() {
        return event;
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
        status = Status.CANCELLED;
        return this;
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
