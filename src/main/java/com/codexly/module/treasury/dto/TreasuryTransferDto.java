package com.codexly.module.treasury.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Getter @Setter @Builder
public class TreasuryTransferDto {
    private UUID id;
    private UUID fromAccountId;
    private UUID toAccountId;
    private UUID fromRegisterId;
    private UUID toRegisterId;
    @NotNull private BigDecimal amount;
    private String         description;
    private String         status;
    private UUID           approvedBy;
    private OffsetDateTime approvedAt;
    private OffsetDateTime createdAt;
    private UUID           createdBy;
}
