# Project: PortCheck — Cargo Entry Screening System

A full-stack enterprise application simulating a simplified port-of-entry cargo screening workflow: importers file entry manifests, screening officers review flagged shipments, and supervisors track throughput. Built to demonstrate production-grade Java/Spring/Angular development with legacy interop (SOAP), containerization, and CI/CD.

**Why this domain:** The target role supports a CBP program. This project mirrors that problem space (entry processing, risk flagging, case review queues) using only public-knowledge concepts — no sensitive data, no real CBP systems replicated.

---

## Tech Stack (fixed — do not substitute)

| Layer           | Technology                                                                                               |
| --------------- | -------------------------------------------------------------------------------------------------------- |
| Backend         | Java 17, Spring Boot 3.x (Spring Web, Spring Data JPA, Spring Security, Spring Validation)               |
| SOAP            | Spring Web Services (spring-ws) — contract-first with XSD/WSDL                                           |
| Database        | PostgreSQL 16, Flyway migrations, hand-written SQL for reporting queries (not just JPA)                  |
| Frontend        | Angular 18 (standalone components), Angular Material, RxJS                                               |
| Testing         | JUnit 5, Mockito, Testcontainers (Postgres), Spring MockMvc; Jasmine/Karma for Angular                   |
| Containers      | Docker multi-stage builds, docker-compose for local dev                                                  |
| Orchestration   | Kubernetes manifests (Deployment, Service, ConfigMap, Secret, Ingress) — targeting minikube/kind locally |
| CI/CD           | GitHub Actions: build → test → coverage gate → Docker image push to GHCR                                 |
| Cloud (stretch) | AWS: ECS Fargate deploy via Terraform, RDS Postgres                                                      |
| Project mgmt    | GitHub Projects board with user stories, sprint milestones, conventional commits                         |

Java notes: use modern Java 17 idioms (records, streams, Optional, switch expressions) but include at least one module demonstrating Java 8-era patterns (streams/lambdas/CompletableFuture) since the JD says "Java 8 and higher."

---

## Domain Model

Core entities (relational, with real foreign keys and constraints):

- **Importer** — company filing entries (name, EIN-style ID, country, bond status)
- **EntryManifest** — a filed shipment entry (entry number, port code, arrival date, declared value, status: FILED → SCREENING → FLAGGED/CLEARED → RELEASED/HELD)
- **LineItem** — goods on a manifest (HTS-style tariff code, description, quantity, declared value, country of origin)
- **RiskFlag** — generated screening flags (rule ID, severity, reason, resolved boolean, resolvedBy)
- **Officer** — screening users (role: OFFICER, SUPERVISOR)
- **ReviewAction** — audit trail of officer decisions on flagged manifests (immutable, append-only)

Relationships: Importer 1—N EntryManifest 1—N LineItem; EntryManifest 1—N RiskFlag; RiskFlag N—1 Officer (resolver); EntryManifest 1—N ReviewAction.

---

## Functional Requirements

### F1 — Manifest Filing (REST)

- `POST /api/v1/manifests` — file a new entry manifest with line items (validated: tariff code format, positive values, ISO country codes)
- `GET /api/v1/manifests?status=&portCode=&page=` — paginated, filterable list
- `GET /api/v1/manifests/{entryNumber}` — detail with line items and flags
- Bean Validation on all DTOs; global exception handler returning RFC 7807 problem+json

### F2 — Risk Screening Engine (service layer, heavy unit-test target)

On manifest filing, run a rule pipeline that generates RiskFlags:

- Declared value per unit deviates >60% from a category baseline table
- Country of origin on a watch-config list (ConfigMap/db-driven, not hardcoded)
- Tariff code mismatch heuristics (e.g., electronics code with textile-range unit weight)
- Importer with ≥3 unresolved flags in past 90 days → auto-escalate severity

Implement as a chain of `ScreeningRule` interface implementations discovered via Spring DI. This is the showcase for clean OO design + Java streams.

### F3 — Officer Review Queue (REST + Angular)

- `GET /api/v1/queue` — flagged manifests ordered by severity/age
- `POST /api/v1/manifests/{id}/decisions` — CLEAR / HOLD / REQUEST_INFO with required justification; writes ReviewAction; SUPERVISOR role required for overriding HIGH severity
- Spring Security with JWT (simple in-app issuer is fine); roles enforced via method security

### F4 — Legacy Broker Interface (SOAP)

Simulate the real-world constraint that customs brokers file via legacy systems:

- Contract-first SOAP endpoint: `ManifestFilingService` with `SubmitManifestRequest`/`SubmitManifestResponse` defined in XSD, WSDL auto-generated
- SOAP submissions flow into the same service layer as REST (shared core, thin adapters)
- Include a small standalone `soap-client-demo` module (or script) that files a manifest via SOAP to prove it works

### F5 — Reporting (raw SQL showcase)

- `GET /api/v1/reports/throughput` — manifests processed per port per week, avg time-to-decision, flag resolution rates
- Implement with hand-written SQL (JdbcTemplate or JPA native queries) using JOINs, GROUP BY, window functions (e.g., `AVG(...) OVER (PARTITION BY port_code)`). Document the queries in `docs/sql-notes.md`.

### F6 — Angular Frontend

Pages (Angular Material, responsive):

