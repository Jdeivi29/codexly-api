package com.codexly.module.returns.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

@Getter @Setter @Builder
public class WarrantyDto {
    private UUID id;
    @NotNull private UUID productId;
    @NotNull private UUID customerId;
    @NotNull private UUID orderId;
    private String serialNumber;
    @NotNull private LocalDate startsAt;
    @NotNull private LocalDate expiresAt;
    private String status;
    private OffsetDateTime createdAt;
}
