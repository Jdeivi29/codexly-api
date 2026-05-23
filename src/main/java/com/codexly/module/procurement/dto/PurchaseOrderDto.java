package com.codexly.module.procurement.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Getter @Setter @Builder
public class PurchaseOrderDto {
    private UUID id;
    @NotNull private UUID supplierId;
    private String externalInvoice;
    private String status;
    private BigDecimal subtotal;
    private BigDecimal discount;
    private BigDecimal tax;
    private BigDecimal total;
    private String notes;
    private OffsetDateTime expectedAt;
    private OffsetDateTime createdAt;
    @NotNull private List<PurchaseItemDto> items;
}
