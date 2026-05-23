package com.codexly.module.procurement.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Getter @Setter @Builder
public class SupplierReturnDto {
    private UUID           id;
    @NotNull private UUID  purchaseOrderId;
    private UUID           supplierId;
    @NotNull private UUID  warehouseId;
    private String         status;
    private String         reason;
    private String         notes;
    private OffsetDateTime createdAt;
    @NotNull private List<SupplierReturnItemDto> items;
}
