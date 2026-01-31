# Quarkus Hexagonal Demo

A demonstration project showcasing **Hexagonal Architecture (Ports and Adapters)** using **Quarkus** and **Kotlin**. This project implements a complete User Management API with clean separation of concerns.

## Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│                         Application                              │
├─────────────────────────────────────────────────────────────────┤
│                                                                  │
│  ┌──────────────┐      ┌──────────────┐      ┌──────────────┐   │
│  │   REST API   │      │    Domain    │      │   Database   │   │
│  │   (in/rest)  │─────▶│   (domain)   │◀─────│  (out/data)  │   │
│  │              │      │              │      │              │   │
│  │  Controller  │      │   UseCase    │      │   Adapter    │   │
│  │     DTO      │      │    Model     │      │   Entity     │   │
│  └──────────────┘      │    Ports     │      │  Repository  │   │
│                        └──────────────┘      └──────────────┘   │
│                                                                  │
└─────────────────────────────────────────────────────────────────┘
```

### Modules

| Module | Description |
|--------|-------------|
| **domain** | Core business logic, framework-independent (pure Kotlin) |
| **in/rest** | Input adapter - REST API endpoints |
| **out/data** | Output adapter - Database persistence |
| **app** | Application assembly and configuration |

## Tech Stack

- **Quarkus** 3.17.5
- **Kotlin** 2.0.21
- **Java** 21
- **Gradle** 8.10.2
- **PostgreSQL** (with DevServices for dev/test)
- **Hibernate Reactive** (Panache) with R2DBC
- **Mutiny** (reactive streams)
- **Flyway** (database migrations)
- **Kotlin Coroutines** + Mutiny integration

## Getting Started

### Prerequisites

- Java 21+
- Gradle 8.10+

### Running the Application

```bash
# Development mode with hot reload
./gradlew quarkusDev

# Production build
./gradlew build
java -jar app/build/quarkus-app/quarkus-run.jar
```

The application will start at `http://localhost:8080`

### Building Native Image

```bash
./gradlew nativeBuild
```

## API Endpoints

Base URL: `http://localhost:8080/api/users`

| Method | Endpoint | Description | Status Codes |
|--------|----------|-------------|--------------|
| `POST` | `/api/users` | Create a new user | 201, 400 |
| `GET` | `/api/users/{id}` | Get user by ID | 200, 404 |
| `GET` | `/api/users` | Get all users | 200 |
| `DELETE` | `/api/users/{id}` | Delete user | 204, 404 |

### Request/Response Examples

**Create User**
```bash
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{"name": "John Doe", "email": "john@example.com"}'
```

Response:
```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "name": "John Doe",
  "email": "john@example.com"
}
```

**Get User**
```bash
curl http://localhost:8080/api/users/550e8400-e29b-41d4-a716-446655440000
```

**List All Users**
```bash
curl http://localhost:8080/api/users
```

**Delete User**
```bash
curl -X DELETE http://localhost:8080/api/users/550e8400-e29b-41d4-a716-446655440000
```

## API Documentation

- **Swagger UI**: http://localhost:8080/swagger-ui
- **OpenAPI Spec**: http://localhost:8080/openapi

## Project Structure

```
quarkus-hexagonal-demo/
├── app/                          # Application assembly
│   └── src/main/kotlin/
│       ├── BeanFactory.kt        # CDI bean producers
│       └── OpenApiConfig.kt      # OpenAPI configuration
│
├── domain/                       # Core business logic
│   └── src/main/kotlin/
│       ├── model/
│       │   └── User.kt           # Domain entity
│       ├── port/
│       │   ├── input/
│       │   │   └── UserInputPort.kt
│       │   └── output/
│       │       └── UserOutputPort.kt
│       └── usecase/
│           └── UserUseCase.kt    # Business logic
│
├── in/rest/                      # REST input adapter
│   └── src/main/kotlin/
│       ├── adapter/
│       │   └── UserController.kt # REST endpoints
│       └── dto/
│           └── UserDto.kt        # Request/Response DTOs
│
└── out/data/                     # Data output adapter
    └── src/main/kotlin/
        ├── adapter/
        │   └── UserDataAdapter.kt
        ├── entity/
        │   └── UserEntity.kt     # JPA entity
        └── repository/
            └── UserRepository.kt # Panache repository
```

## Domain Model

```kotlin
data class User(
    val id: UUID = UUID.randomUUID(),
    val name: String,
    val email: String
)
```

## Database

The application uses **PostgreSQL** with **Hibernate Reactive (R2DBC)** for non-blocking database access and **Flyway** for migrations.

### Reactive Stack

```
┌─────────────────────────────────────────────────────────┐
│                    Application                           │
├─────────────────────────────────────────────────────────┤
│  Kotlin Coroutines (suspend functions)                  │
│           ↓                                              │
│  Mutiny (awaitSuspending)                               │
│           ↓                                              │
│  Hibernate Reactive + Panache                           │
│           ↓                                              │
│  Vert.x Reactive PostgreSQL Client (R2DBC)              │
│           ↓                                              │
│  PostgreSQL Database                                    │
└─────────────────────────────────────────────────────────┘
```

