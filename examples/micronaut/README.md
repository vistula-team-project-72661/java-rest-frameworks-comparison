# Task API - Micronaut 4.10.23

Part of the A04 presentation *Java REST Frameworks Compared*. Same API contract as the other three projects (see the top-level README).

## Prerequisites
- JDK 21 or newer (`java -version`)
- No Maven installation needed: the Maven Wrapper (`mvnw`) downloads it.

## Run
```bash
cd examples/micronaut
./mvnw mn:run
```
If you get `permission denied`, use `sh mvnw ...` instead of `./mvnw ...`.

The API starts on **http://localhost:8083/api/tasks**. Stop it with `Ctrl+C`.

Build a runnable jar: `./mvnw package && java -jar target/tasks-micronaut-1.0.0.jar`

## Try it
```bash
curl http://localhost:8083/api/tasks
curl -i -X POST http://localhost:8083/api/tasks -H "Content-Type: application/json" -d '{"title":"New task"}'
bash ../../tests/contract-test.sh http://localhost:8083
```

## How it works
Annotation processors generate routing, dependency injection, JSON (Micronaut Serialization) and validation code at compile time. Local `@Error` handler for validation errors.

- `src/main/java/com/vistula/tasks/Application.java` - entry point
- `src/main/java/com/vistula/tasks/TaskController.java` - REST endpoints + `@Error` handler
- `src/main/java/com/vistula/tasks/TaskRequest.java` - request body (`@Serdeable`, `@Introspected`, validation)
- `src/main/java/com/vistula/tasks/TaskRepository.java` - in-memory storage (`@Singleton`)
- `src/main/java/com/vistula/tasks/Task.java` - response record (`@Serdeable`)

Storage is in memory (`ConcurrentHashMap`), so data resets on every restart. Three sample tasks are created at startup.
