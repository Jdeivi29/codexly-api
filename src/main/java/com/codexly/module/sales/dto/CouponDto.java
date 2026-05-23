package com.codexly.module.sales.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Getter @Setter @Builder
public class CouponDto {
    private UUID id;
    @NotBlank private String code;
    private String description;
    @NotNull private String type;
    @NotNull private BigDecimal value;
    private Long minOrderAmount;
    private Integer maxUses;
    private Integer usedCount;
    private OffsetDateTime validFrom;
    private OffsetDateTime validUntil;
    private Boolean isActive;
}
