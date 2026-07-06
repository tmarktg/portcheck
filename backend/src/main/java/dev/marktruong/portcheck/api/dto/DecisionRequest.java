package dev.marktruong.portcheck.api.dto;

import dev.marktruong.portcheck.domain.ReviewDecision;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record DecisionRequest(
        @NotNull ReviewDecision decision,
        @NotBlank @Size(max = 1000) String justification
) {
}
