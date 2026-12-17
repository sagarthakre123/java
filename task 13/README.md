# Task 13: Hibernate event booking

This Java 17 module builds on the Spring event-booking facade and persists
users, prepaid accounts, events, and tickets with Hibernate ORM and Spring Data
JPA. The XML application context configures H2, repository scanning, Hibernate
caching, and transaction management.

## Booking and account rules

- Creating a user also creates a zero-balance `UserAccount`.
- Refill amounts must be positive. Booking charges the event's `ticketPrice`;
  a booking is rejected if the account balance is insufficient.
- Booking and charging execute in one service-layer transaction. The event row
  and account row are locked while checking the seat and balance.
- Cancelling a booked ticket refunds the original amount recorded on that
  ticket. The cancellation and refund execute in one transaction.
- Refilling, booking, and cancellation are exposed through `BookingFacade`.

## Database and schema

H2 is used for this standalone module. The context executes
`src/main/resources/schema-h2.sql` and `data-h2.sql`, then Hibernate validates
the mappings against that schema. The seed data uses idempotent
`INSERT ... WHERE NOT EXISTS` statements.

## Transactions and cache

Service methods define transaction boundaries with Spring
`@Transactional`; read operations are marked read-only. This keeps multi-DAO
booking and cancellation operations atomic.

Hibernate second-level caching is enabled for all entities using Caffeine's
JCache provider.
Ticket lookup queries also opt into Hibernate's query cache. The integration
suite checks Hibernate statistics for second-level cache hits and query-cache
hits/misses.

## Build, test, and run

From this directory:

```powershell
mvn verify
mvn exec:java -Dexec.mainClass=com.epam.jmp.task11.booking.BookingApplication
```

Integration tests load `application-context.xml` directly and exercise account
creation, insufficient-funds rejection, booking, charging, cancellation, and
refund through `BookingFacade`.
