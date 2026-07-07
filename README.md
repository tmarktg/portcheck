# PortCheck — Cargo Entry Screening System

A full-stack enterprise application simulating a simplified port-of-entry cargo screening workflow: importers file entry manifests, screening officers review flagged shipments, and supervisors track throughput.

> **Status:** Phases 1–7 complete — Spring Boot backend (REST + SOAP), risk screening engine, JWT-secured officer review workflow, Angular officer console, raw-SQL reporting, Kubernetes manifests (verified on minikube), and a Terraform-provisioned AWS deploy (ECS Fargate + RDS + ALB). See `Project.md` for the full build plan.

## Architecture

```mermaid
graph LR
    officer["Screening Officer / Supervisor<br/>(browser)"]
    broker["Customs Broker<br/>(legacy SOAP client)"]

    subgraph portcheck["PortCheck"]
        spa["Angular SPA<br/>(Angular 18, standalone components)<br/>Dashboard, queue, filing, review"]
        nginx["nginx<br/>Serves SPA static build<br/>Reverse-proxies /api, /ws"]
        backend["Spring Boot API<br/>(Java 17)<br/>REST + SOAP, screening engine,<br/>JWT auth, raw-SQL reporting"]
    end

    db[("PostgreSQL 16<br/>Flyway-migrated schema")]

    officer -- "HTTPS" --> nginx
    nginx -- "serves" --> spa
    spa -- "REST calls (same-origin)" --> nginx
    nginx -- "proxies /api, /ws" --> backend
    broker -- "SOAP/XML SubmitManifestRequest" --> backend
    backend -- "JDBC" --> db
```

Same shape in every deployment target — only the router playing "nginx"
changes (docker-compose's own nginx, the k8s Ingress, or the AWS ALB). Full
writeup and key decisions: [`docs/architecture.md`](docs/architecture.md).

## Screening officer's review queue

![Needs Review queue: a flagged manifest with two unresolved high-severity risk flags](docs/images/review-queue.png)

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
| Backend       | Java 17, Spring Boot 3.x, Spring Data JPA, Spring Security + JWT, Spring WS (SOAP) |
| Database      | PostgreSQL 16, Flyway migrations, hand-written SQL for reporting |
| Frontend      | Angular 18 (standalone components), Angular Material, Chart.js |
| Containers    | Docker multi-stage builds, docker-compose for local dev  |
| Orchestration | Kubernetes manifests, verified on minikube (`docs/k8s-demo.md`) |
| Cloud (stretch) | Terraform-provisioned AWS: ECS Fargate + RDS Postgres behind an ALB (`docs/aws-demo.md`) |
| CI/CD         | GitHub Actions (`mvn verify` + Angular lint/test on PR)  |

See `Project.md` for the full build plan.

## AWS (stretch)

`terraform/` provisions the app to real AWS infrastructure — ECS Fargate
services for backend/frontend behind an Application Load Balancer, RDS
Postgres, ECR image repos — using the default VPC to stay simple and
tear-down-able. Full walkthrough: [`docs/aws-demo.md`](docs/aws-demo.md).

**Cost note:** RDS `db.t4g.micro` is Free Tier eligible, but **ECS Fargate
compute and the ALB are not covered by AWS Free Tier at all.** A quick
deploy→verify→`terraform destroy` cycle costs a few cents; leaving it
running costs roughly **$30-45/month**, driven by the ALB (~$16/mo) and two
Fargate tasks (~$18/mo). Always `terraform destroy` when done — see the
full cost table in `docs/aws-demo.md`.

## Local development (without Docker)

```bash
cd backend
./mvnw verify
```

Tests spin up Postgres via Testcontainers automatically — no local database needed.
