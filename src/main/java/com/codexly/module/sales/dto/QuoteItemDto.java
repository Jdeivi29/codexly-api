package com.codexly.module.sales.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

@Getter @Setter @Builder
public class QuoteItemDto {
    private UUID id;
    private UUID quoteId;
    @NotNull private UUID variantId;
    private UUID warehouseId;
    @NotNull private BigDecimal quantity;
    @NotNull private BigDecimal salePrice;
    private BigDecimal discountPercentage;
    private String notes;
}
