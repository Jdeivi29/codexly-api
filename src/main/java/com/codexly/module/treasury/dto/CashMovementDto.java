package com.codexly.module.treasury.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Getter @Setter @Builder
public class CashMovementDto {
    private UUID id;
    @NotNull private UUID cashRegisterId;
    @NotNull private String type;
    @NotNull private BigDecimal amount;
    private String description;
    private UUID referenceId;
    private String referenceType;
    private OffsetDateTime createdAt;
    private UUID createdBy;
}
