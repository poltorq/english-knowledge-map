# English Knowledge Map

English Knowledge Map (EKM) is a B2B2C web platform for personalized English
practice. The first technical checkpoint provides a Spring Boot backend,
PostgreSQL, containerized local startup, and continuous integration.

## Current status

The repository contains a minimal Spring Boot application with a diagnostic
REST endpoint. PostgreSQL starts alongside the backend, but persistence and
database migrations have not been implemented yet.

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

## Start the application

Run:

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

Stop the services without deleting database data:

```shell
docker compose down
```

To remove the local PostgreSQL volume as well, use `docker compose down -v`.
This permanently deletes the local development database.

## Run backend checks locally

```shell
./gradlew check
```

If Spotless is configured in the backend project, formatting can be applied
before the checks:

```shell
./gradlew spotlessApply check
```

`spotlessApply` changes source files, so review the resulting diff before a
commit.

## Continuous integration

The GitHub Actions workflow runs `./gradlew build --no-daemon` with Java 21 for
pushes to `main` and for pull requests.

## Project documentation

- `EKM_PRD_Submission_v14_FINAL.docx`
- `EKM_SRS_Submission_v14_FINAL.docx`
- `EKM_User_Stories_Submission_v14_FINAL.docx`
- `EKM_RTM_Submission_v14_FINAL.xlsx`

