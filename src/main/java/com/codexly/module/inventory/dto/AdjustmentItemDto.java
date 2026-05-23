package com.codexly.module.inventory.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter @Setter @Builder
public class AdjustmentItemDto {
    private UUID id;
    private UUID adjustmentId;
    @NotNull private UUID variantId;
    @NotNull private Long quantity;
    @NotNull private String type;
}
