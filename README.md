# English Knowledge Map

English Knowledge Map (EKM) is a B2B2C web platform for personalized English
practice. The first technical checkpoint provides a Spring Boot backend,
PostgreSQL, containerized local startup, and continuous integration.

## Current status

The Spring Boot application in `backend/` contains a diagnostic endpoint,
PostgreSQL persistence, Flyway migrations, and a demonstration student cabinet.
See [the student cabinet demo guide](docs/STUDENT_CABINET_DEMO.md) for its API,
authentication dependency, and known limitations.

## Prerequisites

- Docker with Docker Compose
- Git
- Java 21 for running the backend outside Docker

A global Gradle installation is not required. Use the Gradle Wrapper supplied
with the backend project.

## Configuration

Create the local environment file:

```shell
cp .env.example .env
```

Replace `POSTGRES_PASSWORD` in `.env` with a local development password. The
`.env` file is ignored by Git and must not be committed.

If a host port is already occupied, change `APP_PORT` or `POSTGRES_PORT` in
`.env`. Container ports remain unchanged, so this does not require backend
configuration changes.

Available variables:

| Variable | Purpose | Example value |
| --- | --- | --- |
| `POSTGRES_DB` | PostgreSQL database name | `ekm` |
| `POSTGRES_USER` | PostgreSQL user | `ekm` |
| `POSTGRES_PASSWORD` | Local PostgreSQL password | Set in `.env` |
| `POSTGRES_PORT` | PostgreSQL port on the host | `5432` |
| `APP_PORT` | Backend port on the host | `8080` |

The backend container receives standard Spring Boot datasource variables. It
connects to PostgreSQL through the Compose service name `postgres`, not through
`localhost`.

Spring Boot configures a HikariCP connection pool, Spring Data JPA, and Flyway.
Flyway creates and seeds the student cabinet demo tables.

## Start the application

From the repository root, run:

```shell
docker compose up --build -d
```

Inspect the services and logs:

```shell
docker compose ps
docker compose logs backend
docker compose logs postgres
```

Check the diagnostic REST endpoint, using the configured `APP_PORT`:

```shell
curl --fail http://localhost:8080/api/hello
```

Expected response:

```json
{"message":"Hello from Spring Boot"}
```

Check the database connection through Spring Boot, using the configured
`APP_PORT`:

```shell
curl --fail-with-body http://localhost:8080/actuator/health/database
```

Expected: HTTP 200 and `{"status":"UP"}`. This endpoint checks the application's
actual database connection, rather than just checking that PostgreSQL is
running. Connection details and credentials are not included in the response.
If PostgreSQL is unavailable or authentication fails, it returns HTTP 503 and
`{"status":"DOWN"}`; allow a few seconds for the connection timeout.

To verify failure detection and recovery:

```shell
docker compose stop postgres
curl -i http://localhost:8080/actuator/health/database
docker compose start postgres
curl --fail-with-body http://localhost:8080/actuator/health/database
```

The first request should return 503 / `DOWN`. After PostgreSQL is ready again,
the last request should return 200 / `UP`. `/api/hello` only checks the web
application and does not verify the database connection.

Stop the services without deleting database data:

```shell
docker compose down
```

To remove the local PostgreSQL volume as well, use `docker compose down -v`.
This permanently deletes the local development database.

## Try the API in Swagger UI

Open [Swagger UI](http://localhost:8080/swagger-ui/index.html) after starting
the backend. Use the configured `APP_PORT` if it differs from 8080. Select
`POST /api/v1/auth/login` and **Try it out**, then enter your email and password.
For a new student account, use `POST /api/v1/auth/register`. The browser keeps
the session cookie, and Swagger UI sends the current CSRF token on write
requests. Try `GET /api/v1/lessons` from a student session.

## Run the backend outside Docker

Start only PostgreSQL and export the settings from your local `.env` file
(Spring Boot does not load this file automatically):

```shell
docker compose up -d --wait postgres
set -a
. ./.env
set +a
./backend/gradlew -p backend bootRun
```

The backend uses `localhost:${POSTGRES_PORT}` in this mode, the configured
`POSTGRES_DB`, `POSTGRES_USER`, and `POSTGRES_PASSWORD`, and listens on port 8080.
The `.env` file must use valid shell syntax; quote values containing shell
special characters. If the backend container is already running on port 8080,
stop it first with `docker compose stop backend`.

For an IDE run configuration, set these environment variables instead:
`SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/ekm`,
`SPRING_DATASOURCE_USERNAME=ekm`, and `SPRING_DATASOURCE_PASSWORD` with your
local password. Import `backend/` as the Gradle project and adjust the port,
database, and user to match `.env`.

## Run backend checks locally

```shell
./backend/gradlew -p backend check
```

Tests use the `test` Spring profile and an in-memory H2 database in PostgreSQL
compatibility mode. Docker and a running PostgreSQL server are not required for
the build. Integration tests cover persistence, ownership, practice state, and
the complete student cabinet API flow. They do not replace checking the real
PostgreSQL connection with Compose as described above.

If Spotless is configured in the backend project, formatting can be applied
before the checks:

```shell
./backend/gradlew -p backend spotlessApply check
```

`spotlessApply` changes source files, so review the resulting diff before a
commit.

## Continuous integration

The [CI workflow](.github/workflows/ci.yml) runs the Gradle checks from `backend/`
with Java 21 on pull requests and pushes to `main`. It also starts the backend
against PostgreSQL 17 and checks `/actuator/health/database`. On pull requests,
it checks commit headers using `scripts/check_commit_messages.py`.

## Project documentation

- [C4 architecture diagrams](docs/architecture/c4.md)
- [PostgreSQL schema](docs/architecture/database.md)
- [Product requirements](docs/EKM_PRD_Submission_v14_FINAL.docx)
- [Software requirements](docs/EKM_SRS_Submission_v14_FINAL.docx)
- [User stories](docs/EKM_User_Stories_Submission_v14_FINAL.docx)
- [Requirements traceability matrix](docs/EKM_RTM_Submission_v14_FINAL.xlsx)

