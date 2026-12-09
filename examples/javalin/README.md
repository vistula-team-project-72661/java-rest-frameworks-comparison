# Task API - Javalin 6.7.0

Part of the A04 presentation *Java REST Frameworks Compared*. Same API contract as the other three projects (see the top-level README).

## Prerequisites
- JDK 21 or newer (`java -version`)
- No Maven installation needed: the Maven Wrapper (`mvnw`) downloads it.

## Run
```bash
cd examples/javalin
./mvnw compile exec:java
```
If you get `permission denied`, use `sh mvnw ...` instead of `./mvnw ...`.

The API starts on **http://localhost:8084/api/tasks**. Stop it with `Ctrl+C`.

Packaging: `./mvnw package` builds a plain jar; a runnable fat jar would need the Maven Shade plugin (not configured, see the presentation).

## Try it
```bash
curl http://localhost:8084/api/tasks
curl -i -X POST http://localhost:8084/api/tasks -H "Content-Type: application/json" -d '{"title":"New task"}'
bash ../../tests/contract-test.sh http://localhost:8084
```

## How it works
A library, not a container: routes are registered with lambdas / method references, objects are created with `new`, validation and errors are plain Java code.

- `src/main/java/com/vistula/tasks/App.java` - creates objects, registers routes, starts Jetty
- `src/main/java/com/vistula/tasks/TaskController.java` - handlers using `Context`, validation and errors
- `src/main/java/com/vistula/tasks/TaskRequest.java` - request body + `validate()`
- `src/main/java/com/vistula/tasks/TaskRepository.java` - in-memory storage (plain class)
- `src/main/java/com/vistula/tasks/Task.java` - response record

Storage is in memory (`ConcurrentHashMap`), so data resets on every restart. Three sample tasks are created at startup.
