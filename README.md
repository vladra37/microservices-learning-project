# Introduction to Microservices

Resource Service, Song Service, Eureka Server, and API Gateway implement the Introduction to Microservices assignment. Resource Service accepts MP3 uploads, extracts ID3 metadata via Apache Tika, and stores both binary data and metadata (delegated to Song Service). Song Service manages song metadata with full CRUD support. A Eureka Server provides service registration and discovery; Resource Service uses Spring Cloud LoadBalancer to call Song Service by name. API Gateway (Spring Cloud Gateway, reactive/WebFlux) is the single external entry point on port 8080: it routes `/resources/**` to Resource Service and `/songs/**` to Song Service via Eureka discovery and Spring Cloud LoadBalancer.

## First setup (Windows PowerShell)

```powershell
java -version
powershell -NoProfile -ExecutionPolicy Bypass -File .\install-wrapper.ps1
.\gradlew.bat --version
.\gradlew.bat projects
.\gradlew.bat build
```

The official wrapper scripts and JAR could not be downloaded in the archive creation environment. The installer fetches the pinned official files and checks the JAR checksum. Commit all wrapper files after installation. No global Gradle installation is required. JDK 25 and internet access are required for initial setup.

All three modules produce executable jars. The databases must be running before `build`, because each module has a Spring context test that connects to its own database. See CLAUDE.md for implementation constraints.

## Option A: Full Docker Compose (all services in containers)

Runs every service and both databases as Docker containers. Use this for demos and integration testing.

**Start (with two Song Service instances for load balancing):**

```bash
docker compose down
docker compose up -d --build --scale song-service=2
```

**Verify containers are running:**

```bash
docker compose ps
```

Expected: `eureka-server`, `api-gateway`, `resource-db`, `resource-service`, `song-db`, and two `song-service` instances.

**Check Eureka registration:**

Open `http://localhost:8761` in a browser and confirm:
- One `API-GATEWAY` instance is registered.
- One `RESOURCE-SERVICE` instance is registered.
- Two `SONG-SERVICE` instances are registered.

**Run Postman tests:**

Send all requests through the API Gateway on `http://localhost:8080`. Use `/resources` for MP3 uploads and queries; use `/songs` for song metadata. Neither Resource Service nor Song Service is exposed on a host port in Docker Compose.

**Stop:**

```bash
docker compose down
```

## Option B: Databases in Docker, services running locally

Runs only the two PostgreSQL databases in Docker while Eureka Server, Resource Service, and Song Service run as local processes (e.g. in IntelliJ or via Gradle). Use this for local development and debugging.

**Step 1 — Start only the databases:**

```bash
docker compose up -d resource-db song-db
```

**Step 2 — Verify database containers:**

```bash
docker compose ps
```

Expected: `resource-db` on port 5432 and `song-db` on port 5433.

**Step 3 — Start services locally:**

Run each of the following in a separate terminal (or launch them from IntelliJ):

```powershell
.\gradlew.bat :eureka-server:bootRun
.\gradlew.bat :song-service:bootRun
.\gradlew.bat :resource-service:bootRun
.\gradlew.bat :api-gateway:bootRun
```

The services use their `application.properties` defaults: Eureka on `localhost:8761`, Resource DB on `localhost:5432`, Song DB on `localhost:5433`.

**Step 4 — Verify Eureka registration:**

Open `http://localhost:8761` and confirm that `RESOURCE-SERVICE`, `SONG-SERVICE`, and `API-GATEWAY` are listed with status `UP`. Allow up to 10 seconds after all four services start for the registry cache to propagate.

**Step 5 — Run Postman tests against `http://localhost:8080`.**

## Service ports

| Service | HTTP port | DB port |
| --- | --- | --- |
| API Gateway | 8080 | — |
| Eureka Server | 8761 | — |
| Resource Service | 8081 (local dev only; not exposed in Docker) | 5432 |
| Song Service | 8082 (local dev only; not exposed in Docker) | 5433 |

## Tests

```powershell
.\gradlew.bat test
```

The context tests connect to the real PostgreSQL instances, so start the databases first (Option B step 1 is sufficient).

Test MP3 fixtures used by automated tests are in `resource-service/src/test/resources/`.
