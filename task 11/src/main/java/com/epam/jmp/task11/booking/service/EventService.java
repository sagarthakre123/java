package com.epam.jmp.task11.booking.service;

import com.epam.jmp.task11.booking.dao.EventDao;
import com.epam.jmp.task11.booking.domain.Event;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Optional;

public final class EventService {
    private static final Logger LOGGER = LoggerFactory.getLogger(EventService.class);
    private EventDao eventDao;

    public void setEventDao(EventDao eventDao) {
        this.eventDao = eventDao;
    }

    public Event createEvent(Event event) {
        if (eventDao.findById(event.getId()).isPresent()) {
            throw new IllegalStateException("Event " + event.getId() + " already exists");
        }
        LOGGER.info("Creating event id={} title={}", event.getId(), event.getTitle());
        return eventDao.save(event);
    }

    public Optional<Event> getEventById(long id) {
        return eventDao.findById(id);
    }

    public List<Event> getAllEvents() {
        return eventDao.findAll();
    }

    public void deleteEvent(long id) {
        if (!eventDao.deleteById(id)) {
            throw new IllegalArgumentException("Event " + id + " does not exist");
        }
        LOGGER.info("Deleted event id={}", id);
    }
}
