package com.epam.jmp.task11.booking.service;

import com.epam.jmp.task11.booking.dao.EventDao;
import com.epam.jmp.task11.booking.dao.TicketDao;
import com.epam.jmp.task11.booking.dao.UserDao;
import com.epam.jmp.task11.booking.domain.Event;
import com.epam.jmp.task11.booking.domain.Ticket;
import com.epam.jmp.task11.booking.domain.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public final class TicketService {
    private static final Logger LOGGER = LoggerFactory.getLogger(TicketService.class);
    private TicketDao ticketDao;
    private UserDao userDao;
    private EventDao eventDao;

    public void setTicketDao(TicketDao ticketDao) {
        this.ticketDao = ticketDao;
    }

    public void setUserDao(UserDao userDao) {
        this.userDao = userDao;
    }

    public void setEventDao(EventDao eventDao) {
        this.eventDao = eventDao;
    }

    public synchronized Ticket bookTicket(
            long userId, long eventId, Ticket.Category category, int place, BigDecimal price) {
        User user = userDao.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User " + userId + " does not exist"));
        Event event = eventDao.findById(eventId)
                .orElseThrow(() -> new IllegalArgumentException("Event " + eventId + " does not exist"));
        if (place <= 0) {
            throw new IllegalArgumentException("Place must be positive");
        }
        if (ticketDao.isPlaceBooked(eventId, place)) {
            throw new IllegalStateException("Place " + place + " is already booked for event " + eventId);
        }

        Ticket ticket = new Ticket(
                ticketDao.nextId(), user.getId(), event.getId(), category, place, price, Ticket.Status.BOOKED);
        ticketDao.save(ticket);
        LOGGER.info("Booked ticket id={} userId={} eventId={} place={}",
                ticket.getId(), userId, eventId, place);
        return ticket;
    }

    public synchronized Ticket cancelTicket(long ticketId) {
        Ticket ticket = ticketDao.findById(ticketId)
                .orElseThrow(() -> new IllegalArgumentException("Ticket " + ticketId + " does not exist"));
        Ticket cancelled = ticket.cancel();
        ticketDao.save(cancelled);
        LOGGER.info("Cancelled ticket id={}", ticketId);
        return cancelled;
    }

    public Optional<Ticket> getTicketById(long id) {
        return ticketDao.findById(id);
    }

    public List<Ticket> getTicketsForUser(long userId) {
        return ticketDao.findByUserId(userId);
    }

    public List<Ticket> getTicketsForEvent(long eventId) {
        return ticketDao.findByEventId(eventId);
    }
}
