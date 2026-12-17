package com.epam.jmp.task11.booking.facade;

import com.epam.jmp.task11.booking.domain.Event;
import com.epam.jmp.task11.booking.domain.InsufficientFundsException;
import com.epam.jmp.task11.booking.domain.Ticket;
import com.epam.jmp.task11.booking.domain.User;
import com.epam.jmp.task11.booking.domain.UserAccount;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.Test;
import org.springframework.context.support.ClassPathXmlApplicationContext;

import jakarta.persistence.EntityManagerFactory;
import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BookingFacadeIntegrationTest {
    @Test
    void bookingWithdrawsFundsAndCancellationRefundsThemThroughXmlContext() {
        try (ClassPathXmlApplicationContext context =
                     new ClassPathXmlApplicationContext("application-context.xml")) {
            BookingFacade facade = context.getBean("bookingFacade", BookingFacade.class);

            User user = facade.createUser(new User(9001, "Katherine Johnson", "katherine@example.com"));
            assertEquals(BigDecimal.ZERO, facade.getUserAccount(user.getId()).orElseThrow().getBalance());
            facade.refillAccount(user.getId(), new BigDecimal("20.00"));

            Event event = facade.createEvent(new Event(
                    9001,
                    "Testing Summit",
                    LocalDateTime.parse("2027-08-12T10:00:00"),
                    new BigDecimal("75.00")));

            assertThrows(InsufficientFundsException.class,
                    () -> facade.bookTicket(user.getId(), event.getId(), Ticket.Category.VIP, 7));
            assertEquals(new BigDecimal("20.00"),
                    facade.getUserAccount(user.getId()).orElseThrow().getBalance());
            assertTrue(facade.getTicketsForEvent(event.getId()).isEmpty());

            facade.refillAccount(user.getId(), new BigDecimal("100.00"));
            Ticket ticket = facade.bookTicket(user.getId(), event.getId(), Ticket.Category.VIP, 7);
            assertEquals(new BigDecimal("75.00"), ticket.getPrice());
            assertEquals(new BigDecimal("45.00"),
                    facade.getUserAccount(user.getId()).orElseThrow().getBalance());

            Ticket cancelled = facade.cancelTicket(ticket.getId());

            assertEquals(Ticket.Status.CANCELLED, cancelled.getStatus());
            assertEquals(new BigDecimal("120.00"),
                    facade.getUserAccount(user.getId()).orElseThrow().getBalance());
        }
    }

    @Test
    void loadsSeedDataAndHibernateSecondLevelAndQueryCachesWork() {
        try (ClassPathXmlApplicationContext context =
                     new ClassPathXmlApplicationContext("application-context.xml")) {
            BookingFacade facade = context.getBean("bookingFacade", BookingFacade.class);
            EntityManagerFactory entityManagerFactory = context.getBean(EntityManagerFactory.class);
            Statistics statistics = entityManagerFactory.unwrap(SessionFactory.class).getStatistics();

            assertTrue(facade.getUserById(1).isPresent());
            assertEquals(new BigDecimal("49.00"),
                    facade.getEventById(101).orElseThrow().getTicketPrice());

            statistics.clear();
            facade.getEventById(101).orElseThrow();
            facade.getEventById(101).orElseThrow();
            assertTrue(statistics.getSecondLevelCacheHitCount() > 0,
                    "Expected the event read to hit Hibernate's second-level cache");

            statistics.clear();
            assertEquals(1, facade.getTicketsForUser(1).size());
            assertEquals(1, facade.getTicketsForUser(1).size());
            assertTrue(statistics.getQueryCacheMissCount() > 0,
                    "Expected the first ticket query to miss the query cache");
            assertTrue(statistics.getQueryCacheHitCount() > 0,
                    "Expected the repeated ticket query to hit the query cache");
        }
    }
}
