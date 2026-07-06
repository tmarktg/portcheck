package dev.marktruong.portcheck.api.dto;

import dev.marktruong.portcheck.domain.EntryManifest;
import dev.marktruong.portcheck.domain.ManifestStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public record ManifestDetailResponse(
        String entryNumber,
        String importerName,
        String importerEin,
        String portCode,
        LocalDate arrivalDate,
        BigDecimal declaredValue,
        ManifestStatus status,
        List<LineItemResponse> lineItems,
        List<RiskFlagResponse> riskFlags,
        Instant createdAt
) {

    public static ManifestDetailResponse from(EntryManifest manifest) {
        return new ManifestDetailResponse(
                manifest.getEntryNumber(),
                manifest.getImporter().getName(),
                manifest.getImporter().getEin(),
                manifest.getPortCode(),
                manifest.getArrivalDate(),
                manifest.getDeclaredValue(),
                manifest.getStatus(),
                manifest.getLineItems().stream().map(LineItemResponse::from).toList(),
                manifest.getRiskFlags().stream().map(RiskFlagResponse::from).toList(),
                manifest.getCreatedAt()
        );
    }
}
