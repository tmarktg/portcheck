package dev.marktruong.portcheck.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record LineItemRequest(

        @NotBlank
        @Pattern(regexp = "^\\d{4}\\.\\d{2}\\.\\d{2}$", message = "must match tariff code format ####.##.##")
        String htsCode,

        @NotBlank
        @Size(max = 500)
        String description,

        @NotNull
        @Positive
        Integer quantity,

        @NotNull
        @PositiveOrZero
        BigDecimal declaredValue,

        @NotBlank
        @Pattern(regexp = "^[A-Z]{2}$", message = "must be a 2-letter ISO country code")
        String countryOfOrigin
) {
}
