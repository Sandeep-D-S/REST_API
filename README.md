# Task Management API

A secure REST API built with **Java 17** and **Spring Boot 3**. It implements stateless JWT authentication, in-memory CRUD operations for task management, and includes a full Dockerization and CI/CD workflow via GitHub Actions.

---

## Quickstart

### Prerequisites

- [Docker](https://www.docker.com/products/docker-desktop) & Docker Compose
- Java 17 (if running from source)
- Maven 3.9+ (if running from source)

### Run with Docker (Recommended)

The fastest way to spin up the API is using the included Docker Compose configuration.

```bash
docker-compose up --build
```

The API will be available at **http://localhost:8080**.

### Run from Source

To compile and run the application locally without Docker:

```bash
mvn clean package
java -jar target/task-api-0.0.1-SNAPSHOT.jar
```

---

## Authentication

The API uses **JSON Web Tokens (JWT)** for route protection. You must obtain a token by authenticating against the `/api/auth/login` endpoint before accessing the Task routes.
     
**Demo Credentials:**

| Username | Password    |
|----------|-------------|
| admin    | password123 |
| user     | secret      |

**Requesting a Token:**

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin", "password":"password123"}'
```

Pass the returned token in the `Authorization` header for subsequent requests:

```
Authorization: Bearer <your_jwt_token>
```

---

## API Reference

### Public Routes

| Method | Endpoint        | Description                                      |
|--------|-----------------|--------------------------------------------------|
| GET    | `/api/health`   | Returns the health status and uptime of the service. |
| POST   | `/api/auth/login` | Authenticates a user and returns a JWT token.  |

### Protected Routes (Requires JWT)

| Method | Endpoint          | Description                          |
|--------|-------------------|--------------------------------------|
| GET    | `/api/tasks`      | Retrieves all tasks.                 |
| GET    | `/api/tasks/{id}` | Retrieves a specific task by its ID. |
| POST   | `/api/tasks`      | Creates a new task.                  |
| PUT    | `/api/tasks/{id}` | Updates an existing task.            |
| DELETE | `/api/tasks/{id}` | Deletes a task from the system.      |

**Example Task Creation Payload:**

```json
{
  "title": "Review PR",
  "description": "Review the dependency update pull request",
  "completed": false
}
```

---

## Testing

The project includes a suite of unit and integration tests covering security configuration, JWT validation, and controller logic.

To execute the test suite:

```bash
mvn test
```

---

## CI/CD Pipeline

This project includes a GitHub Actions workflow (`.github/workflows/ci.yml`). On every push to the `main` branch, the pipeline will:

1. Set up the Java 17 environment.
2. Build the project and execute all Maven tests.
3. Build the multi-stage Docker image.
4. Push the image to Docker Hub.

> **Note for Forking/Cloning:** To enable the Docker Hub push step in your own repository, you must configure the following Repository Secrets in GitHub:
> - `DOCKERHUB_USERNAME`
> - `DOCKERHUB_TOKEN`

---

## Project Structure

```
src/main/java/com/example/taskapi/
├── config/         # SecurityFilterChain and JWT utility classes
├── controller/     # REST endpoint definitions
├── filter/         # OncePerRequestFilter for JWT interception
├── model/          # POJOs for Tasks and Auth payloads
└── service/        # Business logic and in-memory data store
```
