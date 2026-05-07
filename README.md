# Task Management API — Spring Boot + JWT + Docker + CI/CD

A secure REST API built with **Java 17 + Spring Boot 3** implementing JWT authentication,
unit testing, Docker containerization, and a GitHub Actions CI/CD pipeline.

---

## 📁 Project Structure

```
task-api/
├── src/
│   ├── main/java/com/example/taskapi/
│   │   ├── TaskApiApplication.java        # Entry point
│   │   ├── config/
│   │   │   ├── JwtUtil.java               # JWT generation & validation
│   │   │   └── SecurityConfig.java        # Spring Security configuration
│   │   ├── controller/
│   │   │   ├── AuthController.java        # POST /api/auth/login  (public)
│   │   │   ├── TaskController.java        # CRUD /api/tasks       (protected)
│   │   │   └── HealthController.java      # GET  /api/health      (public)
│   │   ├── filter/
│   │   │   └── JwtAuthFilter.java         # Intercepts & validates JWT on each request
│   │   ├── model/
│   │   │   ├── Task.java
│   │   │   ├── LoginRequest.java
│   │   │   └── LoginResponse.java
│   │   └── service/
│   │       └── TaskService.java           # In-memory task store
│   └── test/java/com/example/taskapi/
│       └── TaskApiTests.java              # Unit tests
├── .github/workflows/ci.yml              # GitHub Actions CI/CD
├── Dockerfile                             # Multi-stage Docker build
├── docker-compose.yml                     # Local Docker deployment
└── pom.xml
```

---

## 🔗 API Endpoints

| Method | Endpoint             | Auth Required | Description          |
|--------|----------------------|---------------|----------------------|
| GET    | `/api/health`        | ❌ No          | Health check         |
| POST   | `/api/auth/login`    | ❌ No          | Login, returns JWT   |
| GET    | `/api/tasks`         | ✅ JWT         | Get all tasks        |
| POST   | `/api/tasks`         | ✅ JWT         | Create a new task    |
| GET    | `/api/tasks/{id}`    | ✅ JWT         | Get task by ID       |
| PUT    | `/api/tasks/{id}`    | ✅ JWT         | Update task          |
| DELETE | `/api/tasks/{id}`    | ✅ JWT         | Delete task          |

---

## 🚀 Running Locally

### Option 1 — Maven (requires Java 17)
```bash
mvn clean package
java -jar target/task-api-0.0.1-SNAPSHOT.jar
```

### Option 2 — Docker Compose (recommended)
```bash
docker-compose up --build
```
API is available at http://localhost:8080

---

## 🧪 Running Tests
```bash
mvn test
```

---

## 📬 Testing with Postman

### Step 1 — Health check (no auth)
```
GET http://localhost:8080/api/health
```

### Step 2 — Login to get token
```
POST http://localhost:8080/api/auth/login
Content-Type: application/json

{
  "username": "admin",
  "password": "password123"
}
```
Copy the `token` from the response.

### Step 3 — Use token to access protected route
```
GET http://localhost:8080/api/tasks
Authorization: Bearer <your-token-here>
```

### Step 4 — Create a task
```
POST http://localhost:8080/api/tasks
Authorization: Bearer <your-token-here>
Content-Type: application/json

{
  "title": "New Task",
  "description": "Created via Postman",
  "completed": false
}
```

---

## 🐳 Docker Hub Push Setup (CI/CD)

Add these secrets to your GitHub repository (Settings → Secrets):
- `DOCKERHUB_USERNAME` — your Docker Hub username
- `DOCKERHUB_TOKEN` — your Docker Hub access token

---

## 👤 Demo Users

| Username | Password    |
|----------|-------------|
| admin    | password123 |
| user     | secret      |
