# Screenshots

Real screenshots of the four applications running on our machine (JVM mode).

| File | Shows |
|---|---|
| `spring-boot-startup.png` | `./mvnw spring-boot:run` – Tomcat on port 8081, "Started TasksApplication in … seconds" |
| `spring-boot-contract-test.png` | `bash tests/contract-test.sh http://localhost:8081` – 16 passed |
| `quarkus-startup.png` | `./mvnw quarkus:dev` – "started in …s", "Listening on: http://localhost:8082" |
| `quarkus-contract-test.png` | contract test against port 8082 |
| `micronaut-startup.png` | `./mvnw mn:run` – "Startup completed in …ms", "Server Running: http://localhost:8083" |
| `micronaut-contract-test.png` | contract test against port 8083 |
| `javalin-startup.png` | `./mvnw compile exec:java` – "Listening on http://localhost:8084/", "Javalin started in …ms" |
| `javalin-contract-test.png` | contract test against port 8084 |
| `contract-test-all.png` | `bash tests/contract-test-all.sh` – all four implementations pass |
