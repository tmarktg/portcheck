package dev.marktruong.portcheck.api.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.List;

public record ManifestFilingRequest(

        @NotBlank
        String importerEin,

        @NotBlank
        @Size(max = 10)
        String portCode,

        @NotNull
        LocalDate arrivalDate,

        @NotEmpty
        @Valid
        List<LineItemRequest> lineItems
) {
}
