# HelpDesk Backend API

[![CI](https://github.com/jaya-che/helpdesk-backend/actions/workflows/ci.yml/badge.svg)](https://github.com/jaya-che/helpdesk-backend/actions/workflows/ci.yml)

**Live demo (Swagger UI):** https://helpdesk-backend.onrender.com/swagger-ui/index.html
_Hosted on Render's free tier: the first request after a quiet spell can take about a minute while the server wakes up._

A secure RESTful ticket-management backend built with **Java 17, Spring Boot 4.1, PostgreSQL, Spring Security, and JWT authentication**.

The project models a real support/help-desk workflow where customers can create and track support tickets, support agents can manage ticket progress, and administrators have elevated management permissions.

It was built as a backend portfolio project to demonstrate REST API design, authentication, role-based authorization, persistence, validation, pagination, filtering, API documentation, and automated testing.

---

## Key Features

- User registration and login
- JWT-based stateless authentication
- Role-Based Access Control (RBAC)
- CUSTOMER, SUPPORT_AGENT, and ADMIN roles
- Ticket creation and retrieval
- Ticket status management
- Ticket deletion with role restrictions
- Threaded ticket comments
- Request validation
- Global error handling
- PostgreSQL persistence with Spring Data JPA
- Ticket pagination
- Filtering by status, priority, and category
- Combined ticket filtering
- Swagger / OpenAPI documentation
- JUnit 5 and Mockito service tests
- MockMvc security tests for RBAC
- Password hashes excluded from API responses

---

## Architecture

The application follows a layered Spring Boot architecture:

```text
Client
(Postman / Swagger / Frontend)
        |
        v
Spring Security + JWT Filter
        |
        v
Controller Layer
        |
        v
Service Layer
        |
        v
Repository Layer
        |
        v
PostgreSQL
```

### Controller Layer

Handles HTTP requests and API responses.

### Service Layer

Contains application and ticket-management business logic.

### Repository Layer

Uses Spring Data JPA to communicate with PostgreSQL.

### Security Layer

Validates JWT tokens and applies role-based authorization before protected requests reach the controllers.

---

## Tech Stack

| Technology | Purpose |
|---|---|
| Java 17 | Programming language |
| Spring Boot 4.1 | Application framework |
| Spring MVC | REST API |
| Spring Security | Authentication and authorization |
| Spring Data JPA | Persistence |
| PostgreSQL | Relational database |
| JWT / JJWT | Stateless authentication |
| Maven | Build and dependency management |
| Lombok | Boilerplate reduction |
| Bean Validation | Request validation |
| Springdoc OpenAPI | Swagger / API documentation |
| JUnit 5 | Testing |
| Mockito | Mocking |
| MockMvc | Controller/security testing |

---

## Authentication

The application uses JWT-based stateless authentication.

After successful registration or login, the API returns a JWT.

Protected requests include the token in the HTTP header:

```text
Authorization: Bearer <JWT_TOKEN>
```

JWTs have a configured expiration time and are signed using an application secret.

The JWT signing secret can be supplied through the `JWT_SECRET` environment variable.

---

## Role-Based Access Control

Three roles are supported.

### CUSTOMER

Customers can authenticate, create tickets, and view ticket information.

Customers cannot perform privileged ticket-management operations such as changing ticket status or deleting tickets.

### SUPPORT_AGENT

Support agents can access tickets and update ticket status.

Support agents cannot delete tickets.

### ADMIN

Administrators have elevated permissions, including ticket deletion and access to protected user-management endpoints.

Spring Security enforces these permissions at the HTTP endpoint level.

---

## API Endpoints

### Authentication

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/auth/register` | Register user |
| POST | `/api/auth/login` | Login and receive JWT |

### Users

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/users` | List users |
| GET | `/api/users/{id}` | Retrieve user |

User-management endpoints are restricted to ADMIN access.

### Tickets

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/tickets` | Create ticket |
| GET | `/api/tickets` | Retrieve paginated/filtered tickets |
| GET | `/api/tickets/{id}` | Retrieve ticket |
| PUT | `/api/tickets/{id}/status` | Update ticket status |
| DELETE | `/api/tickets/{id}` | Delete ticket |

### Comments

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/tickets/{ticketId}/comments` | Add comment |
| GET | `/api/tickets/{ticketId}/comments` | Retrieve ticket comments |

---

## Pagination and Filtering

`GET /api/tickets` supports pagination and optional filtering.

### Pagination

```text
GET /api/tickets?page=0&size=5
```

### Filter by status

```text
GET /api/tickets?status=OPEN
```

### Filter by priority

```text
GET /api/tickets?priority=HIGH
```

### Filter by category

```text
GET /api/tickets?category=TECHNICAL
```

### Combined filtering

```text
GET /api/tickets?status=OPEN&priority=HIGH&category=TECHNICAL&page=0&size=5
```

Spring Data JPA Specifications are used to construct filters dynamically.

---

## Example Ticket

```json
{
  "title": "Login issue",
  "description": "Unable to login to the application",
  "category": "TECHNICAL",
  "priority": "MEDIUM"
}
```

The authenticated user is associated with the ticket automatically.

---

## Ticket Workflow

A typical ticket begins with:

```text
OPEN
```

Authorized support staff can update its status, for example:

```text
OPEN -> IN_PROGRESS
```

The exact available status values are defined by the `Ticket.Status` enum.

---

## Swagger / OpenAPI

Interactive API documentation is provided using Springdoc OpenAPI.

After starting the application, open:

```text
http://localhost:8080/swagger-ui/index.html
```

Swagger can be used to:

- inspect endpoints
- test requests
- authenticate with JWT
- create tickets
- retrieve tickets
- test pagination
- test filters
- update ticket status
- test role-based access

Click **Authorize** and provide a valid JWT before accessing protected endpoints.

---

## Project Structure

```text
src/main/java/com/helpdesk/helpdesk_backend/
|
├── config/
|   └── OpenApiConfig.java
|
├── controller/
|   └── REST controllers
|
├── entity/
|   ├── User.java
|   ├── Ticket.java
|   └── Comment.java
|
├── repository/
|   └── Spring Data JPA repositories
|
├── service/
|   └── Business logic
|
├── security/
|   ├── JwtAuthFilter.java
|   ├── JwtUtil.java
|   └── SecurityConfig.java
|
└── exception/
    └── Global exception handling
```

---

## Running Locally

### Prerequisites

Install:

- Java 17
- PostgreSQL
- Git

The repository includes the Maven Wrapper, so a separate Maven installation is not required.

### 1. Clone the repository

```bash
git clone <repository-url>
cd helpdesk-backend
```

### 2. Create PostgreSQL database

```sql
CREATE DATABASE helpdesk_db;
```

### 3. Configure database credentials

Configure your local `application.properties` or environment-specific configuration with your PostgreSQL credentials.

Example:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/helpdesk_db
spring.datasource.username=postgres
spring.datasource.password=your_password

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
```

For JWT signing, set an environment variable:

```text
JWT_SECRET=<your-secure-secret>
```

Do not commit production credentials or secrets to source control.

### 4. Run the application

Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

macOS/Linux:

```bash
./mvnw spring-boot:run
```

The application runs at:

```text
http://localhost:8080
```

---

## Testing

Run all tests with:

### Windows

```powershell
.\mvnw.cmd test
```

### macOS/Linux

```bash
./mvnw test
```

The project includes service-layer unit tests and controller/security tests.

RBAC tests verify important authorization rules including:

```text
CUSTOMER      -> cannot update ticket status
SUPPORT_AGENT -> can update ticket status
SUPPORT_AGENT -> cannot delete ticket
ADMIN         -> can delete ticket
```

Repositories are mocked where appropriate so business and authorization behavior can be tested independently.

---

## Security

Security measures implemented include:

- BCrypt password hashing
- JWT authentication
- Stateless Spring Security sessions
- Role-based endpoint authorization
- Protected user-management operations
- Password fields excluded from JSON API responses
- JWT signing secret configurable through environment variables
- Request validation
- CSRF disabled for the stateless REST API

---

## Development Highlights

While building the project, I implemented and tested several backend concerns that commonly appear in production APIs:

- JWT authentication and request filtering
- role-based authorization
- persistence with PostgreSQL
- dynamic filtering using JPA Specifications
- pagination using Spring Data
- Swagger/OpenAPI integration
- validation and error handling
- automated security testing with MockMvc

During development, I also recovered an accidentally overwritten service implementation using IntelliJ Local History and continued development without losing the working implementation.

---

## Future Improvements

Potential future extensions include:

- Docker support
- CI/CD with GitHub Actions
- deployment to a cloud platform
- refresh-token authentication
- ticket assignment to individual support agents
- search by ticket title/description
- audit logging
- improved DTO-based API responses
- expanded integration-test coverage

---

## Author

**Jaya**

Backend portfolio project built with Java, Spring Boot and PostgreSQL.
---

## Docker

The application is fully containerized using Docker and Docker Compose. The Spring Boot API and PostgreSQL database run as separate containers and communicate through a Docker network.

### Architecture

```text
Client / Swagger UI
        |
        v
Spring Boot REST API
   (Port 8080)
        |
        v
PostgreSQL Database
   (Port 5432)
```

### Prerequisites

- Docker Desktop
- Docker Compose

Java, Maven, and PostgreSQL do not need to be installed separately when running the application with Docker.

### Environment Variables

Create a `.env` file in the project root:

```env
DB_PASSWORD=your_database_password
JWT_SECRET=your_secure_jwt_secret
```

The `.env` file is excluded from Git and should never be committed.

### Run with Docker

Build and start the application and PostgreSQL database:

```bash
docker compose up -d --build
```

Check the running containers:

```bash
docker compose ps
```

Expected services:

```text
helpdesk-backend
helpdesk-postgres
```

The PostgreSQL container includes a health check, and the backend waits for the database to become healthy before starting.

### API Documentation

Once the containers are running, Swagger UI is available at:

```text
http://localhost:8080/swagger-ui/index.html
```

From Swagger UI you can register/login users, obtain a JWT token, authorize requests, and test the protected ticket-management endpoints.

### Stop the Application

```bash
docker compose down
```

PostgreSQL data is persisted using a Docker volume, so stopping and recreating the containers does not remove the stored application data.