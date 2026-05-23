package com.codexly.module.sales.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Getter @Setter @Builder
public class OrderSummaryDto {
    private UUID orderId;
    private UUID customerId;
    private String customerName;
    private UUID sellerId;
    private String status;
    private String paymentStatus;
    private String shipmentStatus;
    private String source;
    private BigDecimal total;
    private OffsetDateTime createdAt;
}
