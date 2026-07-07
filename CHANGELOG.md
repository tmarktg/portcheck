# Changelog

All notable changes to this project are documented here, one entry per
build phase (see `Project.md`). Format loosely follows
[Keep a Changelog](https://keepachangelog.com/en/1.1.0/). Versions below
track phase completion, not pushed git tags — this repo has no remote yet.

## [0.7.0] — Phase 7: AWS deployment

### Added
- `terraform/`: RDS Postgres, two ECS Fargate services (backend/frontend),
  an Application Load Balancer doing the same `/api`/`/ws` path-based
  routing as the k8s Ingress and docker-compose nginx. Default VPC, no NAT
  Gateway, SSM Parameter Store for secrets — chosen to keep the deploy cheap
  and tear-down-able.
- `docs/aws-demo.md`: full walkthrough plus an explicit AWS Free Tier cost
  breakdown (RDS is eligible; Fargate compute and the ALB are not).

### Fixed
- `frontend/nginx.conf`: `proxy_pass` to the `backend` hostname was resolved
  eagerly at nginx startup, crashing the container wherever that name isn't
  resolvable (no service-discovery record in ECS, unlike Docker's embedded
  DNS or k8s CoreDNS). Deferred via a `resolver` + variable; docker-compose
  and k8s were unaffected since neither depended on eager resolution.

## [0.6.0] — Phase 6: Reporting + Kubernetes

### Added
- F5: `GET /api/v1/reports/throughput` — hand-written SQL via `JdbcTemplate`
  (CTEs + a window function) for manifests-per-week, avg time-to-decision,
  and flag resolution rate. Documented in `docs/sql-notes.md`.
- `k8s/`: Deployments, Services, ConfigMap, Secret, and an Ingress for the
  full stack, verified end-to-end on a real minikube cluster.
- `docs/k8s-demo.md`.

### Changed
- Dashboard now calls the real reporting endpoint instead of deriving stats
  client-side from the manifest list (the Phase 5 stand-in).

## [0.5.0] — Phase 5: Angular officer console

### Added
- All five pages (login, dashboard, manifest list, manifest detail with the
  decision workflow, multi-step file-manifest form) against the real REST
  API, JWT auth via a functional interceptor/guard, dockerized behind nginx.

### Fixed
- File-manifest stepper: the line-items `FormArray` was declared as a
  sibling of the manifest-info `FormGroup` instead of nested inside it, so
  `formArrayName` couldn't resolve it at runtime.
- File-manifest stepper: step 1's `stepControl` was bound to the whole root
  form instead of its own slice, so the linear stepper could never advance
  past step 1 until line items were also filled in.

Both caught by a full Playwright-driven browser walkthrough, not unit tests.

## [0.4.0] — Phase 4: SOAP broker interface

### Added
- F4: contract-first `ManifestFilingService` (spring-ws) —
  `SubmitManifestRequest`/`SubmitManifestResponse` defined in
  `manifest-filing.xsd`, WSDL auto-generated, sharing the same
  `ManifestService` core as REST via a thin endpoint adapter.
- `soap-client-demo/file-manifest.sh` — files a manifest end-to-end via SOAP.

### Fixed
- JAXB codegen: the community plugin generated `javax.xml.bind`-namespaced
  code while Spring Boot 3.3.5 resolves the Jakarta-namespaced JAXB
  runtime; switched to `org.jvnet.jaxb:jaxb-maven-plugin`.
- `DefaultWsdl11Definition` needs `wsdl4j` explicitly —
  `spring-boot-starter-web-services` doesn't pull it in transitively.

## [0.3.0] — Phase 3: JWT auth + review workflow

### Added
- F3: stateless JWT login, the flagged-manifest review queue
  (severity/age ordered), and CLEAR/HOLD/REQUEST_INFO decisions writing an
  append-only `ReviewAction` audit trail.
- SUPERVISOR-only override for unresolved HIGH-severity flags, enforced via
  `@PreAuthorize` plus a data-dependent check in `ReviewService`.

### Fixed
- Phase 1 seed data used placeholder (non-bcrypt) password hashes, so login
  could never succeed.
- Spring Security's default entry point returned a bare 403 instead of 401
  for unauthenticated requests.

## [0.2.0] — Phase 2: Manifest filing + risk screening engine

### Added
- F1: `POST`/`GET` manifest endpoints with Bean Validation and RFC 7807
  `problem+json` error handling.
- F2: a `ScreeningRule` chain discovered via Spring DI — value-deviation,
  origin-watchlist, and tariff-mismatch detection, plus importer-history
  severity escalation.
- JaCoCo 80% coverage gate on the service/screening packages.

### Fixed
- Entities relied on Flyway/DB defaults for `created_at`/`updated_at`
  instead of Hibernate lifecycle timestamps.
- A `LazyInitializationException` where DTO mapping happened outside the
  service's transactional boundary.

## [0.1.0] — Phase 1: Foundation

### Added
- Spring Boot 3.3.5 / Java 17 skeleton with the domain model from
  `Project.md`, Flyway-managed Postgres schema and seed data, JPA
  entities/repositories.
- Multi-stage Dockerfile, docker-compose local dev stack.
- GitHub Actions CI running `mvn verify`.
