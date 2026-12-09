package com.vistula.tasks;

import java.net.URI;
import java.util.List;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Spring MVC controller. Annotations map HTTP requests to methods;
 * return values are converted to JSON by Jackson.
 */
@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskRepository repository;

    // constructor injection: Spring passes the TaskRepository bean
    public TaskController(TaskRepository repository) {
        this.repository = repository;
    }

    // GET /api/tasks and GET /api/tasks?completed=false
    @GetMapping
    public List<Task> list(@RequestParam(required = false) Boolean completed) {
        return repository.findAll(completed);
    }

    // GET /api/tasks/{id} -> 200 or 404
    @GetMapping("/{id}")
    public Task getById(@PathVariable Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(id));
    }

    // POST /api/tasks -> 201 Created (or 400 from the validation handler)
    @PostMapping
    public ResponseEntity<Task> create(@Valid @RequestBody TaskRequest request) {
        Task task = repository.create(request);
        return ResponseEntity.created(URI.create("/api/tasks/" + task.id())).body(task);
    }

    // PUT /api/tasks/{id} -> 200, 400 or 404
    @PutMapping("/{id}")
    public Task update(@PathVariable Long id, @Valid @RequestBody TaskRequest request) {
        return repository.update(id, request)
                .orElseThrow(() -> new TaskNotFoundException(id));
    }

    // DELETE /api/tasks/{id} -> 204 or 404
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!repository.delete(id)) {
            throw new TaskNotFoundException(id);
        }
        return ResponseEntity.noContent().build();
    }
}
