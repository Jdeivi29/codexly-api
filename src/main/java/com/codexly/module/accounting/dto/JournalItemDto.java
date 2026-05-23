package com.codexly.module.accounting.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Getter @Setter @Builder
public class JournalItemDto {
    private UUID id;
    private UUID journalId;
    @NotNull private UUID accountId;
    private UUID costCenterId;
    @NotNull private BigDecimal debitAmount;
    @NotNull private BigDecimal creditAmount;
    private String description;
    private OffsetDateTime createdAt;
}
