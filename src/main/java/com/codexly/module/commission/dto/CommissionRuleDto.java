package com.codexly.module.commission.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Getter @Setter @Builder
public class CommissionRuleDto {
    private UUID id;
    private UUID sellerId;
    private UUID variantId;
    private UUID categoryId;
    @NotNull private BigDecimal rate;
    private Integer priority;
    private Boolean isActive;
    private OffsetDateTime createdAt;
}
