package com.epam.jmp.task11.booking.dao;

import com.epam.jmp.task11.booking.domain.Event;

public final class EventDao extends AbstractMapDao<Event> {
    @Override
    protected String namespace() {
        return "event";
    }

    @Override
    protected Class<Event> entityType() {
        return Event.class;
    }

    @Override
    protected long idOf(Event event) {
        return event.getId();
    }
}
