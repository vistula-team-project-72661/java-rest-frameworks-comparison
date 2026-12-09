# Java REST Frameworks Compared: Spring Boot, Quarkus, Micronaut and Javalin

**Topic A04** · Team Project – IT · Vistula University · advanced track (120-minute presentation)

The same small **Task API** is implemented four times – with Spring Boot, Quarkus, Micronaut and Javalin – and one shared contract test checks that all four behave identically. The presentation explains the theory, walks through the code of each framework and compares them.

## Authors and contributions

| Student ID | GitHub | Contribution |
|---|---|---|
| **72661** (Artem Martynov) | `vistula-team-project-72661` | Introduction and REST basics; Spring Boot and Quarkus implementations and presentation parts; shared contract test scripts |
| **71604** (Yan Ahafonov) | `vistula-team-project-71604` | Micronaut and Javalin implementations and presentation parts; comparison and measurements; summary and decision guide |

Both team members ran all four projects, reviewed each other's code and checked the contract tests. See the Git history and pull requests for details.

## Links

- GitHub repository: https://github.com/vistula-team-project-72661/java-rest-frameworks-comparison
- YouTube recording: _add the YouTube link after upload_
- PowerPoint: [presentation.pptx](presentation.pptx) (editable, with full speaker notes)
- PDF copy: [presentation.pdf](presentation.pdf)

## Learning objectives

After the presentation you should be able to:

1. Explain REST basics: resources, HTTP methods, status codes and JSON in a CRUD API.
2. Read and recognise controller/resource/handler code in Spring Boot, Quarkus, Micronaut and Javalin.
3. Explain the different programming models: runtime reflection (Spring Boot), build-time augmentation (Quarkus), compile-time annotation processing (Micronaut) and explicit wiring (Javalin).
4. Choose a framework for a project and justify the choice.

## Contents and timestamps

- 00:00 Introduction, agenda, objectives, team (72661)
- 06:59 Part 1 – REST basics, shared contract, contract test (72661)
- 23:23 Part 2 – Spring Boot (72661)
- 48:04 Part 3 – Quarkus (72661)
- 1:12:24 Part 4 – Micronaut (71604)
- 1:34:39 Part 5 – Javalin (71604)
- 1:52:54 Part 6 – Comparison: models, code size, startup, mistakes, decision guide (71604)
- 2:08:14 Part 7 – Summary, limitations, references (71604)
- 2:13:04 Closing

## Application overview

All four projects implement the **same API contract** with in-memory storage (`ConcurrentHashMap` + `AtomicLong`) and the same three sample tasks. No database, frontend or deployment is required for this topic.

| Project | Framework / version | Port | Run command |
|---|---|---|---|
| [`examples/spring-boot`](examples/spring-boot) | Spring Boot 4.1.1 | 8081 | `./mvnw spring-boot:run` |
| [`examples/quarkus`](examples/quarkus) | Quarkus 3.40.2 | 8082 | `./mvnw quarkus:dev` |
| [`examples/micronaut`](examples/micronaut) | Micronaut 4.10.23 | 8083 | `./mvnw mn:run` |
| [`examples/javalin`](examples/javalin) | Javalin 6.7.0 | 8084 | `./mvnw compile exec:java` |

Design decisions:

- **Same contract, different idioms**: each project is written in the typical style of its framework (Spring MVC annotations, Jakarta REST resources, Micronaut controllers with compile-time code generation, Javalin handlers).
- **Shared error format** `{"error": "..."}`: every framework has its own default error body, so each project contains a small error handler (`@RestControllerAdvice`, `@ServerExceptionMapper`, `@Error`, explicit `ctx.status(...)`).
- **Black-box contract test** in bash + curl, so the verification cannot favour any framework.

```mermaid
flowchart TD
    T[Common REST contract<br/>Same requests and expected responses]
    T --> S[Spring Boot :8081]
    T --> Q[Quarkus :8082]
    T --> M[Micronaut :8083]
    T --> J[Javalin :8084]
    S --> V[tests/contract-test.sh]
    Q --> V
    M --> V
    J --> V
```

## Prerequisites and setup

