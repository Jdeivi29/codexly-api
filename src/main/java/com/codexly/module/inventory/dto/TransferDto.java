package com.codexly.module.inventory.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.UUID;

@Getter @Setter @Builder
public class TransferDto {
    private UUID id;
    @NotNull private UUID fromWarehouseId;
    @NotNull private UUID toWarehouseId;
    private String status;
    private String notes;
    private List<TransferItemDto> items;
}
