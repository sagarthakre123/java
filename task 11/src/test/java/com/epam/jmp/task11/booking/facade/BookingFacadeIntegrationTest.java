package com.epam.jmp.task11.booking.facade;

import com.epam.jmp.task11.booking.domain.Event;
import com.epam.jmp.task11.booking.domain.Ticket;
import com.epam.jmp.task11.booking.domain.User;
import org.junit.jupiter.api.Test;
import org.springframework.context.support.ClassPathXmlApplicationContext;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BookingFacadeIntegrationTest {
    @Test
    void loadsSeedDataAndCompletesBookingAndCancellationScenarioThroughXmlContext() {
        try (ClassPathXmlApplicationContext context =
                     new ClassPathXmlApplicationContext("application-context.xml")) {
            BookingFacade facade = context.getBean("bookingFacade", BookingFacade.class);

            assertTrue(facade.getUserById(1).isPresent());
            assertTrue(facade.getEventById(101).isPresent());
            assertEquals(1, facade.getTicketsForEvent(101).size());

            User user = facade.createUser(new User(50, "Katherine Johnson", "katherine@example.com"));
            Event event = facade.createEvent(new Event(
                    150, "Testing Summit", LocalDateTime.parse("2027-08-12T10:00:00")));
            Ticket ticket = facade.bookTicket(
                    user.getId(), event.getId(), Ticket.Category.VIP, 7, new BigDecimal("125.00"));

            assertEquals(Ticket.Status.BOOKED,
                    facade.getTicketById(ticket.getId()).orElseThrow().getStatus());

            Ticket cancelled = facade.cancelTicket(ticket.getId());

            assertEquals(Ticket.Status.CANCELLED, cancelled.getStatus());
            assertEquals(Ticket.Status.CANCELLED,
                    facade.getTicketById(ticket.getId()).orElseThrow().getStatus());
        }
    }

    @Test
    void applicationContextInjectsServicesAndSeparatesStorageNamespaces() {
        try (ClassPathXmlApplicationContext context =
                     new ClassPathXmlApplicationContext("application-context.xml")) {
            BookingFacade facade = context.getBean("bookingFacade", BookingFacade.class);
            assertEquals(2, facade.getAllUsers().size());
            assertEquals(2, facade.getAllEvents().size());
            assertEquals(1, context.getBean("inMemoryStorage",
                    com.epam.jmp.task11.booking.storage.InMemoryStorage.class)
                    .list("ticket", Ticket.class).size());
        }
    }
}
