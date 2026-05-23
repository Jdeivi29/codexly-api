package com.codexly.module.sales.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

@Getter @Setter @Builder
public class OrderItemDto {
    private UUID id;
    private UUID orderId;
    @NotNull private UUID variantId;
    private UUID warehouseId;
    private String serialNumber;
    @NotNull private BigDecimal quantity;
    private BigDecimal purchasePrice;
    @NotNull private BigDecimal salePrice;
    private BigDecimal discountPercentage;
    private BigDecimal commission;
    private Boolean    isSerialized;
    private BigDecimal backorderQuantity;
}
