# Introduction to Microservices

Resource Service and Song Service are bootstrapped as minimal Spring Boot applications. No endpoints are implemented yet.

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

The original assignment and API materials are in `assignment/`. The supplied archive does not contain sample MP3 files.
