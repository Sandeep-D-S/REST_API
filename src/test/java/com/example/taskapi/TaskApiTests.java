package com.example.taskapi;

import com.example.taskapi.config.JwtUtil;
import com.example.taskapi.controller.AuthController;
import com.example.taskapi.controller.TaskController;
import com.example.taskapi.model.LoginRequest;
import com.example.taskapi.model.LoginResponse;
import com.example.taskapi.model.Task;
import com.example.taskapi.service.TaskService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TaskApiTests {

    private TaskService taskService;
    private TaskController taskController;
    private AuthController authController;
    private JwtUtil jwtUtil;

    @BeforeEach
    void setUp() {
        taskService = new TaskService();    // seeds 3 demo tasks
        taskController = new TaskController(taskService);
        jwtUtil = new JwtUtil();
        authController = new AuthController(jwtUtil);
    }

    // ──────────────────────────────────────────────
    // Auth Tests
    // ──────────────────────────────────────────────

    @Test
    @DisplayName("Login with valid credentials returns 200 and a JWT token")
    void loginSuccess() {
        LoginRequest req = new LoginRequest();
        req.setUsername("admin");
        req.setPassword("password123");

        ResponseEntity<?> response = authController.login(req);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertInstanceOf(LoginResponse.class, response.getBody());

        LoginResponse body = (LoginResponse) response.getBody();
        assertNotNull(body.getToken());
        assertFalse(body.getToken().isBlank());
        assertEquals("admin", body.getUsername());
    }

    @Test
    @DisplayName("Login with invalid password returns 401 Unauthorized")
    void loginFailure() {
        LoginRequest req = new LoginRequest();
        req.setUsername("admin");
        req.setPassword("wrongpassword");

        ResponseEntity<?> response = authController.login(req);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
    }

    @Test
    @DisplayName("Login with unknown username returns 401 Unauthorized")
    void loginUnknownUser() {
        LoginRequest req = new LoginRequest();
        req.setUsername("hacker");
        req.setPassword("anything");

        ResponseEntity<?> response = authController.login(req);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
    }

    // ──────────────────────────────────────────────
    // JWT Utility Tests
    // ──────────────────────────────────────────────

    @Test
    @DisplayName("JWT token generated is valid and contains correct username")
    void jwtGenerateAndValidate() {
        String token = jwtUtil.generateToken("testuser");

        assertTrue(jwtUtil.isTokenValid(token));
        assertEquals("testuser", jwtUtil.extractUsername(token));
    }

    @Test
    @DisplayName("Tampered JWT token is rejected as invalid")
    void jwtTamperedTokenIsInvalid() {
        String token = jwtUtil.generateToken("testuser");
        String tampered = token + "tampered";

        assertFalse(jwtUtil.isTokenValid(tampered));
    }

    // ──────────────────────────────────────────────
    // Task CRUD Tests
    // ──────────────────────────────────────────────

    @Test
    @DisplayName("GET /api/tasks returns seeded tasks")
    void getAllTasksReturnsSeedData() {
        ResponseEntity<List<Task>> response = taskController.getAllTasks();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(3, response.getBody().size());
    }

    @Test
    @DisplayName("POST /api/tasks creates a new task and returns 201")
    void createTask() {
        Task newTask = new Task();
        newTask.setTitle("Test Task");
        newTask.setDescription("For unit testing");
        newTask.setCompleted(false);

        ResponseEntity<Task> response = taskController.createTask(newTask);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertNotNull(response.getBody().getId());
        assertEquals("Test Task", response.getBody().getTitle());
    }

    @Test
    @DisplayName("GET /api/tasks/{id} returns correct task")
    void getTaskById() {
        ResponseEntity<?> response = taskController.getTaskById(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertInstanceOf(Task.class, response.getBody());

        Task task = (Task) response.getBody();
        assertEquals(1L, task.getId());
    }

    @Test
    @DisplayName("GET /api/tasks/{id} returns 404 for nonexistent id")
    void getTaskByIdNotFound() {
        ResponseEntity<?> response = taskController.getTaskById(999L);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    @DisplayName("DELETE /api/tasks/{id} removes the task successfully")
    void deleteTask() {
        ResponseEntity<?> deleteResponse = taskController.deleteTask(1L);
        assertEquals(HttpStatus.OK, deleteResponse.getStatusCode());

        // Verify it's actually gone
        ResponseEntity<?> getResponse = taskController.getTaskById(1L);
        assertEquals(HttpStatus.NOT_FOUND, getResponse.getStatusCode());
    }

    @Test
    @DisplayName("PUT /api/tasks/{id} updates task fields correctly")
    void updateTask() {
        Task update = new Task();
        update.setTitle("Updated Title");
        update.setDescription("Updated Description");
        update.setCompleted(true);

        ResponseEntity<?> response = taskController.updateTask(1L, update);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        Task updated = (Task) response.getBody();
        assertEquals("Updated Title", updated.getTitle());
        assertTrue(updated.isCompleted());
    }
}
