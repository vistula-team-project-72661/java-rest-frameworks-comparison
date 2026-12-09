package com.vistula.tasks;

import java.util.Map;

import io.javalin.http.Context;

/**
 * Handlers are ordinary methods that receive a Context (request + response).
 * Nothing is "magic": parsing, validation and status codes are explicit code.
 */
public class TaskController {

    private final TaskRepository repository;

    public TaskController(TaskRepository repository) {
        this.repository = repository;
    }

    // GET /api/tasks and GET /api/tasks?completed=false
    public void list(Context ctx) {
        String completedParam = ctx.queryParam("completed");
        Boolean completed = completedParam == null ? null : Boolean.parseBoolean(completedParam);
        ctx.json(repository.findAll(completed));
    }

    // GET /api/tasks/{id} -> 200 or 404
    public void getById(Context ctx) {
        Long id = parseId(ctx);
        if (id == null) {
            return;
        }
        repository.findById(id).ifPresentOrElse(
                ctx::json,
                () -> notFound(ctx, id));
    }

    // POST /api/tasks -> 201, or 400
    public void create(Context ctx) {
        TaskRequest request = readValidBody(ctx);
        if (request == null) {
            return;
        }
        Task task = repository.create(request);
        ctx.status(201)
                .header("Location", "/api/tasks/" + task.id())
                .json(task);
    }

    // PUT /api/tasks/{id} -> 200, 400 or 404
    public void update(Context ctx) {
        Long id = parseId(ctx);
        if (id == null) {
            return;
        }
        TaskRequest request = readValidBody(ctx);
        if (request == null) {
            return;
        }
        repository.update(id, request).ifPresentOrElse(
                ctx::json,
                () -> notFound(ctx, id));
    }

    // DELETE /api/tasks/{id} -> 204 or 404
    public void delete(Context ctx) {
        Long id = parseId(ctx);
        if (id == null) {
            return;
        }
        if (repository.delete(id)) {
            ctx.status(204);
        } else {
            notFound(ctx, id);
        }
    }

    /** Reads the JSON body and validates it; sends 400 and returns null on error. */
    private TaskRequest readValidBody(Context ctx) {
        TaskRequest request;
        try {
            request = ctx.bodyAsClass(TaskRequest.class);
        } catch (Exception e) {
            error(ctx, 400, "Request body is missing or is not valid JSON");
            return null;
        }
        if (request == null) {
            error(ctx, 400, "Request body is missing or is not valid JSON");
            return null;
        }
        String problem = request.validate();
        if (problem != null) {
            error(ctx, 400, problem);
            return null;
        }
        return request;
    }

    /** Converts {id} from the URL to a number; sends 400 and returns null on error. */
    private Long parseId(Context ctx) {
        try {
            return Long.parseLong(ctx.pathParam("id"));
        } catch (NumberFormatException e) {
            error(ctx, 400, "Invalid value for parameter 'id'");
            return null;
        }
    }

    private void notFound(Context ctx, Long id) {
        error(ctx, 404, "Task with id " + id + " not found");
    }

    private void error(Context ctx, int status, String message) {
        ctx.status(status).json(Map.of("error", message));
    }
}
