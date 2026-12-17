package com.epam.jmp.task11.booking.service;

import com.epam.jmp.task11.booking.dao.EventDao;
import com.epam.jmp.task11.booking.dao.TicketDao;
import com.epam.jmp.task11.booking.dao.UserDao;
import com.epam.jmp.task11.booking.domain.Event;
import com.epam.jmp.task11.booking.domain.InsufficientFundsException;
import com.epam.jmp.task11.booking.domain.Ticket;
import com.epam.jmp.task11.booking.domain.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class TicketServiceTest {
    private User user;
    private Event event;
    private UserDao userDao;
    private EventDao eventDao;
    private TicketDao ticketDao;
    private UserAccountService accountService;
    private TicketService ticketService;

    @BeforeEach
    void setUp() {
        user = new User(1, "Ada", "ada@example.com");
        event = new Event(10, "Conference", LocalDateTime.parse("2027-06-15T09:00:00"),
                new BigDecimal("49.00"));
        userDao = mock(UserDao.class);
        eventDao = mock(EventDao.class);
        ticketDao = mock(TicketDao.class);
        accountService = mock(UserAccountService.class);

        when(userDao.findById(1L)).thenReturn(Optional.of(user));
        when(eventDao.findByIdForUpdate(10L)).thenReturn(Optional.of(event));
        when(ticketDao.isPlaceBooked(10L, 23)).thenReturn(false);
        when(ticketDao.save(any(Ticket.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ticketService = new TicketService();
        ticketService.setUserDao(userDao);
        ticketService.setEventDao(eventDao);
        ticketService.setTicketDao(ticketDao);
        ticketService.setUserAccountService(accountService);
    }

    @Test
    void booksAtEventPriceAndWithdrawsFromAccount() {
        Ticket ticket = ticketService.bookTicket(1, 10, Ticket.Category.STANDARD, 23);

        assertEquals(new BigDecimal("49.00"), ticket.getPrice());
        assertEquals(Ticket.Status.BOOKED, ticket.getStatus());
        verify(accountService).withdraw(1, new BigDecimal("49.00"));
        verify(ticketDao).save(ticket);
    }

    @Test
    void insufficientFundsDoNotCreateTicket() {
        when(accountService.withdraw(1, new BigDecimal("49.00")))
                .thenThrow(new InsufficientFundsException(1, BigDecimal.TEN, new BigDecimal("49.00")));

        assertThrows(InsufficientFundsException.class,
                () -> ticketService.bookTicket(1, 10, Ticket.Category.STANDARD, 23));
        verify(ticketDao, never()).save(any(Ticket.class));
    }

    @Test
    void cancellationRefundsTheOriginalTicketPrice() {
        Ticket ticket = new Ticket(100L, user, event, Ticket.Category.VIP, 23,
                new BigDecimal("49.00"), Ticket.Status.BOOKED);
        when(ticketDao.findByIdForUpdate(100L)).thenReturn(Optional.of(ticket));

        Ticket cancelled = ticketService.cancelTicket(100L);

        assertEquals(Ticket.Status.CANCELLED, cancelled.getStatus());
        verify(accountService).refillAccount(1, new BigDecimal("49.00"));
    }

    @Test
    void rejectsUnknownEntitiesInvalidPlacesAndAlreadyBookedSeats() {
        when(userDao.findById(99L)).thenReturn(Optional.empty());
        when(eventDao.findByIdForUpdate(99L)).thenReturn(Optional.empty());
        when(ticketDao.isPlaceBooked(10L, 24)).thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> ticketService.bookTicket(99, 10, Ticket.Category.STANDARD, 24));
        assertThrows(IllegalArgumentException.class,
                () -> ticketService.bookTicket(1, 99, Ticket.Category.STANDARD, 24));
        assertThrows(IllegalArgumentException.class,
                () -> ticketService.bookTicket(1, 10, Ticket.Category.STANDARD, 0));
        assertThrows(IllegalStateException.class,
                () -> ticketService.bookTicket(1, 10, Ticket.Category.STANDARD, 24));
    }

    @Test
    void rejectsCancellingTicketMoreThanOnce() {
        Ticket ticket = new Ticket(100L, user, event, Ticket.Category.STANDARD, 23,
                new BigDecimal("49.00"), Ticket.Status.BOOKED);
        when(ticketDao.findByIdForUpdate(100L)).thenReturn(Optional.of(ticket));
        ticketService.cancelTicket(100L);

        assertThrows(IllegalStateException.class, () -> ticketService.cancelTicket(100L));
        verify(accountService, times(1)).refillAccount(1, new BigDecimal("49.00"));
    }
}
