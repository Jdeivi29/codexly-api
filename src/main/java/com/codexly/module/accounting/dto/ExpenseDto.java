package com.codexly.module.accounting.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class ExpenseDto {

    private UUID id;

    private UUID fiscalPeriodId;

    @NotBlank
    private String providerName;

    @NotBlank
    private String description;

    @NotBlank
    private String type;

    @NotNull
    private BigDecimal totalPayment;

    private String status;

    private OffsetDateTime paidAt;

    private OffsetDateTime createdAt;
}
