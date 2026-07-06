# PortCheck — Cargo Entry Screening System

A full-stack enterprise application simulating a simplified port-of-entry cargo screening workflow: importers file entry manifests, screening officers review flagged shipments, and supervisors track throughput.

> **Status:** Phase 1 (Foundation) complete — Spring Boot skeleton, Postgres schema, and Docker Compose local dev environment. REST API, screening engine, security, SOAP interop, and the Angular frontend land in later phases (see `Project.md`).

## Quickstart

```bash
cp .env.example .env
docker compose up --build
curl localhost:8080/actuator/health
```

## Stack

| Layer         | Technology                                             |
| ------------- | ------------------------------------------------------- |
| Backend       | Java 17, Spring Boot 3.x, Spring Data JPA               |
| Database      | PostgreSQL 16, Flyway migrations                        |
| Containers    | Docker multi-stage build, docker-compose for local dev  |
| CI/CD         | GitHub Actions (`mvn verify` on PR)                     |

See `Project.md` for the full build plan and eventual stack (Angular, SOAP, Kubernetes, AWS).

## Local development (without Docker)

```bash
cd backend
./mvnw verify
```

Tests spin up Postgres via Testcontainers automatically — no local database needed.
