package com.epam.jmp.task11.booking.service;

import com.epam.jmp.task11.booking.dao.EventDao;
import com.epam.jmp.task11.booking.dao.TicketDao;
import com.epam.jmp.task11.booking.dao.UserDao;
import com.epam.jmp.task11.booking.domain.Event;
import com.epam.jmp.task11.booking.domain.Ticket;
import com.epam.jmp.task11.booking.domain.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public class TicketService {
    private static final Logger LOGGER = LoggerFactory.getLogger(TicketService.class);
    private TicketDao ticketDao;
    private UserDao userDao;
    private EventDao eventDao;
    private UserAccountService userAccountService;

    public void setTicketDao(TicketDao ticketDao) {
        this.ticketDao = ticketDao;
    }

    public void setUserDao(UserDao userDao) {
        this.userDao = userDao;
    }

    public void setEventDao(EventDao eventDao) {
        this.eventDao = eventDao;
    }

    public void setUserAccountService(UserAccountService userAccountService) {
        this.userAccountService = userAccountService;
    }

    @Transactional
    public Ticket bookTicket(long userId, long eventId, Ticket.Category category, int place) {
        User user = userDao.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User " + userId + " does not exist"));
        Event event = eventDao.findByIdForUpdate(eventId)
                .orElseThrow(() -> new IllegalArgumentException("Event " + eventId + " does not exist"));
        if (place <= 0) {
            throw new IllegalArgumentException("Place must be positive");
        }
        if (ticketDao.isPlaceBooked(eventId, place)) {
            throw new IllegalStateException("Place " + place + " is already booked for event " + eventId);
        }

        BigDecimal price = event.getTicketPrice();
        userAccountService.withdraw(userId, price);
        Ticket ticket = new Ticket(user, event, category, place, price, Ticket.Status.BOOKED);
        Ticket saved = ticketDao.save(ticket);
        LOGGER.info("Booked ticket id={} userId={} eventId={} place={}",
                saved.getId(), userId, eventId, place);
        return saved;
    }

    @Transactional
    public Ticket cancelTicket(long ticketId) {
        Ticket ticket = ticketDao.findByIdForUpdate(ticketId)
                .orElseThrow(() -> new IllegalArgumentException("Ticket " + ticketId + " does not exist"));
        Ticket cancelled = ticket.cancel();
        ticketDao.save(cancelled);
        if (cancelled.getPrice().signum() > 0) {
            userAccountService.refillAccount(cancelled.getUserId(), cancelled.getPrice());
        }
        LOGGER.info("Cancelled ticket id={}", ticketId);
        return cancelled;
    }

    @Transactional(readOnly = true)
    public Optional<Ticket> getTicketById(long id) {
        return ticketDao.findById(id);
    }

    @Transactional(readOnly = true)
    public List<Ticket> getTicketsForUser(long userId) {
        return ticketDao.findByUserId(userId);
    }

    @Transactional(readOnly = true)
    public List<Ticket> getTicketsForEvent(long eventId) {
        return ticketDao.findByEventId(eventId);
    }
}
