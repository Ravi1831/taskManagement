# Task Management API

A RESTful Task Management API built with **Spring Boot 4**, **Java 21**, **Spring Data JPA**, and an in-memory **H2** database. It supports creating, reading, updating, and deleting tasks, with pagination and filtering by status on the list endpoint.

---

## Prerequisites

Install the following on your machine before building or running the project:

| Tool | Version | Purpose |
|------|---------|---------|
| **JDK** | 21 or later | Compile and run the application |
| **Apache Maven** | 3.9+ (or use the included Maven Wrapper) | Dependency management, build, and test |

### Verify installations

```bash
java -version
```

Expected output should show Java **21** (or higher).

```bash
mvn -version
```

Expected output should show Maven **3.9+** and Java 21.

---

## Getting the project

Clone or download the repository, then open a terminal in the project root (the folder that contains `pom.xml`):

```bash
cd path/to/task
```

---

## Installing dependencies

All runtime and test libraries are declared in `pom.xml`. Maven downloads them automatically; you do not need to install JARs manually.

### Option 1: Maven Wrapper (recommended)

The project includes `mvnw` / `mvnw.cmd`, which uses a fixed Maven version for consistent builds.

**Windows:**

```cmd
mvnw.cmd dependency:resolve
```

**macOS / Linux:**

```bash
./mvnw dependency:resolve
```

### Option 2: System Maven

If Maven is installed globally:

```bash
mvn dependency:resolve
```

This command downloads all dependencies into your local Maven repository (`~/.m2/repository` on most systems). The first run may take a few minutes depending on your network.

### Main dependencies (managed via `pom.xml`)

- Spring Boot Web (REST API)
- Spring Boot Data JPA
- Spring Boot Validation
- H2 Database (in-memory, runtime)
- Lombok (compile-time)
- Spring Boot Test, Mockito, JUnit 5 (test scope)

---

## Compiling the project

**Windows:**

```cmd
mvnw.cmd clean compile
```

**macOS / Linux:**

```bash
./mvnw clean compile
```

Or with system Maven:

```bash
mvn clean compile
```

A successful build ends with `BUILD SUCCESS` and compiled classes under `target/classes`.

---

## Running the application

Start the Spring Boot application:

**Windows:**

```cmd
mvnw.cmd spring-boot:run
```

**macOS / Linux:**

```bash
./mvnw spring-boot:run
```

Or:

```bash
mvn spring-boot:run
```

When startup completes, the API is available at:

**Base URL:** `http://localhost:8080`

### H2 database console (optional)

With the app running, open:

**URL:** `http://localhost:8080/h2-console`

| Setting | Value |
|---------|--------|
| JDBC URL | Shown in the application startup log (e.g. `jdbc:h2:mem:...`) |
| User Name | `sa` |
| Password | *(leave empty)* |

---

## Running tests

Run all unit, controller, and integration tests:

```bash
mvnw test
```

Run only integration tests:

```bash
mvnw test -Dtest=TaskApiIntegrationTest
```

Tests use an isolated H2 database configured in `src/test/resources/application-test.properties`.

---

## Building a runnable JAR

```bash
mvnw clean package
```

Run the JAR:

```bash
java -jar target/task-0.0.1-SNAPSHOT.jar
```

---

## API overview

Base path: `/tasks`

| Method | Endpoint | Description | Success |
|--------|----------|-------------|---------|
| `POST` | `/tasks` | Create a task | `201 Created` |
| `GET` | `/tasks/{id}` | Get task by ID | `200 OK` |
| `PUT` | `/tasks/{id}` | Partial update | `200 OK` |
| `DELETE` | `/tasks/{id}` | Delete task | `204 No Content` |
| `GET` | `/tasks` | List tasks (paginated, optional status filter) | `200 OK` |

### List tasks — query parameters

