# PortCheck — Cargo Entry Screening System

A full-stack enterprise application simulating a simplified port-of-entry cargo screening workflow: importers file entry manifests, screening officers review flagged shipments, and supervisors track throughput.

> **Status:** Phases 1–3 complete — Spring Boot skeleton, manifest filing REST API + risk screening engine, and JWT-secured officer review workflow. SOAP interop, the Angular frontend, reporting, and Kubernetes land in later phases (see `Project.md`).

## Quickstart

```bash
cp .env.example .env
docker compose up --build
curl localhost:8081/actuator/health
```

Demo officer logins (seeded, dev-only): `jsmith` / OFFICER and `mgarcia` / SUPERVISOR, both with password `portcheck-demo-2026`.

```bash
curl -X POST localhost:8081/api/v1/auth/login -H 'Content-Type: application/json' \
  -d '{"username":"jsmith","password":"portcheck-demo-2026"}'
```

## Stack

| Layer         | Technology                                             |
| ------------- | ------------------------------------------------------- |
| Backend       | Java 17, Spring Boot 3.x, Spring Data JPA, Spring Security + JWT |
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
