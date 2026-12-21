# Introduction to Microservices

Resource Service and Song Service implement the Introduction to Microservices assignment. Resource Service accepts MP3 uploads, extracts ID3 metadata via Apache Tika, and stores both binary data and metadata (delegated to Song Service). Song Service manages song metadata with full CRUD support.

## First setup (Windows PowerShell)

```powershell
java -version
powershell -NoProfile -ExecutionPolicy Bypass -File .\install-wrapper.ps1
.\gradlew.bat --version
.\gradlew.bat projects
.\gradlew.bat build
```

The official wrapper scripts and JAR could not be downloaded in the archive creation environment. The installer fetches the pinned official files and checks the JAR checksum. Commit all wrapper files after installation. No global Gradle installation is required. JDK 25 and internet access are required for initial setup.

Both modules produce executable jars. The databases must be running before `build`, because each module has a Spring context test that connects to its own database. See CLAUDE.md for implementation constraints.

## Databases

```powershell
wsl docker compose up -d
wsl docker compose ps
```

| Service | HTTP port | DB port |
| --- | --- | --- |
| Resource Service | 8081 | 5432 |
| Song Service | 8082 | 5433 |

## Running services

Start the databases first, then run a service locally:

```powershell
.\gradlew.bat :resource-service:bootRun
.\gradlew.bat :song-service:bootRun
```

## Tests

```powershell
.\gradlew.bat test
```

The context tests use the real databases, so start them first.

The original assignment and API materials are in `assignment/`. Test MP3 fixtures used by automated tests are in `resource-service/src/test/resources/`.
