package com.epam.jmp.task11.booking.storage;

import com.epam.jmp.task11.booking.domain.Event;
import com.epam.jmp.task11.booking.domain.Ticket;
import com.epam.jmp.task11.booking.domain.User;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InMemoryStorageTest {
    @Test
    void storesEntityTypesInSeparateNamespacesAndListsThemIndependently() {
        InMemoryStorage storage = new InMemoryStorage();
        User user = new User(1, "Ada", "ada@example.com");
        Event event = new Event(1, "Conference", LocalDateTime.parse("2027-06-15T09:00:00"));

        storage.put("user", user.getId(), user);
        storage.put("event", event.getId(), event);

        assertEquals(user, storage.get("user", 1, User.class).orElseThrow());
        assertEquals(event, storage.get("event", 1, Event.class).orElseThrow());
        assertEquals(1, storage.list("user", User.class).size());
        assertEquals(1, storage.list("event", Event.class).size());
        assertTrue(storage.snapshot().containsKey("user:1"));
        assertTrue(storage.snapshot().containsKey("event:1"));
    }

    @Test
    void allocatesIdsAfterSeededRecordsAndDeletesByNamespace() {
        InMemoryStorage storage = new InMemoryStorage();
        Ticket ticket = new Ticket(1001, 1, 101, Ticket.Category.STANDARD, 23,
                BigDecimal.TEN, Ticket.Status.BOOKED);
        storage.put("ticket", ticket.getId(), ticket);

        assertEquals(1002, storage.nextId("ticket"));
        assertTrue(storage.delete("ticket", 1001));
        assertFalse(storage.delete("ticket", 1001));
    }
}
