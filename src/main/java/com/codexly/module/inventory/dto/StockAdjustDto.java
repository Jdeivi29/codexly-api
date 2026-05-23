package com.codexly.module.inventory.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter @Setter @Builder
public class StockAdjustDto {
    @NotNull private UUID variantId;
    @NotNull private UUID warehouseId;
    @NotNull private Long quantity;
    private String notes;
}
