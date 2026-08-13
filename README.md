# HelpDesk Backend API

A RESTful backend for managing IT support tickets, built as a portfolio project to demonstrate backend fundamentals: authentication, layered architecture, validation, and testing — not a tutorial clone.

## Features

- JWT-based authentication (register/login)
- Role-based user accounts (Customer, Support Agent, Admin)
- Full CRUD for support tickets, with status tracking (Open, In Progress, Resolved, Closed)
- Threaded comments on tickets
- Request validation with detailed field-level error messages
- Unit-tested service layer (JUnit 5 + Mockito)

## Tech Stack

- Java 17
- Spring Boot 3.x (Web, Data JPA, Security, Validation)
- PostgreSQL
- JWT (jjwt 0.11.5)
- Maven
- Lombok
- JUnit 5 / Mockito / AssertJ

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

## Testing

The service layer has unit test coverage using JUnit 5 and Mockito, with repositories mocked to isolate business logic from the database. Controller-level integration tests are planned as a future addition.

## What I'd Improve With More Time

- Controller/integration tests with MockMvc
- Replace `CommentService`'s in-memory filtering with a proper `findByTicketId` repository query
- Pagination on list endpoints
- Role-based endpoint authorization (currently any authenticated user can access any endpoint)