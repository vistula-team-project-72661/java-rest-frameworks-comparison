package com.vistula.tasks;

import io.javalin.Javalin;

/**
 * Entry point. Everything is wired by hand: create the objects,
 * register the routes, start the server. No annotations, no scanning.
 */
public class App {

    public static void main(String[] args) {
        TaskRepository repository = new TaskRepository();
        TaskController controller = new TaskController(repository);

        Javalin app = Javalin.create();

        app.get("/api/tasks", controller::list);
        app.get("/api/tasks/{id}", controller::getById);
        app.post("/api/tasks", controller::create);
        app.put("/api/tasks/{id}", controller::update);
        app.delete("/api/tasks/{id}", controller::delete);

        app.start(8084);
    }
}
