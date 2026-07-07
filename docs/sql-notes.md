# SQL Notes — Throughput Report (F5)

`GET /api/v1/reports/throughput` is backed by hand-written SQL executed via
`JdbcTemplate` (`backend/src/main/java/dev/marktruong/portcheck/repository/ReportingRepository.java`)
rather than JPA — this is the "raw SQL" showcase Project.md calls out
separately from the JPA-based repositories used everywhere else in the app.

## The query

```sql
WITH manifest_base AS (
    SELECT
        m.id,
        m.port_code,
        date_trunc('week', m.created_at)::date AS week_start,
        m.created_at
    FROM entry_manifests m
),
first_decision AS (
    SELECT
        ra.manifest_id,
        MIN(ra.created_at) AS decided_at
    FROM review_actions ra
    GROUP BY ra.manifest_id
),
flag_stats AS (
    SELECT
        rf.manifest_id,
        COUNT(*) AS flag_count,
        COUNT(*) FILTER (WHERE rf.resolved) AS resolved_count
    FROM risk_flags rf
    GROUP BY rf.manifest_id
)
SELECT
    mb.port_code,
    mb.week_start,
    COUNT(DISTINCT mb.id) AS manifests_processed,
    AVG(EXTRACT(EPOCH FROM (fd.decided_at - mb.created_at)) / 3600.0) AS avg_time_to_decision_hours,
    CASE WHEN SUM(COALESCE(fs.flag_count, 0)) = 0 THEN NULL
         ELSE SUM(COALESCE(fs.resolved_count, 0))::numeric / SUM(fs.flag_count)
    END AS flag_resolution_rate,
    AVG(AVG(EXTRACT(EPOCH FROM (fd.decided_at - mb.created_at)) / 3600.0))
        OVER (PARTITION BY mb.port_code) AS port_avg_time_to_decision_hours
FROM manifest_base mb
LEFT JOIN first_decision fd ON fd.manifest_id = mb.id
LEFT JOIN flag_stats fs ON fs.manifest_id = mb.id
GROUP BY mb.port_code, mb.week_start
ORDER BY mb.port_code, mb.week_start;
```

## Why it's structured this way

**The fan-out trap.** A manifest can have multiple `review_actions` (though
in practice only one per manifest today — REQUEST_INFO doesn't resolve it)
and multiple `risk_flags`. Joining both tables directly onto
`entry_manifests` at the same level would multiply rows: 2 review actions ×
3 flags = 6 joined rows for one manifest, silently inflating every count and
average in the outer `GROUP BY`. `first_decision` and `flag_stats` are CTEs
that pre-aggregate to exactly one row per `manifest_id` before joining, so
`manifest_base ⋈ first_decision ⋈ flag_stats` is a clean 1:1:1 join — no
double counting.

**Columns, mapped to Project.md's F5 requirements:**
- `manifests_processed` — "manifests processed per port per week": `COUNT(DISTINCT ...)` grouped by `port_code` and `week_start` (`date_trunc('week', created_at)`)
- `avg_time_to_decision_hours` — "avg time-to-decision": hours between manifest creation and the *first* review decision (`MIN(ra.created_at)` — a manifest can only meaningfully be "decided" once for this metric even if REQUEST_INFO later leads to a second decision); `NULL` for weeks where nothing's been decided yet, which is the correct answer, not zero
- `flag_resolution_rate` — "flag resolution rates": resolved-flag ratio (0–1) per port/week, `NULL` (not divide-by-zero) when a bucket has no flags at all
- `port_avg_time_to_decision_hours` — the window-function column Project.md's F5 bullet explicitly asks for (`AVG(...) OVER (PARTITION BY port_code)`): each row also carries that *port's* all-time average time-to-decision, letting a caller compare a given week against the port's overall baseline without a second query. Note this is a window function wrapping an aggregate (`AVG(AVG(...))`) — valid in Postgres because window functions evaluate after `GROUP BY` aggregation.

## Access

`GET /api/v1/reports/throughput` requires authentication (any officer role) — it's
analytics for the officer console, not part of the public filing surface,
consistent with `/api/v1/queue`.
