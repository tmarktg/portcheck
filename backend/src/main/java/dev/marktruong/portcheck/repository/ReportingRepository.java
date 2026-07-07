package dev.marktruong.portcheck.repository;

import dev.marktruong.portcheck.api.dto.ThroughputReportRow;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.sql.Date;
import java.util.List;

/**
 * Hand-written SQL reporting queries (Project.md's F5 showcase) — deliberately
 * not JPA. See docs/sql-notes.md for a walkthrough of the query below.
 */
@Repository
public class ReportingRepository {

    private static final String THROUGHPUT_QUERY = """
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
            ORDER BY mb.port_code, mb.week_start
            """;

    private final JdbcTemplate jdbcTemplate;

    public ReportingRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<ThroughputReportRow> findThroughputReport() {
        return jdbcTemplate.query(THROUGHPUT_QUERY, (rs, rowNum) -> new ThroughputReportRow(
                rs.getString("port_code"),
                rs.getObject("week_start", Date.class).toLocalDate(),
                rs.getLong("manifests_processed"),
                // EXTRACT(EPOCH FROM ...) and the flag-resolution ratio are
                // both `numeric` in Postgres — the driver only supports
                // reading that SQL type via getBigDecimal, not
                // getObject(_, Double.class), hence the manual conversion.
                toDouble(rs.getBigDecimal("avg_time_to_decision_hours")),
                toDouble(rs.getBigDecimal("flag_resolution_rate")),
                toDouble(rs.getBigDecimal("port_avg_time_to_decision_hours"))
        ));
    }

    private Double toDouble(BigDecimal value) {
        return value == null ? null : value.doubleValue();
    }
}
