package com.codexly.module.treasury.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Getter @Setter @Builder
public class CashClosingDto {
    private UUID id;
    @NotNull private UUID cashRegisterId;
    private BigDecimal openingBalance;
    private BigDecimal closingBalance;
    private BigDecimal totalIn;
    private BigDecimal totalOut;
    private String notes;
    private OffsetDateTime closedAt;
    private UUID createdBy;
}
