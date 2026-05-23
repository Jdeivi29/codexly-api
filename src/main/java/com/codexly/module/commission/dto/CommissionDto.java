package com.codexly.module.commission.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Getter @Setter @Builder
public class CommissionDto {
    private UUID id;
    @NotNull private UUID sellerId;
    @NotNull private UUID fiscalPeriodId;
    @NotNull private LocalDate initialPeriod;
    @NotNull private LocalDate finalPeriod;
    private Long grossAmount;
    private Long deductions;
    private Long totalPayment;
    private String  status;
    private UUID    reversedById;
    private Boolean isReversed;
    private OffsetDateTime createdAt;
    @NotNull private List<CommissionItemDto> items;
}
