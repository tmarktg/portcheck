package dev.marktruong.portcheck.screening;

import dev.marktruong.portcheck.domain.Severity;

/**
 * Output of a {@link ScreeningRule} evaluation. Not persisted directly —
 * {@code ScreeningService} turns candidates into {@code RiskFlag} entities
 * after applying importer-history escalation.
 */
public record RiskFlagCandidate(String ruleId, Severity severity, String reason) {
}
