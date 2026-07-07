# API Reference

The REST API is self-documenting via springdoc-openapi — the live,
always-accurate reference is generated from the actual controllers, not
hand-maintained here.

## REST — interactive docs

With the stack running (`docker compose up`):

- **Swagger UI:** http://localhost:8081/swagger-ui/index.html
- **OpenAPI JSON:** http://localhost:8081/v3/api-docs

Both are `permitAll` (see `security/SecurityConfig.java`) — no login needed
to browse them, only to call the endpoints that require it.

## REST — endpoint summary

For skimming without running the app:

| Method | Path | Auth | Purpose |
| --- | --- | --- | --- |
| POST | `/api/v1/auth/login` | none | Issue a JWT for a seeded officer login |
| POST | `/api/v1/manifests` | none | File a new entry manifest (F1) — runs the risk screening pipeline (F2) synchronously |
| GET | `/api/v1/manifests` | none | Paginated, filterable list (`status`, `portCode`) |
| GET | `/api/v1/manifests/{entryNumber}` | none | Detail: line items + risk flags |
| GET | `/api/v1/queue` | JWT | Flagged manifests ordered by severity/age (F3) |
| POST | `/api/v1/manifests/{entryNumber}/decisions` | JWT | CLEAR/HOLD/REQUEST_INFO — overriding an unresolved HIGH flag requires SUPERVISOR |
| GET | `/api/v1/reports/throughput` | JWT | Manifests/week, avg time-to-decision, flag resolution rate (F5) |

Manifest filing/listing is deliberately open (`permitAll`) — importers and
customs brokers aren't officers and have no login. Everything under review
and reporting requires a JWT, obtained from `/api/v1/auth/login`.

Errors follow RFC 7807 (`application/problem+json`) throughout, including
authentication failures — see `GlobalExceptionHandler` and
`SecurityConfig`'s custom `AuthenticationEntryPoint`.

## SOAP (F4)

Contract-first, defined in `backend/src/main/resources/xsd/manifest-filing.xsd`:

- **Endpoint:** `POST /ws/manifest-filing`
- **WSDL:** http://localhost:8081/ws/manifest-filing.wsdl (auto-generated from the XSD)

`SubmitManifestRequest`/`SubmitManifestResponse` share the same
`ManifestService` core as the REST filing endpoint — see
`docs/architecture.md` for why. `soap-client-demo/file-manifest.sh` files a
manifest end-to-end via `curl` as a working example client.
