# Task 11: Spring event booking

This Java 17 module implements an XML-configured Spring event-booking
application with user, event, and ticket services; a `BookingFacade`; and DAO
objects backed by one shared in-memory map.

## Features

- Storage keys use entity namespaces such as `user:1`, `event:101`, and
  `ticket:1001`.
- The `StorageDataLoader` bean post-processor initializes the storage from the
  seed file configured by `booking.seed.file` in `application.properties`.
- Spring XML uses setter-based autowiring for DAO/service dependencies and
  constructor injection for the facade. The `p` namespace configures the seed
  file property.
- Tickets check that users and events exist, reject duplicate booked seats,
  and can be cancelled. A cancelled seat may be booked again.
- Application and Spring context logs are written to the console and
  `logs/application.log` through SLF4J/Logback.

## Build, test, and run

From this directory:

```powershell
mvn verify
mvn exec:java -Dexec.mainClass=com.epam.jmp.task11.booking.BookingApplication
```

Integration tests load `application-context.xml` directly, retrieve
`BookingFacade`, and exercise the real in-memory booking flow.

## Seed data

Edit `src/main/resources/application.properties` to choose another classpath or
filesystem seed file. Records use pipe-separated values:

```text
user|id|name|email
event|id|title|yyyy-MM-ddTHH:mm:ss
ticket|id|userId|eventId|category|place|price|status
```