| Parameter | Required | Default | Description |
|-----------|----------|---------|-------------|
| `status` | No | — | Filter by status: `PENDING`, `IN_PROGRESS`, `DONE`, `PENDING_IN` |
| `page` | No | `0` | Page index (0-based) |
| `size` | No | `10` | Number of items per page |

**Example:** `GET /tasks?status=PENDING&page=0&size=10`

**Paged response:**

```json
{
  "content": [
    {
      "id": "uuid",
      "title": "My task",
      "description": "Details",
      "status": "PENDING",
      "dueDate": "2026-06-01"
    }
  ],
  "page": 0,
  "size": 10,
  "totalElements": 1,
  "totalPages": 1
}
```

### Create task — request body

```json
{
  "title": "My task",
  "description": "Optional description",
  "status": "PENDING",
  "dueDate": "2026-06-01"
}
```

- `title` — required, non-blank  
- `dueDate` — required, format **`yyyy-MM-dd`** (e.g. `2026-06-02`, not `2026-06-2`)  
- `status` — optional on create (defaults to `PENDING` in the service layer)

### Error responses

Errors return a JSON body with fields such as `message`, `errorCode`, and `status`. Examples:

| Situation | HTTP status | `errorCode` |
|-----------|-------------|-------------|
| Task not found | `404` | `TASK_NOT_FOUND` |
| Validation failure | `400` | `VALIDATION_ERROR` |
| Invalid JSON / date format | `400` | `INVALID_JSON` |
| Bad request (e.g. past due date on update) | `400` | `BAD_REQUEST` |

---

## Example requests (curl)

**Create a task:**

```bash
curl -X POST http://localhost:8080/tasks \
  -H "Content-Type: application/json" \
  -d "{\"title\":\"Learn Spring\",\"description\":\"TDD practice\",\"dueDate\":\"2026-06-15\"}"
```

**Get all tasks (paginated):**

```bash
curl "http://localhost:8080/tasks?page=0&size=10"
```

**Filter by status:**

```bash
curl "http://localhost:8080/tasks?status=PENDING"
```

**Get task by ID:**

```bash
curl http://localhost:8080/tasks/{id}
```

**Update a task:**

```bash
curl -X PUT http://localhost:8080/tasks/{id} \
  -H "Content-Type: application/json" \
  -d "{\"title\":\"Updated title\",\"status\":\"IN_PROGRESS\"}"
```

**Delete a task:**

```bash
curl -X DELETE http://localhost:8080/tasks/{id}
```

---

## Project structure

```
task/
├── pom.xml                          # Maven build and dependencies
├── mvnw, mvnw.cmd                   # Maven Wrapper
├── README.md
└── src/
    ├── main/
    │   ├── java/com/rv/task/
    │   │   ├── TaskApplication.java
    │   │   ├── controller/          # REST endpoints
    │   │   ├── services/            # Business logic
    │   │   ├── repositories/        # JPA repositories
    │   │   ├── models/              # Entity and enums
    │   │   ├── models/dtos/         # Request/response DTOs
    │   │   ├── exception/           # Custom exceptions and error handling
    │   │   └── utils/               # Mappers
    │   └── resources/
    │       └── application.properties
    └── test/
        ├── java/com/rv/task/
        │   ├── controller/          # @WebMvcTest
        │   ├── services/impl/       # Service unit tests
        │   └── integration/         # End-to-end API tests
        └── resources/
            └── application-test.properties
```

---

## Troubleshooting

| Problem | Suggested fix |
|---------|----------------|
| `java: invalid source release` | Install JDK 21 and set `JAVA_HOME` to the JDK 21 path |
| `mvn` not found | Use `mvnw` / `mvnw.cmd` from the project root, or install Maven |
| Dependencies fail to download | Check internet/proxy; run `mvnw dependency:resolve -U` |
| Port 8080 already in use | Stop the other process or set `server.port=8081` in `application.properties` |
| Date parse error on create/update | Use `yyyy-MM-dd` with a two-digit day (e.g. `2026-06-02`) |

---

## License

This project is provided for educational and practice purposes.
