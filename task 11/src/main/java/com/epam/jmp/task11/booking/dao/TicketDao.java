package com.epam.jmp.task11.booking.dao;

import com.epam.jmp.task11.booking.domain.Ticket;

import java.util.List;

public final class TicketDao extends AbstractMapDao<Ticket> {
    @Override
    protected String namespace() {
        return "ticket";
    }

    @Override
    protected Class<Ticket> entityType() {
        return Ticket.class;
    }

    @Override
    protected long idOf(Ticket ticket) {
        return ticket.getId();
    }

    public List<Ticket> findByUserId(long userId) {
        return findAll().stream()
                .filter(ticket -> ticket.getUserId() == userId)
                .toList();
    }

    public List<Ticket> findByEventId(long eventId) {
        return findAll().stream()
                .filter(ticket -> ticket.getEventId() == eventId)
                .toList();
    }

    public boolean isPlaceBooked(long eventId, int place) {
        return findAll().stream()
                .anyMatch(ticket -> ticket.getEventId() == eventId
                        && ticket.getPlace() == place
                        && ticket.getStatus() == Ticket.Status.BOOKED);
    }
}
