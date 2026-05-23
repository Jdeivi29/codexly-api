package com.codexly.module.accounting.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.UUID;

@Getter @Setter @Builder
public class FiscalPeriodDto {
    private UUID id;
    @NotNull private OffsetDateTime initialDate;
    @NotNull private OffsetDateTime finalDate;
    private String status;
    private OffsetDateTime createdAt;
}
