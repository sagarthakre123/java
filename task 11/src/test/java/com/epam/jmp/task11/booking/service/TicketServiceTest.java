package com.epam.jmp.task11.booking.service;

import com.epam.jmp.task11.booking.dao.EventDao;
import com.epam.jmp.task11.booking.dao.TicketDao;
import com.epam.jmp.task11.booking.dao.UserDao;
import com.epam.jmp.task11.booking.domain.Event;
import com.epam.jmp.task11.booking.domain.Ticket;
import com.epam.jmp.task11.booking.domain.User;
import com.epam.jmp.task11.booking.storage.InMemoryStorage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TicketServiceTest {
    private TicketService ticketService;

    @BeforeEach
    void setUp() {
        InMemoryStorage storage = new InMemoryStorage();
        UserDao userDao = new UserDao();
        userDao.setStorage(storage);
        userDao.save(new User(1, "Ada", "ada@example.com"));

        EventDao eventDao = new EventDao();
        eventDao.setStorage(storage);
        eventDao.save(new Event(10, "Conference", LocalDateTime.parse("2027-06-15T09:00:00")));

        TicketDao ticketDao = new TicketDao();
        ticketDao.setStorage(storage);

        ticketService = new TicketService();
        ticketService.setUserDao(userDao);
        ticketService.setEventDao(eventDao);
        ticketService.setTicketDao(ticketDao);
    }

    @Test
    void booksAndCancelsTicketAndAllowsPlaceToBeBookedAgain() {
        Ticket ticket = ticketService.bookTicket(
                1, 10, Ticket.Category.STANDARD, 23, new BigDecimal("49.00"));
        assertEquals(1, ticket.getId());
        assertEquals(Ticket.Status.BOOKED, ticket.getStatus());

        Ticket cancelled = ticketService.cancelTicket(ticket.getId());
        assertEquals(Ticket.Status.CANCELLED, cancelled.getStatus());

        Ticket replacement = ticketService.bookTicket(
                1, 10, Ticket.Category.VIP, 23, new BigDecimal("89.00"));
        assertEquals(2, replacement.getId());
    }

    @Test
    void rejectsUnknownEntitiesInvalidPlacesAndAlreadyBookedSeats() {
        ticketService.bookTicket(1, 10, Ticket.Category.STANDARD, 23, BigDecimal.TEN);

        assertThrows(IllegalArgumentException.class,
                () -> ticketService.bookTicket(99, 10, Ticket.Category.STANDARD, 24, BigDecimal.TEN));
        assertThrows(IllegalArgumentException.class,
                () -> ticketService.bookTicket(1, 99, Ticket.Category.STANDARD, 24, BigDecimal.TEN));
        assertThrows(IllegalArgumentException.class,
                () -> ticketService.bookTicket(1, 10, Ticket.Category.STANDARD, 0, BigDecimal.TEN));
        assertThrows(IllegalStateException.class,
                () -> ticketService.bookTicket(1, 10, Ticket.Category.STANDARD, 23, BigDecimal.TEN));
    }

    @Test
    void rejectsCancellingTicketMoreThanOnce() {
        Ticket ticket = ticketService.bookTicket(
                1, 10, Ticket.Category.STANDARD, 23, BigDecimal.TEN);
        ticketService.cancelTicket(ticket.getId());

        assertThrows(IllegalStateException.class, () -> ticketService.cancelTicket(ticket.getId()));
    }
}
