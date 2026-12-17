package com.epam.jmp.task11.booking.service;

import com.epam.jmp.task11.booking.dao.EventDao;
import com.epam.jmp.task11.booking.domain.Event;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

public class EventService {
    private static final Logger LOGGER = LoggerFactory.getLogger(EventService.class);
    private EventDao eventDao;

    public void setEventDao(EventDao eventDao) {
        this.eventDao = eventDao;
    }

    @Transactional
    public Event createEvent(Event event) {
        if (eventDao.existsById(event.getId())) {
            throw new IllegalStateException("Event " + event.getId() + " already exists");
        }
        LOGGER.info("Creating event id={} title={}", event.getId(), event.getTitle());
        return eventDao.save(event);
    }

    @Transactional(readOnly = true)
    public Optional<Event> getEventById(long id) {
        return eventDao.findById(id);
    }

    @Transactional(readOnly = true)
    public List<Event> getAllEvents() {
        return eventDao.findAll();
    }

    @Transactional
    public void deleteEvent(long id) {
        if (!eventDao.existsById(id)) {
            throw new IllegalArgumentException("Event " + id + " does not exist");
        }
        eventDao.deleteById(id);
        LOGGER.info("Deleted event id={}", id);
    }
}
