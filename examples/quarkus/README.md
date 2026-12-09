# Task API - Quarkus 3.40.2

Part of the A04 presentation *Java REST Frameworks Compared*. Same API contract as the other three projects (see the top-level README).

## Prerequisites
- JDK 21 or newer (`java -version`)
- No Maven installation needed: the Maven Wrapper (`mvnw`) downloads it.

## Run
```bash
cd examples/quarkus
./mvnw quarkus:dev
```
If you get `permission denied`, use `sh mvnw ...` instead of `./mvnw ...`.

The API starts on **http://localhost:8082/api/tasks**. Stop it with `Ctrl+C`.

Build a runnable jar: `./mvnw package && java -jar target/quarkus-app/quarkus-run.jar`

## Try it
```bash
curl http://localhost:8082/api/tasks
curl -i -X POST http://localhost:8082/api/tasks -H "Content-Type: application/json" -d '{"title":"New task"}'
bash ../../tests/contract-test.sh http://localhost:8082
```

## How it works
Jakarta REST (JAX-RS) resource with `Response`, CDI (ArC) injection, Hibernate Validator with `@Valid`, `@ServerExceptionMapper` for errors. Dev mode reloads code on every request after a change.

- `src/main/java/com/vistula/tasks/TaskResource.java` - REST endpoints (JAX-RS)
- `src/main/java/com/vistula/tasks/TaskRequest.java` - request body + validation annotations
- `src/main/java/com/vistula/tasks/TaskRepository.java` - in-memory storage (`@ApplicationScoped` bean)
- `src/main/java/com/vistula/tasks/ApiErrorMappers.java` - validation errors to `{"error": ...}`
- `src/main/java/com/vistula/tasks/Task.java` - response record

Storage is in memory (`ConcurrentHashMap`), so data resets on every restart. Three sample tasks are created at startup.
