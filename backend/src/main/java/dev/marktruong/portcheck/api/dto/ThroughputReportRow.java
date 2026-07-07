package dev.marktruong.portcheck.api.dto;

import java.time.LocalDate;

/**
 * One row of the throughput report: a port/week bucket plus that port's
 * all-time average time-to-decision (the window-function column) for
 * comparison against the week's own figure.
 */
public record ThroughputReportRow(
        String portCode,
        LocalDate weekStart,
        long manifestsProcessed,
        Double avgTimeToDecisionHours,
        Double flagResolutionRate,
        Double portAvgTimeToDecisionHours
) {
}
