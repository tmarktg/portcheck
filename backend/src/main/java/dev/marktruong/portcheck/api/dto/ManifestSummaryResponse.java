package dev.marktruong.portcheck.api.dto;

import dev.marktruong.portcheck.domain.EntryManifest;
import dev.marktruong.portcheck.domain.ManifestStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public record ManifestSummaryResponse(
        String entryNumber,
        String importerName,
        String portCode,
        LocalDate arrivalDate,
        BigDecimal declaredValue,
        ManifestStatus status,
        Instant createdAt
) {

    public static ManifestSummaryResponse from(EntryManifest manifest) {
        return new ManifestSummaryResponse(
                manifest.getEntryNumber(),
                manifest.getImporter().getName(),
                manifest.getPortCode(),
                manifest.getArrivalDate(),
                manifest.getDeclaredValue(),
                manifest.getStatus(),
                manifest.getCreatedAt()
        );
    }
}