### DevServices (Zero Configuration)

In **dev** and **test** modes, Quarkus automatically starts a PostgreSQL container using **Testcontainers**. No manual database setup required!

```bash
# Just run - Quarkus starts PostgreSQL automatically
./gradlew quarkusDev
```

### Key Features

- **Non-blocking I/O**: All database operations are reactive
- **Kotlin Coroutines**: Seamless integration with `suspend` functions
- **Mutiny**: Reactive streams library with Kotlin extensions
- **Flyway**: Schema migrations (uses JDBC, runs at startup)
- **DevServices**: Automatic PostgreSQL container for dev/test

### Migrations

- `V1__create_users_table.sql` - Creates the users table
- `V2__add_users_unique_email.sql` - Adds unique constraint on email

### Schema

```sql
CREATE TABLE users (
    id UUID PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

## Testing

```bash
# Run all tests
./gradlew test

# Run with verbose output
./gradlew test --info
```

### Test Coverage

- **Integration Tests** (`UserControllerTest.kt`): REST API tests using RestAssured
- **Unit Tests** (`UserUseCaseTest.kt`): Domain logic tests with fake implementations

## Configuration

Main configuration in `app/src/main/resources/application.properties`:

```properties
# Reactive DataSource (R2DBC) - PostgreSQL
quarkus.datasource.db-kind=postgresql

# DevServices: Auto-starts PostgreSQL container
quarkus.datasource.devservices.enabled=true
quarkus.datasource.devservices.image-name=postgres:16-alpine

# Production (override with environment variables)
%prod.quarkus.datasource.reactive.url=${DB_REACTIVE_URL}
%prod.quarkus.datasource.jdbc.url=${DB_JDBC_URL}

# Flyway
quarkus.flyway.migrate-at-start=true

# HTTP
quarkus.http.port=8080

# Logging
quarkus.log.level=INFO
quarkus.log.category."com.hexagonal".level=DEBUG
```

## Hexagonal Architecture

### What is Hexagonal Architecture?

**Hexagonal Architecture** (also known as **Ports and Adapters**) was introduced by Alistair Cockburn in 2005. It's an architectural pattern that aims to create loosely coupled application components that can be easily connected to their software environment through ports and adapters.

The main goal is to **isolate the core business logic** from external concerns like databases, web frameworks, and third-party services.

### The Hexagon

```
                            ┌─────────────────┐
                            │   REST Client   │
                            └────────┬────────┘
                                     │
                            ┌────────▼────────┐
                            │  Input Adapter  │
                            │  (Controller)   │
                            └────────┬────────┘
                                     │
                            ┌────────▼────────┐
                            │   Input Port    │
                            │  (Interface)    │
                            └────────┬────────┘
                                     │
        ┌────────────────────────────┼────────────────────────────┐
        │                            │                            │
        │                   ┌────────▼────────┐                   │
        │                   │                 │                   │
        │                   │     DOMAIN      │                   │
        │                   │                 │                   │
        │                   │   - Entities    │                   │
        │                   │   - Use Cases   │                   │
        │                   │   - Business    │                   │
        │                   │     Rules       │                   │
        │                   │                 │                   │
        │                   └────────┬────────┘                   │
        │                            │                            │
        └────────────────────────────┼────────────────────────────┘
                                     │
                            ┌────────▼────────┐
                            │  Output Port    │
                            │  (Interface)    │
                            └────────┬────────┘
                                     │
                            ┌────────▼────────┐
                            │ Output Adapter  │
                            │  (Repository)   │
                            └────────┬────────┘
                                     │
                            ┌────────▼────────┐
                            │    Database     │
                            └─────────────────┘
```

### Core Concepts

#### 1. Domain (The Hexagon Core)

The **domain** is the heart of the application containing:
- **Entities**: Core business objects (`User`)
- **Use Cases**: Application-specific business rules (`UserUseCase`)
- **Domain Services**: Business logic that doesn't belong to a single entity

**Key Rule**: The domain has **NO dependencies** on frameworks, databases, or external services.

```kotlin
// domain/model/User.kt - Pure domain entity
data class User(
    val id: UUID = UUID.randomUUID(),
    val name: String,
    val email: String
)
```

#### 2. Ports (Interfaces)

Ports are **interfaces** that define how the domain communicates with the outside world.

**Input Ports** (Driving/Primary): Define what the application **can do**
```kotlin
// domain/port/input/UserInputPort.kt
interface UserInputPort {
    suspend fun createUser(name: String, email: String): User
    suspend fun getUser(id: UUID): User?
    suspend fun getAllUsers(): List<User>
    suspend fun deleteUser(id: UUID): Boolean
}
```

**Output Ports** (Driven/Secondary): Define what the application **needs**
```kotlin
// domain/port/output/UserOutputPort.kt
interface UserOutputPort {
    suspend fun save(user: User): User
    suspend fun findById(id: UUID): User?
    suspend fun findAll(): List<User>
    suspend fun delete(id: UUID): Boolean
}
```

#### 3. Adapters (Implementations)

Adapters are **concrete implementations** that connect the domain to the external world.

**Input Adapters** (Driving): Receive requests and call input ports
```kotlin
// in/rest/adapter/UserController.kt
@Path("/api/users")
class UserController(private val userInputPort: UserInputPort) {

