package com.codexly.module.payment.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Getter @Setter @Builder
public class TransactionDto {
    private UUID id;
    @NotNull private UUID orderId;
    private UUID paymentMethodId;
    private String transactionNumber;
    private String type;
    @NotNull private BigDecimal amount;
    private String status;
    private String notes;
    private OffsetDateTime createdAt;
    private UUID createdBy;
}
