package com.codexly.module.procurement.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Getter @Setter @Builder
public class GoodsReceiptDto {
    private UUID id;
    @NotNull private UUID purchaseOrderId;
    @NotNull private UUID warehouseId;
    private String notes;
    private OffsetDateTime receivedAt;
    private OffsetDateTime createdAt;
    private UUID createdBy;
    @NotNull private List<GoodsReceiptItemDto> items;
}
