package com.epam.jmp.task11.booking.facade;

import com.epam.jmp.task11.booking.domain.Event;
import com.epam.jmp.task11.booking.domain.Ticket;
import com.epam.jmp.task11.booking.domain.User;
import com.epam.jmp.task11.booking.domain.UserAccount;
import com.epam.jmp.task11.booking.service.EventService;
import com.epam.jmp.task11.booking.service.TicketService;
import com.epam.jmp.task11.booking.service.UserAccountService;
import com.epam.jmp.task11.booking.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public final class BookingFacadeImpl implements BookingFacade {
    private static final Logger LOGGER = LoggerFactory.getLogger(BookingFacadeImpl.class);
    private final UserService userService;
    private final UserAccountService userAccountService;
    private final EventService eventService;
    private final TicketService ticketService;

    public BookingFacadeImpl(
            UserService userService,
            UserAccountService userAccountService,
            EventService eventService,
            TicketService ticketService) {
        this.userService = userService;
        this.userAccountService = userAccountService;
        this.eventService = eventService;
        this.ticketService = ticketService;
    }

    @Override
    public User createUser(User user) {
        LOGGER.debug("Delegating user creation");
        return userService.createUser(user);
    }

    @Override
    public Optional<User> getUserById(long userId) {
        return userService.getUserById(userId);
    }

    @Override
    public List<User> getAllUsers() {
        return userService.getAllUsers();
    }

    @Override
    public Optional<UserAccount> getUserAccount(long userId) {
        return userAccountService.getAccountByUserId(userId);
    }

    @Override
    public UserAccount refillAccount(long userId, BigDecimal amount) {
        return userAccountService.refillAccount(userId, amount);
    }

    @Override
    public Event createEvent(Event event) {
        LOGGER.debug("Delegating event creation");
        return eventService.createEvent(event);
    }

    @Override
    public Optional<Event> getEventById(long eventId) {
        return eventService.getEventById(eventId);
    }

    @Override
    public List<Event> getAllEvents() {
        return eventService.getAllEvents();
    }

    @Override
    public Ticket bookTicket(long userId, long eventId, Ticket.Category category, int place) {
        return ticketService.bookTicket(userId, eventId, category, place);
    }

    @Override
    public Ticket cancelTicket(long ticketId) {
        return ticketService.cancelTicket(ticketId);
    }

    @Override
    public Optional<Ticket> getTicketById(long ticketId) {
        return ticketService.getTicketById(ticketId);
    }

    @Override
    public List<Ticket> getTicketsForUser(long userId) {
        return ticketService.getTicketsForUser(userId);
    }

    @Override
    public List<Ticket> getTicketsForEvent(long eventId) {
        return ticketService.getTicketsForEvent(eventId);
    }
}
