package com.codexly.module.sales.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Getter @Setter @Builder
public class OrderDto {
    private UUID id;
    @NotNull private UUID customerId;
    private UUID sellerId;
    private UUID couponId;
    private String source;
    private String status;
    private String paymentStatus;
    private String shipmentStatus;
    private String withdrawalType;
    private BigDecimal subtotal;
    private BigDecimal discount;
    private BigDecimal tax;
    private BigDecimal total;
    private String notes;
    @NotNull private List<OrderItemDto> items;
    private List<OrderMovementDto> movements;
}
