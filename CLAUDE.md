# Project instructions

## Workflow and environment
- This is the Introduction to Microservices learning assignment. Implement only the current user-requested step; do not generate the entire solution in advance.
- Run Java services on the main system, not inside Docker. Run only the databases in Docker.
- Inspect existing files before editing. Keep changes small, explain decisions, and report actual verification results and blockers. Never claim tests passed without running them.

## Sources of truth
- Read `assignment/README.md` and `assignment/api-tests/api-response-specification.md` before implementing endpoints.
- The supplied Postman collection in `assignment/api-tests/` and API response specification define observable behavior. Preserve the collection and assignment files. Report conflicts between these sources instead of guessing.

## Build and infrastructure
- One Gradle multi-project repository: `resource-service` and `song-service`. Java only for application code; Groovy DSL is used solely for Gradle configuration as specified by the assignment.
- JDK 25, Gradle 9, Spring Boot 4.0.10. Use only release artifacts from Maven Central, including plugins. Do not add repositories.
- Install the official root wrapper using `install-wrapper.ps1` if missing. Commit the wrapper JAR, properties and both scripts. Never create per-service wrappers.
- Each service owns its PostgreSQL database. Preserve the supplied root `compose.yaml` (PostgreSQL 17 Alpine). Resource DB: localhost:5432/resource-db; song DB: localhost:5433/song-db. Local application ports: 8081 and 8082 respectively.
- Use Hibernate `ddl-auto=update`; no Flyway, Liquibase, SQL initialization scripts, or service Dockerfiles.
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
- Resource Service: POST /resources accepts raw audio/mpeg bytes, persists MP3 data, extracts metadata using a suitable library (e.g. Apache Tika), and calls Song Service. Preserve extracted tags except duration conversion to mm:ss. GET /resources/{id} returns binary audio. DELETE /resources?id=... deletes existing resources and triggers deletion of matching metadata.
- Song Service: POST /songs creates metadata using the provided resource ID (not a generated song ID); do not call Resource Service to validate existence. GET /songs/{id} reads metadata; DELETE /songs?id=... deletes existing records. Duplicate metadata ID returns 409.
- Validate positive integer IDs, CSV syntax and maximum length of 200 characters, required metadata fields, name/artist/album lengths 1-100, duration mm:ss and year 1900-2099. Follow exact API specification for messages, status codes, and edge cases. Missing records on deletion are ignored. Successful operations return 200 as specified.
- Keep controllers thin, use request/response DTOs and typed ResponseEntity, keep business logic and parsing outside controllers, and handle errors with @RestControllerAdvice. Never expose raw entities or internal exception details. No extra API prefixes.
- Review failure handling between resource persistence and song creation/deletion against the API contract before deciding on transaction or compensation behavior. Do not introduce messaging, discovery, gateways, or other unrequested infrastructure.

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
- Start the databases before `gradlew test`. Context tests and the JPA slice test run against the real PostgreSQL instances (`@AutoConfigureTestDatabase(replace = Replace.NONE)`); do not substitute H2 or Testcontainers to make tests pass without them.
- Run the tests and report the actual results; never claim tests passed without running them.
