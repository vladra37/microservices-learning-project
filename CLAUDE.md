# Project instructions

## Workflow and environment
- This is the Introduction to Microservices learning assignment. Implement only the current user-requested step; do not generate the entire solution in advance.
- Two supported run modes: (a) local development — start only the databases in Docker (`docker compose up -d resource-db song-db`), run Eureka Server, Resource Service, Song Service, and API Gateway as local JVM processes; (b) full Docker Compose — run all services and databases in containers (`docker compose up -d --build --scale song-service=2`).
- Inspect existing files before editing. Keep changes small, explain decisions, and report actual verification results and blockers. Never claim tests passed without running them.

## Build and infrastructure
- One Gradle multi-project repository: `resource-service`, `song-service`, `eureka-server`, and `api-gateway`. Java only for application code; Groovy DSL is used solely for Gradle configuration.
- JDK 25, Gradle 9, Spring Boot 4.0.10. Use only release artifacts from Maven Central, including plugins. Do not add repositories.
- Install the official root wrapper using `install-wrapper.ps1` if missing. Commit the wrapper JAR, properties and both scripts. Never create per-service wrappers.
- Each business service owns its PostgreSQL database. Preserve the supplied root `compose.yaml` (PostgreSQL 17 Alpine). Resource DB: localhost:5432/resource-db; song DB: localhost:5433/song-db. Local application ports: resource-service 8081, song-service 8082, eureka-server 8761, api-gateway 8080. In Docker Compose, only Eureka (8761) and API Gateway (8080) are exposed on host ports; Resource Service and Song Service are internal.
- Use Hibernate `ddl-auto=none`; no Flyway or Liquibase. Schema DDL is in `init-scripts/resource-db/init.sql` and `init-scripts/song-db/init.sql`, which PostgreSQL runs on first container creation. Service Dockerfiles exist in each module root (multistage, Alpine-based); do not add or modify them unless asked.
- Both modules have a Spring Boot application class in `com.epam.microservices.<service>`; keep new code under that base package. The temporary bootJar/jar overrides have been removed and must not be reintroduced.
- Spring Boot 4 differs from Boot 3: the web starter is `spring-boot-starter-webmvc`, not `spring-boot-starter-web`.
- There is no `io.spring.dependency-management` plugin. Each module declares `implementation platform('org.springframework.boot:spring-boot-dependencies:4.0.10')` itself, so new dependencies stay version-less only if the BOM covers them.
- Slice-test annotations moved packages, for example `org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest` and `org.springframework.boot.jpa.test.autoconfigure.TestEntityManager`. `@DataJpaTest` also requires the `spring-boot-starter-data-jpa-test` dependency.
- Before concluding that a dependency is unavailable or incompatible, check its current artifact ID, official release notes, and Maven Central metadata.
- Check whether the dependency has been renamed, relocated, or replaced in newer versions.
- Do not rely solely on training knowledge when resolving dependency compatibility issues.
- 
## Architecture and API
- Keep services independent; do not introduce a shared database or direct cross-service repository access.
- Resource Service: POST /resources accepts raw audio/mpeg bytes, persists MP3 data, extracts metadata using a suitable library (e.g. Apache Tika), and calls Song Service (by logical name `http://song-service` resolved via Spring Cloud LoadBalancer from the Eureka registry). Preserve extracted tags except duration conversion to mm:ss. GET /resources/{id} returns binary audio. DELETE /resources?id=... deletes existing resources and triggers deletion of matching metadata.
- Song Service: POST /songs creates metadata using the provided resource ID (not a generated song ID); do not call Resource Service to validate existence. GET /songs/{id} reads metadata; DELETE /songs?id=... deletes existing records. Duplicate metadata ID returns 409.
- Validate positive integer IDs, CSV syntax and maximum length of 200 characters, required metadata fields, name/artist/album lengths 1-100, duration mm:ss and year 1900-2099. Follow exact API specification for messages, status codes, and edge cases. Missing records on deletion are ignored. Successful operations return 200 as specified.
- Keep controllers thin, use request/response DTOs and typed ResponseEntity, keep business logic and parsing outside controllers, and handle errors with @RestControllerAdvice. Never expose raw entities or internal exception details. No extra API prefixes.
- Eureka Server (`eureka-server` module) is the service registry; Resource Service, Song Service, and API Gateway register as Eureka clients. API Gateway (`api-gateway` module, Spring Cloud Gateway / WebFlux) is the single external entry point on port 8080: it routes `/resources/**` to Resource Service and `/songs/**` to Song Service via `lb://` URIs. Do not add or change routing rules or Eureka configuration unless asked.
- Review failure handling between resource persistence and song creation/deletion against the API contract before deciding on transaction or compensation behavior. Do not introduce messaging, event-driven patterns, shared databases, or other infrastructure not already present in the project.

## Git Workflow

- Never create Git commits unless explicitly requested by the user.
- Never stage changes (`git add`) unless explicitly requested.
- Never push changes to a remote repository without explicit permission.
- Never amend commits, rewrite history, or perform destructive Git operations without explicit permission.
- Completing a task, fixing bugs, or passing all tests does not constitute permission to commit.
- Leave all changes uncommitted for the user to review.
- Read-only Git commands (e.g., `git status`, `git diff`, `git log`) are allowed without permission.
- Permission granted for one Git operation does not imply permission for subsequent operations.
 
## Testing
- Automated tests are mandatory. Every implemented step must be covered by tests created as part of that step.
- `resource-service` and `song-service` have context tests and a JPA slice test that connect to real PostgreSQL instances (`@AutoConfigureTestDatabase(replace = Replace.NONE)`); start both databases before running `gradlew test`. Do not substitute H2 or Testcontainers. `eureka-server` and `api-gateway` do not use PostgreSQL.
- Run the tests and report the actual results; never claim tests passed without running them.