- **JDK 21 or newer** (projects are compiled for Java 21; tested on macOS with JDK 25). Check with `java -version`.
- No Maven installation needed: every project contains the Maven Wrapper (`mvnw`), which downloads Maven 3.10.0 on first use.
- `bash` and `curl` for the contract tests (preinstalled on macOS and Linux; on Windows use Git Bash or WSL).
- Internet access on the first build (Maven downloads dependencies).

Run each project in its own terminal (they use different ports, so all four can run at once):

```bash
cd examples/spring-boot && ./mvnw spring-boot:run      # http://localhost:8081
cd examples/quarkus     && ./mvnw quarkus:dev          # http://localhost:8082
cd examples/micronaut   && ./mvnw mn:run               # http://localhost:8083
cd examples/javalin     && ./mvnw compile exec:java    # http://localhost:8084
```

If `./mvnw` gives `permission denied` (for example after downloading the files from GitHub), run `sh mvnw ...` instead or `chmod +x mvnw`.

Expected output: each application logs that it started and listens on its port; `curl http://localhost:<port>/api/tasks` returns the three sample tasks.

## API

| Request | Success | Errors | Notes |
|---|---|---|---|
| `GET /api/tasks` | 200 + list | – | optional `?completed=true\|false` |
| `GET /api/tasks/{id}` | 200 + task | 404 | |
| `POST /api/tasks` | 201 + task | 400 | `Location: /api/tasks/{id}` |
| `PUT /api/tasks/{id}` | 200 + task | 400, 404 | replaces title, description, completed |
| `DELETE /api/tasks/{id}` | 204 | 404 | |

Validation: `title` required (not blank), max 100 characters; `description` optional, max 500 characters. Errors: `{"error": "message"}`.

Example requests (change the port to test another framework):

```bash
curl http://localhost:8081/api/tasks
curl "http://localhost:8081/api/tasks?completed=false"
curl -i -X POST http://localhost:8081/api/tasks \
  -H "Content-Type: application/json" \
  -d '{"title":"Prepare slides","description":"A04 presentation","completed":false}'
curl -i -X PUT http://localhost:8081/api/tasks/2 \
  -H "Content-Type: application/json" \
  -d '{"title":"Compare Java frameworks","completed":true}'
curl -i -X DELETE http://localhost:8081/api/tasks/3
curl -i http://localhost:8081/api/tasks/999                                  # 404
curl -i -X POST http://localhost:8081/api/tasks -H "Content-Type: application/json" -d '{"title":""}'   # 400
```

The same requests for IntelliJ IDEA's HTTP client are in [`tests/requests.http`](tests/requests.http).

## Verification

Shared contract test (16 checks: list, filter, create + Location header, read, three validation errors, update, invalid update, 404 update, delete, 404 after delete):

```bash
bash tests/contract-test.sh http://localhost:8081    # one implementation
bash tests/contract-test-all.sh                      # all four (start them first)
```

Screenshots of the four applications running and of the contract test results are in [`doc/screenshots`](doc/screenshots).

Measured startup (values from each framework's own log line, our laptop, JVM mode – observations, not a benchmark): Spring Boot 0.597 s · Quarkus 1.223 s (dev mode) · Micronaut 286 ms · Javalin 55 ms (MacBook Air, JDK 25). Each number covers something different – see the "Startup as reported by each framework" slide.

## Limitations

Tiny in-memory application; startup values from one machine and few runs; JVM mode only (no native images); memory, throughput and build time not measured; line counts depend on our coding style. See the "Limitations" slide.

## References

- Spring Boot reference documentation – https://docs.spring.io/spring-boot/
- Spring Framework, Web MVC – https://docs.spring.io/spring-framework/reference/web/webmvc.html
- Quarkus guides – https://quarkus.io/guides/
- Micronaut documentation – https://docs.micronaut.io/
- Micronaut Serialization – https://micronaut-projects.github.io/micronaut-serialization/latest/guide/
- Javalin documentation – https://javalin.io/documentation
- Jakarta EE specifications (Validation, REST, CDI) – https://jakarta.ee/specifications/
- RFC 9110: HTTP Semantics – https://www.rfc-editor.org/rfc/rfc9110
- Quarkus quickstarts (pom reference) – https://github.com/quarkusio/quarkus-quickstarts

Slides, narration script and code were prepared with the help of AI tools; all code was run and verified by the team, and the narration uses AI-generated voices (allowed by the assignment rules).
