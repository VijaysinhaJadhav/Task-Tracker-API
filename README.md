# Task Tracker API

A RESTful Spring Boot API for lightweight project and task management.

## Tech Stack

- **Java 17** + **Spring Boot 3.2.5**
- **Spring Data JPA** / **Hibernate**
- **H2** in-memory database
- **Bean Validation** (Jakarta)
- **SpringDoc OpenAPI** (Swagger UI)
- **JUnit 5** + **Mockito** for unit tests
- **Maven** build tool

---

## Prerequisites

| Tool | Version |
|------|---------|
| Java | 17+ |
| Maven | 3.8+ |
| Docker | 24+ (optional) |

---

## Getting Started

### 1. Clone the repository

```bash
git clone https://github.com/<your-username>/task-tracker-api.git
cd task-tracker-api
```

### 2. Build the project

```bash
mvn clean package -DskipTests
```

### 3. Run the application

```bash
mvn spring-boot:run
```

The server starts on **http://localhost:8080**.

### 4. Run with Docker

```bash
docker build -t task-tracker-api .
docker run -p 8080:8080 task-tracker-api
```

---

## Useful URLs

| URL | Description |
|-----|-------------|
| http://localhost:8080/swagger-ui.html | Swagger UI |
| http://localhost:8080/api-docs | Raw OpenAPI JSON |
| http://localhost:8080/h2-console | H2 database console |
| http://localhost:8080/api/info | App name & version |

**H2 console settings:**
- JDBC URL: `jdbc:h2:mem:tasktracker`
- Username: `sa`
- Password: *(empty)*

---

## Running Tests

```bash
mvn test
```

---

## Configuration

All tuneable values live in `src/main/resources/application.properties`:

```properties
app.name=Task Tracker API
app.version=1.0.0
task.default-priority=MEDIUM
pagination.default-page-size=10
```

---

## API Overview

### Info

```
GET /api/info
```

### Projects

```
POST   /api/projects
GET    /api/projects
GET    /api/projects/{id}
PUT    /api/projects/{id}
DELETE /api/projects/{id}
GET    /api/projects/{id}/tasks
```

### Users

```
POST   /api/users
GET    /api/users
GET    /api/users/{id}
PUT    /api/users/{id}
DELETE /api/users/{id}
```

### Tasks

```
POST   /api/tasks
GET    /api/tasks          (filter: ?projectId=1&status=TODO)
GET    /api/tasks/{id}
PUT    /api/tasks/{id}
DELETE /api/tasks/{id}
```

All list endpoints support pagination: `?page=0&size=5&sortBy=id&sortDir=desc`

---

## Sample curl Requests

### Create a project

```bash
curl -s -X POST http://localhost:8080/api/projects \
  -H "Content-Type: application/json" \
  -d '{"name":"Backend Revamp","description":"Revamp all backend services"}' | jq
```

### List projects

```bash
curl -s http://localhost:8080/api/projects | jq
```

### Create a user

```bash
curl -s -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{"name":"Jane Doe","email":"jane@example.com","role":"DEVELOPER"}' | jq
```

### Create a task

```bash
curl -s -X POST http://localhost:8080/api/tasks \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Fix login bug",
    "projectId": 1,
    "assigneeId": 1,
    "priority": "HIGH",
    "status": "TODO",
    "dueDate": "2025-12-31"
  }' | jq
```

### List tasks filtered by project and status

```bash
curl -s "http://localhost:8080/api/tasks?projectId=1&status=TODO" | jq
```

### Update task status to IN_PROGRESS

```bash
curl -s -X PUT http://localhost:8080/api/tasks/1 \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Fix login bug",
    "projectId": 1,
    "assigneeId": 1,
    "priority": "HIGH",
    "status": "IN_PROGRESS"
  }' | jq
```

### Get all tasks for a project

```bash
curl -s http://localhost:8080/api/projects/1/tasks | jq
```

### Delete a task

```bash
curl -s -X DELETE http://localhost:8080/api/tasks/1
```

---

## Error Responses

All errors return a structured JSON body:

```json
{
  "status": 404,
  "error": "Not Found",
  "message": "Task not found with id: 99",
  "timestamp": "2025-06-01T10:00:00"
}
```

Validation errors additionally include a `fieldErrors` map:

```json
{
  "status": 400,
  "error": "Validation Failed",
  "message": "One or more fields have invalid values",
  "timestamp": "2025-06-01T10:00:00",
  "fieldErrors": {
    "email": "Must be a valid email address",
    "name": "Name is required"
  }
}
```

---

## Project Structure

```
src/
├── main/java/com/tasktracker/
│   ├── config/          # AppProperties, OpenApiConfig
│   ├── controller/      # REST controllers
│   ├── dto/
│   │   ├── request/     # Validated request DTOs
│   │   └── response/    # Response DTOs
│   ├── entity/          # JPA entities
│   ├── enums/           # TaskStatus, TaskPriority
│   ├── exception/       # Custom exceptions + GlobalExceptionHandler
│   ├── repository/      # Spring Data JPA repositories
│   └── service/
│       └── impl/        # Service implementations
└── test/java/com/tasktracker/service/
    ├── ProjectServiceTest.java
    ├── UserServiceTest.java
    └── TaskServiceTest.java
openapi.yaml             # OpenAPI 3.0 specification
```