    @POST
    suspend fun createUser(request: CreateUserRequest): Response {
        val user = userInputPort.createUser(request.name, request.email)
        return Response.status(201).entity(user.toResponse()).build()
    }
}
```

**Output Adapters** (Driven): Implement output ports to interact with infrastructure
```kotlin
// out/data/adapter/UserDataAdapter.kt
@ApplicationScoped
class UserDataAdapter(private val repository: UserRepository) : UserOutputPort {

    override suspend fun save(user: User): User {
        repository.persist(user.toEntity())
        return user
    }
}
```

### Dependency Flow

```
┌─────────────────────────────────────────────────────────────────────┐
│                         DEPENDENCY DIRECTION                         │
├─────────────────────────────────────────────────────────────────────┤
│                                                                      │
│   Input Adapter ──────▶ Input Port ◀────── Domain                   │
│   (Controller)         (Interface)         (UseCase)                │
│                                                                      │
│   Output Adapter ─────▶ Output Port ◀───── Domain                   │
│   (Repository)         (Interface)         (UseCase)                │
│                                                                      │
├─────────────────────────────────────────────────────────────────────┤
│   ✓ Adapters depend on Ports (interfaces)                           │
│   ✓ Domain defines Ports                                            │
│   ✓ Domain has NO external dependencies                             │
│   ✓ Dependency Inversion Principle applied                          │
└─────────────────────────────────────────────────────────────────────┘
```

### How This Project Implements Hexagonal Architecture

| Layer | Module | Components | Dependencies |
|-------|--------|------------|--------------|
| **Domain** | `domain/` | User, UserInputPort, UserOutputPort, UserUseCase | None (pure Kotlin) |
| **Input Adapter** | `in/rest/` | UserController, DTOs | domain, Quarkus REST |
| **Output Adapter** | `out/data/` | UserDataAdapter, UserEntity, UserRepository | domain, Hibernate |
| **Application** | `app/` | BeanFactory, Configuration | All modules |

### Benefits of Hexagonal Architecture

| Benefit | Description |
|---------|-------------|
| **Testability** | Domain can be tested in isolation with fake adapters |
| **Flexibility** | Easy to swap adapters (e.g., change database, add CLI) |
| **Maintainability** | Clear separation of concerns |
| **Independence** | Domain doesn't depend on frameworks |
| **Parallel Development** | Teams can work on different adapters simultaneously |

### Testing Strategy

```
┌─────────────────────────────────────────────────────────────────┐
│                        TESTING PYRAMID                           │
├─────────────────────────────────────────────────────────────────┤
│                                                                  │
│                      ┌─────────────┐                            │
│                      │    E2E      │  Integration Tests         │
│                      │   Tests     │  (UserControllerTest)      │
│                      └──────┬──────┘                            │
│                    ┌────────┴────────┐                          │
│                    │  Integration    │  Adapter Tests           │
│                    │     Tests       │  (with real DB)          │
│                    └────────┬────────┘                          │
│              ┌──────────────┴──────────────┐                    │
│              │         Unit Tests          │  Domain Tests      │
│              │    (UserUseCaseTest)        │  (with fakes)      │
│              └─────────────────────────────┘                    │
│                                                                  │
└─────────────────────────────────────────────────────────────────┘
```

**Unit Tests** - Test domain logic with fake output ports:
```kotlin
class UserUseCaseTest {
    private val fakeOutputPort = FakeUserOutputPort()
    private val useCase = UserUseCase(fakeOutputPort)

    @Test
    fun `should create user`() = runTest {
        val user = useCase.createUser("John", "john@example.com")
        assertNotNull(user.id)
    }
}
```

**Integration Tests** - Test adapters with real infrastructure:
```kotlin
@QuarkusTest
class UserControllerTest {
    @Test
    fun `should create user via REST`() {
        given()
            .contentType(ContentType.JSON)
            .body("""{"name": "John", "email": "john@test.com"}""")
        .`when`()
            .post("/api/users")
        .then()
            .statusCode(201)
    }
}
```

### Adding New Features

To add a new feature following hexagonal architecture:

1. **Define the domain model** in `domain/model/`
2. **Create/update ports** in `domain/port/`
3. **Implement business logic** in `domain/usecase/`
4. **Create input adapter** in `in/rest/` (or other input)
5. **Create output adapter** in `out/data/` (or other output)
6. **Wire dependencies** in `app/BeanFactory.kt`

### References

- [Hexagonal Architecture - Alistair Cockburn](https://alistair.cockburn.us/hexagonal-architecture/)
- [Ports and Adapters Pattern](https://en.wikipedia.org/wiki/Hexagonal_architecture_(software))
- [Clean Architecture - Robert C. Martin](https://blog.cleancoder.com/uncle-bob/2012/08/13/the-clean-architecture.html)

## License

This project is for demonstration purposes.