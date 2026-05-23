package com.codexly.module.commission.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.UUID;

@Getter @Setter @Builder
public class CommissionItemDto {
    private UUID id;
    private UUID commissionId;
    @NotNull private UUID orderItemId;
    @NotNull private Long amount;
    private Boolean isDeduction;
    private OffsetDateTime createdAt;
}
