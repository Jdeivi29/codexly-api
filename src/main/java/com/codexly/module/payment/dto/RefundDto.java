package com.codexly.module.payment.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Getter @Setter @Builder
public class RefundDto {
    private UUID id;
    @NotNull private UUID transactionId;
    private UUID orderId;
    @NotNull private BigDecimal amount;
    private String reason;
    private String status;
    private OffsetDateTime createdAt;
    private UUID createdBy;
}
