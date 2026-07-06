package dev.marktruong.portcheck.api.dto;

import dev.marktruong.portcheck.domain.RiskFlag;
import dev.marktruong.portcheck.domain.Severity;

public record RiskFlagResponse(
        Long id,
        String ruleId,
        Severity severity,
        String reason,
        boolean resolved
) {

    public static RiskFlagResponse from(RiskFlag riskFlag) {
        return new RiskFlagResponse(
                riskFlag.getId(),
                riskFlag.getRuleId(),
                riskFlag.getSeverity(),
                riskFlag.getReason(),
                riskFlag.isResolved()
        );
    }
}
