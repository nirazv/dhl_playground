# User Management Service

Spring Boot + Kotlin based **User Management REST API** built as part of a **technical HR assignment**.  
The project demonstrates clean architecture, REST best practices, and testable, maintainable code.

---

## Author

**Neeraj Verma**  
Senior Software Engineer – Java / Kotlin / Spring Boot

---

## Getting Started

This application provides REST APIs to **create, read, update, and delete users** using Spring Boot 3.x and Kotlin.

Key highlights:
- Clean layering (Controller, Service, Repository)
- DTO–Entity separation
- Centralized exception handling
- Swagger UI (OpenAPI)
- Unit + integration testing

---

## Technology Stack

- **Language:** Kotlin
- **Framework:** Spring Boot 3.x
- **Build Tool:** Gradle (Kotlin DSL)
- **Database:** H2 (In-memory)
- **ORM:** Spring Data JPA (Hibernate)
- **API Documentation:** Springdoc OpenAPI (Swagger UI)
- **Testing:** JUnit 5, Mockito

---

## Project Structure

```text
com.playground.dhl
 ├─ config          # OpenAPI / Swagger configuration
 ├─ exception       # ApiException & GlobalExceptionHandler
 ├─ user
 │   ├─ UserController.kt
 │   ├─ UserService.kt
 │   ├─ UserRepository.kt
 │   ├─ UserEntity.kt
 │   ├─ UserDtos.kt
 └─ DhlPlaygroundApplication.kt
```

---

## Architecture Diagram

![User Management Architecture](docs/architecture.png)
---

## REST API Endpoints
- **Base URL:** http://localhost:8081/api/users


### User APIs

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST   | `/api/users` | Create a new user |
| GET    | `/api/users/{id}` | Fetch user by UUID |
| GET    | `/api/users` | Fetch all users |
| PATCH  | `/api/users/{id}` | Partially update user details |
| DELETE | `/api/users/{id}` | Delete a user |


## Data Model

### User Entity

| Field | Type | Description |
|-------|------|-------------|
| id | UUID | Primary key |
| email | String | Unique email |
| name | String | User name |
| active | Boolean | User status |
| createdAt | Timestamp | Created time |
| updatedAt | Timestamp | Updated time |

## Database Configuration

- Uses **H2 in-memory database**
- Database schema and sample data are initialized at startup using:
    - `schema.sql`
    - `data.sql`

### H2 Console

```text
http://localhost:8081/h2-console
```
### JDBC URL
```text
 jdbc:h2:mem:testdb
```

## Design Decisions

- **UUID as primary key** for better scalability and uniqueness across systems
- **PATCH** used for partial updates instead of full resource replacement
- **DTOs** prevent exposing persistence entities directly to API consumers
- **Service layer** handles business logic and DTO ↔ Entity mapping
- **Centralized exception handling** ensures consistent API error responses
- **Swagger/OpenAPI** used for clear and interactive API documentation
- **H2 in-memory database** used for lightweight testing and fast startup

---

## How to Run

```bash
./gradlew bootRun
```

## Application runs on:

```bash 
http://localhost:8081
```

## Future Enhancements

- Pagination and sorting
- PostgreSQL integration
- Kafka-based event publishing
- Flyway database migrations
- JWT authentication
- Docker support

## Reference Documentation

For further reference, please consider the following sections:

- [Official Gradle documentation](https://docs.gradle.org)
- [Spring Boot Gradle Plugin Reference Guide](https://docs.spring.io/spring-boot/4.0.2/gradle-plugin)
- [Spring Web](https://docs.spring.io/spring-boot/4.0.2/reference/web/servlet.html)
- [Spring Data JPA](https://docs.spring.io/spring-data/jpa/docs/current/reference/html/)
- [Springdoc OpenAPI](https://springdoc.org)

---
