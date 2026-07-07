# Architecture

PortCheck is a small number of well-separated pieces: a Spring Boot backend
that exposes the same core service layer through both REST and SOAP, a
Postgres database, and an Angular SPA served behind nginx. The diagram below
is C4-style (System Context collapsed together with Containers, since the
whole system is small enough that a separate Context diagram wouldn't add
much) — actors and external systems on the left, the containers that make
up PortCheck in the middle, the database on the right.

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

In each deployment target, the box drawn as "nginx" above is played by a
different concrete router, but the shape is identical everywhere:

| Deployment | Plays the "nginx" role |
| --- | --- |
| docker-compose | The frontend container's own nginx, which really does proxy `/api`/`/ws` to the `backend` container over Docker's embedded DNS |
| Kubernetes (`k8s/ingress.yaml`) | The Ingress controller, routing `/api`/`/ws` to the backend Service and `/` to the frontend Service |
| AWS (`terraform/alb.tf`) | The Application Load Balancer, with listener rules doing the same `/api*`/`/ws*` → backend, else → frontend split |

Only in docker-compose does traffic for `/api`/`/ws` actually reach the
frontend container's nginx — in k8s and AWS, the edge router intercepts and
forwards it directly to the backend, bypassing the frontend container
entirely. This is why `frontend/nginx.conf`'s own `proxy_pass` rules had to
be made to fail gracefully (deferred DNS resolution) rather than assuming
`backend` is always resolvable: it only needs to resolve for real in one of
the three environments.

## Key decisions

- **Shared service layer for REST and SOAP** (F4) — `soap/`'s
  `ManifestFilingEndpoint` and `api/`'s `ManifestController` are both thin
  adapters over the same `service/ManifestService`, so a manifest filed via
  the legacy SOAP path runs through identical validation and screening as
  one filed via REST. Contract-first: the XSD in
  `backend/src/main/resources/xsd/manifest-filing.xsd` is the source of
  truth; the WSDL and JAXB classes are generated from it.
- **Screening engine as a rule chain** (F2) — `screening/ScreeningRule`
  implementations are discovered via Spring DI and run as a pipeline on
  every filed manifest, rather than one large conditional method. Adding a
  rule means adding a class, not editing existing ones.
- **Raw SQL for reporting, not JPA** (F5) — `repository/ReportingRepository`
  uses `JdbcTemplate` with hand-written SQL (CTEs + a window function) for
  the throughput report. JPA entity graphs would either fan out
  (`review_actions` × `risk_flags` joined directly multiplies rows) or
  require awkward N+1-avoidance; the CTE pre-aggregates each to one row per
  manifest before joining. Full walkthrough in `docs/sql-notes.md`.
- **JWT + method security for RBAC** (F3) — roles are enforced with
  `@PreAuthorize` at the service layer (e.g. only a SUPERVISOR can override
  a HIGH-severity flag), not just at the controller/route level, so the
  rule holds regardless of entry point (REST or SOAP).
- **One routing shape, three routers** — see the table above. Keeping
  `/api`/`/ws` vs `/` as the universal split (rather than deployment-specific
  paths) means the same Angular build (`environment.prod.ts`'s
  same-origin `apiBaseUrl: ''`) runs unmodified against docker-compose,
  minikube, or the AWS ALB.
- **Default VPC for the AWS deploy, no NAT Gateway** (Phase 7) — Fargate
  tasks get public IPs directly rather than sitting behind a NAT Gateway,
  which is the single most common surprise line-item on an AWS bill.
  Documented tradeoff in `docs/aws-demo.md`.
