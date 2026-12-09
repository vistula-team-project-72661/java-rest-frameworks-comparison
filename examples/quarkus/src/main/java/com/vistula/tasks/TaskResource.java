package com.vistula.tasks;

import java.net.URI;
import java.util.List;
import java.util.Map;

import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/**
 * Jakarta REST (JAX-RS) resource. The annotations are a standard API;
 * Quarkus REST implements it and processes them at build time.
 */
@Path("/api/tasks")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class TaskResource {

    @Inject
    TaskRepository repository;

    // GET /api/tasks and GET /api/tasks?completed=false
    @GET
    public List<Task> list(@QueryParam("completed") Boolean completed) {
        return repository.findAll(completed);
    }

    // GET /api/tasks/{id} -> 200 or 404
    @GET
    @Path("/{id}")
    public Response getById(@PathParam("id") Long id) {
        return repository.findById(id)
                .map(task -> Response.ok(task).build())
                .orElseGet(() -> notFound(id));
    }

    // POST /api/tasks -> 201 Created (or 400 from ApiErrorMappers)
    @POST
    public Response create(@Valid @NotNull(message = "request body is required") TaskRequest request) {
        Task task = repository.create(request);
        return Response.created(URI.create("/api/tasks/" + task.id())).entity(task).build();
    }

    // PUT /api/tasks/{id} -> 200, 400 or 404
    @PUT
    @Path("/{id}")
    public Response update(@PathParam("id") Long id,
                           @Valid @NotNull(message = "request body is required") TaskRequest request) {
        return repository.update(id, request)
                .map(task -> Response.ok(task).build())
                .orElseGet(() -> notFound(id));
    }

    // DELETE /api/tasks/{id} -> 204 or 404
    @DELETE
    @Path("/{id}")
    public Response delete(@PathParam("id") Long id) {
        if (!repository.delete(id)) {
            return notFound(id);
        }
        return Response.noContent().build();
    }

    private Response notFound(Long id) {
        return Response.status(Response.Status.NOT_FOUND)
                .entity(Map.of("error", "Task with id " + id + " not found"))
                .build();
    }
}
