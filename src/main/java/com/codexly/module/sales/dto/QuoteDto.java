package com.codexly.module.sales.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Getter @Setter @Builder
public class QuoteDto {
    private UUID id;
    @NotNull private UUID customerId;
    private UUID sellerId;
    private UUID couponId;
    private String source;
    private String status;
    private String withdrawalType;
    private BigDecimal subtotal;
    private BigDecimal discount;
    private BigDecimal tax;
    private BigDecimal total;
    private String notes;
    private OffsetDateTime validUntil;
    private UUID orderId;
    private OffsetDateTime createdAt;
    @NotNull private List<QuoteItemDto> items;
}
