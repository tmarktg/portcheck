package dev.marktruong.portcheck.api.dto;

import dev.marktruong.portcheck.domain.LineItem;

import java.math.BigDecimal;

public record LineItemResponse(
        Long id,
        String htsCode,
        String description,
        Integer quantity,
        BigDecimal declaredValue,
        String countryOfOrigin
) {

    public static LineItemResponse from(LineItem lineItem) {
        return new LineItemResponse(
                lineItem.getId(),
                lineItem.getHtsCode(),
                lineItem.getDescription(),
                lineItem.getQuantity(),
                lineItem.getDeclaredValue(),
                lineItem.getCountryOfOrigin()
        );
    }
}
