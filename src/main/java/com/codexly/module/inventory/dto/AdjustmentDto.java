package com.codexly.module.inventory.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Getter @Setter @Builder
public class AdjustmentDto {
    private UUID id;
    @NotNull private UUID warehouseId;
    @NotBlank private String reason;
    private String notes;
    private String status;
    private UUID approvedBy;
    private OffsetDateTime approvedAt;
    private List<AdjustmentItemDto> items;
}
