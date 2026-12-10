# REST API Architecture Practical

Spring Boot 3.4.4 multi-module application for users and subscriptions. It uses
Java 17, Spring Data JPA, an embedded H2 database, Spring converters, OpenAPI,
and Spring HATEOAS.

## Modules

| Module | Responsibility |
|---|---|
| `jmp-domain` | JPA `User` and `Subscription` entities |
| `jmp-dto` | REST request and response DTOs |
| `jmp-service-api` | User and subscription service interfaces |
| `jmp-cloud-service-impl` | Spring Data repositories and service implementations |
| `jmp-service-rest` | Boot application, converters, REST controllers, OpenAPI and tests |

The domain, DTO, and service API modules have Java module descriptors.
Spring Boot/JPA components remain on the classpath to support framework
reflection and auto-configuration.

## Build and tests

From this directory:

```powershell
mvn clean verify
```

The REST integration tests use an isolated in-memory H2 database and cover
create/read/update/delete, DTO conversion, request-ID rules, errors, persistence,
hypermedia, and the OpenAPI document.

## Run and explore

```powershell
mvn -pl jmp-service-rest -am package
java -jar jmp-service-rest/target/jmp-service-rest-1.0.0.jar
```

The local H2 database persists under `data/`. The API listens at
`http://localhost:8080`. OpenAPI documentation and the interactive UI are at:

- `http://localhost:8080/v3/api-docs`
- `http://localhost:8080/swagger-ui/index.html`

## Sample API requests and responses

Create a user (the request `id` is ignored):

```powershell
curl.exe -i -X POST http://localhost:8080/api/users `
  -H "Content-Type: application/json" `
  -d '{"id":999,"name":"Ada","surname":"Lovelace","birthday":"1815-12-10"}'
```

Representative response (`201 Created`; the generated ID is illustrative):

```json
{
  "id": 1,
  "name": "Ada",
  "surname": "Lovelace",
  "birthday": "1815-12-10",
  "_links": {
    "self": {"href": "http://localhost:8080/api/users/1"},
    "update": {"href": "http://localhost:8080/api/users/1"},
    "delete": {"href": "http://localhost:8080/api/users/1"},
    "users": {"href": "http://localhost:8080/api/users"}
  }
}
```

Create a subscription for an existing user (its `startDate` is assigned by the
service):

```powershell
curl.exe -i -X POST http://localhost:8080/api/subscriptions `
  -H "Content-Type: application/json" `
  -d '{"userId":1}'
```

Then fetch collections and individual resources using `GET`, update with `PUT`
and the resource ID in both the URI and request DTO, or delete with `DELETE`.
Create and update return `201` and `200`; reads return `200`; deletes return
`204`. Unknown IDs return `404`, invalid requests return `400`, and database
uniqueness conflicts return `409`. The tests make executable sample requests
against both controllers.

Representative subscription response (`201 Created`):

```json
{
  "id": 7,
  "userId": 1,
  "startDate": "2026-12-10",
  "_links": {
    "self": {"href": "http://localhost:8080/api/subscriptions/7"},
    "update": {"href": "http://localhost:8080/api/subscriptions/7"},
    "delete": {"href": "http://localhost:8080/api/subscriptions/7"},
    "user": {"href": "http://localhost:8080/api/users/1"}
  }
}
```

## Richardson Maturity Model

- **Level 0:** RPC-style `POST /api/maturity/level0/createUser`,
  `/getUser`, `createSubscription`, and `getSubscription`.
- **Level 1:** resource-specific user/subscription URIs under
  `/api/maturity/level1`, with action-style `POST` operations.
- **Level 2:** `/api/users` and `/api/subscriptions` use resource URIs and
  HTTP `GET`, `POST`, `PUT`, and `DELETE`.
- **Level 3:** Level 2 responses include hypermedia `_links` for self, update,
  delete, user, and collection navigation.

The API is documented with OpenAPI annotations and can be exercised through the
Swagger UI while the application is running.