1. **Dashboard** — status counts, throughput chart (any lightweight chart lib), recent activity
2. **Manifest list** — server-side pagination/filter/sort via query params
3. **Manifest detail** — line items table, flags panel, decision form (reactive forms with validation)
4. **File Manifest** — multi-step reactive form with dynamic line-item rows (FormArray)
5. **Login** — JWT auth, route guards by role, HTTP interceptor attaching token

Use typed HttpClient services, an `environment.ts` API base URL, and OnPush change detection where sensible.

---

## Non-Functional Requirements

### Testing (this is a headline feature — the JD calls out automated unit tests)

- Backend: ≥80% line coverage on service layer, enforced by JaCoCo gate in CI
  - Unit tests: every ScreeningRule tested in isolation with Mockito
  - Slice tests: `@WebMvcTest` for controllers, `@DataJpaTest` for repositories
  - Integration: Testcontainers Postgres running the full Flyway migration set; at least one end-to-end REST test and one SOAP endpoint test
- Frontend: component tests for the decision form and queue table; service tests with HttpTestingController

### Docker / Kubernetes

- Multi-stage Dockerfiles (Maven build stage → JRE runtime; Node build → nginx for Angular)
- `docker-compose.yml`: postgres + backend + frontend, one-command local startup
- `k8s/` directory: Deployments with liveness/readiness probes (Spring Actuator health), resource limits, ConfigMap for app config, Secret for DB creds, Ingress routing `/api` → backend, `/` → frontend
- `docs/k8s-demo.md` with the exact minikube commands to run it, plus screenshots

### CI/CD (GitHub Actions)

1. `ci.yml`: on PR — Maven verify (tests + JaCoCo gate), Angular lint + test, Docker build
2. `release.yml`: on tag — build and push images to GHCR with semver tags
3. Branch protection assumed: PRs only, conventional commit messages

### AWS (stretch phase, optional)

- Terraform: VPC (or default), RDS Postgres, ECS Fargate services for backend/frontend behind an ALB
- Keep it tear-down-able: `terraform destroy` clean; document estimated cost in README

### Agile Artifacts

- GitHub Projects board: columns Backlog / Sprint / In Progress / Review / Done
- Every feature above written as a user story with acceptance criteria in Issues (e.g., "As a screening officer, I want a prioritized queue so that high-risk shipments are reviewed first")
- Milestones = "Sprint 1", "Sprint 2", "Sprint 3" mapping to the phases below
- CHANGELOG.md maintained per release tag

---

## Repository Structure

```
portcheck/
├── backend/
│   ├── src/main/java/dev/marktruong/portcheck/
│   │   ├── api/            # REST controllers, DTOs, exception handling
│   │   ├── soap/           # spring-ws endpoint, generated JAXB classes
│   │   ├── domain/         # entities, enums
│   │   ├── repository/     # Spring Data + JdbcTemplate reporting DAOs
│   │   ├── screening/      # ScreeningRule interface + implementations
│   │   ├── service/        # transactional core services
│   │   └── security/       # JWT, roles
│   ├── src/main/resources/
│   │   ├── db/migration/   # Flyway V1__... scripts
│   │   └── xsd/            # manifest-filing.xsd
│   └── src/test/java/...   # mirrors main
├── frontend/                # Angular 18 workspace
├── soap-client-demo/        # tiny client proving SOAP interop
├── k8s/
├── terraform/               # stretch
├── docs/
│   ├── architecture.md      # C4-style diagram (mermaid), decisions
│   ├── sql-notes.md
│   ├── api.md               # or springdoc-openapi UI link
│   └── k8s-demo.md
├── docker-compose.yml
├── .github/workflows/
└── README.md
```

---

## Build Phases (execute in order; each phase ends green in CI)

**Phase 1 — Foundation:** Spring Boot skeleton, Flyway schema, entities/repositories, docker-compose with Postgres, seed data script, CI pipeline running tests. Acceptance: `docker compose up` + `mvn verify` green.

**Phase 2 — Core REST + Screening Engine:** F1 + F2 complete with full unit/slice/integration test suite and JaCoCo gate. Acceptance: file a manifest via curl, see flags generated; coverage ≥80% on service layer.

**Phase 3 — Security + Review Workflow:** JWT auth, roles, F3 decision endpoints with audit trail. Acceptance: role-based access proven by tests (officer cannot override HIGH severity, supervisor can).

**Phase 4 — SOAP Interface:** F4 contract-first endpoint + demo client + integration test. Acceptance: `soap-client-demo` files a manifest end-to-end.

**Phase 5 — Angular Frontend:** All five pages against the real API, component tests, dockerized behind nginx. Acceptance: full workflow (login → file → review → decide) demoable in browser via docker-compose.

**Phase 6 — Reporting + Kubernetes:** F5 SQL reports, k8s manifests with probes, minikube demo doc. Acceptance: app runs on minikube via documented commands.

**Phase 7 (stretch) — AWS:** Terraform ECS deploy, README badge/screenshot, teardown verified.

---

## Conventions for Claude Code

- Conventional commits (`feat:`, `fix:`, `test:`, `docs:`); small, reviewable commits per feature
- No TODOs left in merged code; no commented-out code
- Every public service method has Javadoc explaining the business rule, not the mechanics
- README leads with: 30-second pitch, architecture diagram, screenshot/GIF of the review queue, one-command quickstart, then the stack table
- Never store secrets in the repo; `.env.example` provided
- Prefer boring, readable enterprise Java over clever code — this repo's audience is a GDIT hiring panel
