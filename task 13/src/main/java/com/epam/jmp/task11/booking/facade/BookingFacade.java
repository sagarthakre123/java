package com.epam.jmp.task11.booking.facade;

import com.epam.jmp.task11.booking.domain.Event;
import com.epam.jmp.task11.booking.domain.Ticket;
import com.epam.jmp.task11.booking.domain.User;
import com.epam.jmp.task11.booking.domain.UserAccount;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface BookingFacade {
    User createUser(User user);

    Optional<User> getUserById(long userId);

    List<User> getAllUsers();

    Optional<UserAccount> getUserAccount(long userId);

    UserAccount refillAccount(long userId, BigDecimal amount);

    Event createEvent(Event event);

    Optional<Event> getEventById(long eventId);

    List<Event> getAllEvents();

    Ticket bookTicket(long userId, long eventId, Ticket.Category category, int place);

    Ticket cancelTicket(long ticketId);

    Optional<Ticket> getTicketById(long ticketId);

    List<Ticket> getTicketsForUser(long userId);

    List<Ticket> getTicketsForEvent(long eventId);
}
