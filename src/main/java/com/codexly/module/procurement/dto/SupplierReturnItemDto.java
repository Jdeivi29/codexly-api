package com.codexly.module.procurement.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Getter @Setter @Builder
public class SupplierReturnItemDto {
    private UUID           id;
    private UUID           supplierReturnId;
    @NotNull private UUID  variantId;
    @NotNull private BigDecimal quantity;
    private BigDecimal     unitPrice;
    private String         notes;
    private OffsetDateTime createdAt;
}
