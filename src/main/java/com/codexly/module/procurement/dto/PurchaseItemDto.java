package com.codexly.module.procurement.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

@Getter @Setter @Builder
public class PurchaseItemDto {
    private UUID id;
    private UUID purchaseOrderId;
    @NotNull private UUID variantId;
    @NotNull private BigDecimal quantity;
    private BigDecimal receivedQuantity;
    @NotNull private BigDecimal unitPrice;
    private BigDecimal unitDiscount;
    private Boolean isSerialized;
}
