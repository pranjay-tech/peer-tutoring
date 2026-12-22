# Peer Tutoring Exchange

Spring Boot REST API for **Peer Tutoring Exchange**, built on top of the **Lab 02** architecture (`edu.sst.peertutoringexchange`) and extended with JWT authentication, time-slot publishing, transactional session booking, conflict protection, in-app notifications, file uploads, Docker packaging, and CI.

## Tech Stack
- **Java 17**, **Spring Boot 3.4.1**
- **Spring Data JPA** + **H2** (local file-based persistence) / **PostgreSQL** (Docker profile)
- **Spring Security** + **JWT (`jjwt`)**
- **Springdoc OpenAPI / Swagger UI** (`/swagger-ui.html`)

## Running Locally
```bash
mvn spring-boot:run
```
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- H2 Console: `http://localhost:8080/h2-console`

## Running with Docker (PostgreSQL)
```bash
docker compose up --build
```

## Running Tests
```bash
mvn test
```
Integration tests in `PeerTutoringExchangeIntegrationTest` verify:
1. End-to-end flow: tutor registration, profile & listing creation, slot publishing, learner discovery, session request, tutor confirmation, notification delivery, completion, and session history.
2. Concurrency conflict: two simultaneous `accept` calls on pending requests for the same slot -> **exactly one succeeds (`200 OK`)** and the other fails (`409 Conflict`).
3. Authorization: a different tutor attempting to decide a request receives `403 Forbidden`.

## DTO & Update Decisions
- Separate `CreateRequest`, `ReplaceRequest`, `PatchRequest`, and `Response` DTOs for `TutorProfile` and `TutoringOffer`.
- **PUT** replaces all editable fields.
- **PATCH** updates only non-null fields; explicit `null` values are ignored so omitted/null fields preserve existing state.

## Postman Collection
Import `postman_collection.json` into Postman to test Auth, Profiles, Listings, Slots, Requests, and Notifications.
