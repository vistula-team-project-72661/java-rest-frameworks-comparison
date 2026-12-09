package com.vistula.tasks;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import jakarta.enterprise.context.ApplicationScoped;

/**
 * In-memory storage (no database). @ApplicationScoped is a CDI annotation:
 * Quarkus creates one instance for the whole application.
 */
@ApplicationScoped
public class TaskRepository {

    private final Map<Long, Task> tasks = new ConcurrentHashMap<>();
    private final AtomicLong nextId = new AtomicLong(1);

    public TaskRepository() {
        // the same sample data in all four projects
        create(new TaskRequest("Learn REST basics", "HTTP methods, status codes and JSON", true));
        create(new TaskRequest("Compare Java frameworks", "Spring Boot, Quarkus, Micronaut, Javalin", false));
        create(new TaskRequest("Record the presentation", null, false));
    }

    public List<Task> findAll(Boolean completed) {
        return tasks.values().stream()
                .filter(task -> completed == null || task.completed() == completed)
                .sorted(Comparator.comparing(Task::id))
                .toList();
    }

    public Optional<Task> findById(Long id) {
        return Optional.ofNullable(tasks.get(id));
    }

    public Task create(TaskRequest request) {
        long id = nextId.getAndIncrement();
        Task task = toTask(id, request);
        tasks.put(id, task);
        return task;
    }

    public Optional<Task> update(Long id, TaskRequest request) {
        if (!tasks.containsKey(id)) {
            return Optional.empty();
        }
        Task task = toTask(id, request);
        tasks.put(id, task);
        return Optional.of(task);
    }

    public boolean delete(Long id) {
        return tasks.remove(id) != null;
    }

    private Task toTask(long id, TaskRequest request) {
        boolean completed = request.completed() != null && request.completed();
        return new Task(id, request.title().trim(), request.description(), completed);
    }
}
