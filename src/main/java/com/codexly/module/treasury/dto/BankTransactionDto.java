package com.codexly.module.treasury.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

@Getter @Setter @Builder
public class BankTransactionDto {
    private UUID id;
    @NotNull private UUID bankAccountId;
    @NotNull private String type;
    @NotNull private BigDecimal amount;
    private String description;
    private UUID referenceId;
    private String referenceType;
    private Boolean reconciled;
    private OffsetDateTime reconciledAt;
    private LocalDate transactionDate;
    private OffsetDateTime createdAt;
}
