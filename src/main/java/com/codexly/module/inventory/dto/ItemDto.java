package com.codexly.module.inventory.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter @Setter @Builder
public class ItemDto {
    private UUID id;
    @NotBlank private String serialNumber;
    @NotNull private UUID variantId;
    @NotNull private UUID warehouseId;
    @NotNull private Long purchasePrice;
    private String status;
}
