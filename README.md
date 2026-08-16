# HelpDesk Backend API

## Problem & Solution

IT and support teams need a reliable way to track, assign, and resolve tickets — but many lightweight solutions either lack authentication, proper role separation, or any real data validation. This project is a RESTful backend that solves that: secure ticket creation and tracking, role-based access, threaded comments for context, and clean error handling — the kind of foundation a real support tool would be built on.

Built as a portfolio project to demonstrate backend fundamentals done properly: authentication, layered architecture, validation, and testing — not a tutorial clone.

## Architecture Overview

The API follows a standard layered Spring Boot architecture:

```
Client (Postman / frontend)
        │
        ▼
   Controller layer   →  handles HTTP requests, request/response mapping
        │
        ▼
    Service layer      →  business logic (ticket status rules, comment filtering, etc.)
        │
        ▼
  Repository layer      →  Spring Data JPA, talks to the database
        │
        ▼
     PostgreSQL
```

Authentication is handled by a JWT filter (`JwtAuthFilter`) sitting in front of the controller layer — every request (except `/api/auth/**`) is intercepted, the token validated, and the authenticated user attached to the request context before it reaches a controller.

## Tech Stack

- Java 17
- Spring Boot 3.x (Web, Data JPA, Security, Validation)
- PostgreSQL
- JWT (jjwt 0.11.5)
- Maven
- Lombok
- JUnit 5 / Mockito / AssertJ

## Entity Relationship Diagram

```mermaid
erDiagram
    USER ||--o{ TICKET : creates
    USER ||--o{ COMMENT : writes
    TICKET ||--o{ COMMENT : has

    USER {
        Long id
        String name
        String email
        String password
        Role role
    }
    TICKET {
        Long id
        String title
        String description
        Category category
        Priority priority
        Status status
        Date createdDate
    }
    COMMENT {
        Long id
        String message
        Date createdDate
    }
```

## Authentication & Roles

Authentication is JWT-based. On register or login, the API returns a signed token (HS256, 10-hour expiry) that must be included on every subsequent request:

Three user roles exist: `CUSTOMER`, `SUPPORT_AGENT`, and `ADMIN`. All endpoints except `/api/auth/**` require a valid token. (Role-based endpoint restrictions — e.g. only agents can update ticket status — are noted below as a planned improvement; currently any authenticated user can access any endpoint.)

## Project Structure

```
src/main/java/com/helpdesk/helpdesk_backend/
├── entity/        # JPA entities: User, Ticket, Comment
├── repository/    # Spring Data JPA repositories
├── service/       # Business logic
├── controller/     # REST endpoints
├── security/      # JWT auth (filter, util, config)
└── exception/     # Global exception handling
```
## API Endpoints

| Method | Endpoint                        | Description                  |
|--------|----------------------------------|-------------------------------|
| POST   | `/api/auth/register`            | Register a new user           |
| POST   | `/api/auth/login`                | Authenticate and receive JWT  |
| GET    | `/api/users`                     | List all users                |
| GET    | `/api/users/{id}`                | Get a user by ID              |
| POST   | `/api/tickets`                   | Create a ticket               |
| GET    | `/api/tickets`                   | List all tickets              |
| GET    | `/api/tickets/{id}`              | Get a ticket by ID            |
| PUT    | `/api/tickets/{id}/status`       | Update ticket status          |
| DELETE | `/api/tickets/{id}`              | Delete a ticket                |
| POST   | `/api/tickets/{ticketId}/comments` | Add a comment to a ticket    |
| GET    | `/api/tickets/{ticketId}/comments` | List comments on a ticket    |

All endpoints except `/api/auth/**` require a valid JWT in the `Authorization: Bearer <token>` header.

## Setup & Running Locally

### Prerequisites
- Java 17
- Maven (or use the included `mvnw`/`mvnw.cmd` wrapper)
- PostgreSQL 17

### 1. Create the database
```sql
CREATE DATABASE helpdesk_db;
```

### 2. Configure `application.properties`
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/helpdesk_db
spring.datasource.username=postgres
spring.datasource.password=your_password
spring.jpa.hibernate.ddl-auto=update
```

### 3. Run the application
```bash
./mvnw spring-boot:run
```
The API will be available at `http://localhost:8080`.

### 4. Run tests
```bash
./mvnw test
```

## Example Request (Postman / curl)

**Register a user:**
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"name":"Alice","email":"alice@example.com","password":"secret123"}'
```

**Create a ticket (with JWT):**
```bash
curl -X POST http://localhost:8080/api/tickets \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <your-token-here>" \
  -d '{"title":"Printer not working","description":"Office printer on 3rd floor won'"'"'t turn on"}'
```

*(Screenshots of these requests in Postman can be added here.)*

## Testing

The service layer has unit test coverage using JUnit 5 and Mockito, with repositories mocked to isolate business logic from the database. Controller-level integration tests are planned as a future addition.

## What I'd Improve With More Time

- Controller/integration tests with MockMvc
- Replace `CommentService`'s in-memory filtering with a proper `findByTicketId` repository query
- Pagination on list endpoints
- Role-based endpoint authorization (currently any authenticated user can access any endpoint)
- API documentation via Swagger/OpenAPI
