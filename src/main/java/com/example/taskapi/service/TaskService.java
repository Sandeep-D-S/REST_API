package com.example.taskapi.service;

import com.example.taskapi.model.Task;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class TaskService {

    private final List<Task> tasks = new ArrayList<>();
    private final AtomicLong idCounter = new AtomicLong(1);

    public TaskService() {
        // Seed some demo tasks on startup
        tasks.add(new Task(idCounter.getAndIncrement(), "Buy groceries", "Milk, eggs, bread", false));
        tasks.add(new Task(idCounter.getAndIncrement(), "Write report", "Q2 financial summary", false));
        tasks.add(new Task(idCounter.getAndIncrement(), "Call dentist", "Schedule appointment", true));
    }

    public List<Task> getAllTasks() {
        return new ArrayList<>(tasks);
    }

    public Optional<Task> getTaskById(Long id) {
        return tasks.stream().filter(t -> t.getId().equals(id)).findFirst();
    }

    public Task createTask(Task task) {
        task.setId(idCounter.getAndIncrement());
        tasks.add(task);
        return task;
    }

    public Optional<Task> updateTask(Long id, Task updated) {
        return getTaskById(id).map(task -> {
            task.setTitle(updated.getTitle());
            task.setDescription(updated.getDescription());
            task.setCompleted(updated.isCompleted());
            return task;
        });
    }

    public boolean deleteTask(Long id) {
        return tasks.removeIf(t -> t.getId().equals(id));
    }
}
