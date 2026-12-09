# Task API - Spring Boot 4.1.1

Part of the A04 presentation *Java REST Frameworks Compared*. Same API contract as the other three projects (see the top-level README).

## Prerequisites
- JDK 21 or newer (`java -version`)
- No Maven installation needed: the Maven Wrapper (`mvnw`) downloads it.

## Run
```bash
cd examples/spring-boot
./mvnw spring-boot:run
```
If you get `permission denied`, use `sh mvnw ...` instead of `./mvnw ...`.

The API starts on **http://localhost:8081/api/tasks**. Stop it with `Ctrl+C`.

Build a runnable jar: `./mvnw package && java -jar target/tasks-spring-boot-1.0.0.jar`

## Try it
```bash
curl http://localhost:8081/api/tasks
curl -i -X POST http://localhost:8081/api/tasks -H "Content-Type: application/json" -d '{"title":"New task"}'
bash ../../tests/contract-test.sh http://localhost:8081
```

## How it works
Spring MVC annotations (`@RestController`), Spring IoC container, Jakarta Bean Validation with `@Valid`, global errors in `@RestControllerAdvice`.

- `src/main/java/com/vistula/tasks/TasksApplication.java` - entry point (`@SpringBootApplication`)
- `src/main/java/com/vistula/tasks/TaskController.java` - REST endpoints
- `src/main/java/com/vistula/tasks/TaskRequest.java` - request body + validation annotations
- `src/main/java/com/vistula/tasks/TaskRepository.java` - in-memory storage (`@Repository` bean)
- `src/main/java/com/vistula/tasks/ApiErrorHandler.java` - maps exceptions to `{"error": ...}`
- `src/main/java/com/vistula/tasks/TaskNotFoundException.java` - 404 signal
- `src/main/java/com/vistula/tasks/Task.java` - response record

Storage is in memory (`ConcurrentHashMap`), so data resets on every restart. Three sample tasks are created at startup.
