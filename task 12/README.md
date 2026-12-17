# Task 12 - Spring Boot Homework

A Java 17 / Spring Boot 3.4 application that combines a Book CRUD REST API with
Spring Data JPA, OAuth2/JWT security, Flyway migrations, environment profiles,
Actuator health checks, and Prometheus metrics.

## Run locally

From this directory, run:

```powershell
mvn spring-boot:run
```

The default `local` profile uses an in-memory H2 database. On startup, the
CommandLineRunner prints `hello world`; Flyway creates the `books` table.

The OAuth2 authorization server exposes the standard client-credentials token
endpoint at `/oauth2/token`. Local demonstration clients are:

| Client ID | Demo secret | Scopes |
| --- | --- | --- |
| `books-write-client` | `local-write-secret` | `books.read books.write` |
| `books-read-client` | `local-read-secret` | `books.read` |

Request a token:

```powershell
curl.exe -u books-write-client:local-write-secret -d "grant_type=client_credentials&scope=books.read%20books.write" http://localhost:8080/oauth2/token
```

Use the returned access token as a Bearer token for the API:

```powershell
curl.exe -H "Authorization: Bearer <access_token>" http://localhost:8080/api/books
```

Replace the demo secrets using `BOOKS_WRITE_CLIENT_SECRET` and
`BOOKS_READ_CLIENT_SECRET` outside local development. The RSA signing key is
generated at process startup and is not persisted.

## REST endpoints

| Method | Path | Scope | Behavior |
| --- | --- | --- | --- |
| GET | `/api/books` | `books.read` | List books |
| GET | `/api/books/{id}` | `books.read` | Read a book |
| POST | `/api/books` | `books.write` | Create a book |
| PUT | `/api/books/{id}` | `books.write` | Update a book |
| DELETE | `/api/books/{id}` | `books.write` | Delete a book |

`GET /actuator/health` and `/actuator/prometheus` are available for runtime
health and metrics monitoring.

## Profiles and database configuration

`local` (default) and `test` use H2. `dev`, `stg`, and `prod` use PostgreSQL;
configure each environment with its corresponding `*_DB_URL`,
`*_DB_USERNAME`, and `*_DB_PASSWORD` environment variables. Flyway applies
versioned scripts from `src/main/resources/db/migration`.

## Tests

Run the full verification suite with:

```powershell
mvn verify
```

The suite includes repository tests, service unit tests, MockMvc controller
tests, and live HTTP integration tests for OAuth2 token issuance and protected
Book API operations.
