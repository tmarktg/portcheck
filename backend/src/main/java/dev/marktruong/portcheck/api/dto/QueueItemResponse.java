package dev.marktruong.portcheck.api.dto;

import dev.marktruong.portcheck.domain.EntryManifest;
import dev.marktruong.portcheck.domain.RiskFlag;
import dev.marktruong.portcheck.domain.Severity;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Comparator;

public record QueueItemResponse(
        String entryNumber,
        String importerName,
        String portCode,
        LocalDate arrivalDate,
        BigDecimal declaredValue,
        Severity highestSeverity,
        long unresolvedFlagCount,
        Instant createdAt
) {

    public static QueueItemResponse from(EntryManifest manifest) {
        var unresolved = manifest.getRiskFlags().stream().filter(f -> !f.isResolved()).toList();
        Severity highestSeverity = unresolved.stream()
                .map(RiskFlag::getSeverity)
                .max(Comparator.naturalOrder())
                .orElse(null);

        return new QueueItemResponse(
                manifest.getEntryNumber(),
                manifest.getImporter().getName(),
                manifest.getPortCode(),
                manifest.getArrivalDate(),
                manifest.getDeclaredValue(),
                highestSeverity,
                unresolved.size(),
                manifest.getCreatedAt()
        );
    }
}
