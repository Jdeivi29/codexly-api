package com.codexly.module.returns.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.UUID;

@Getter @Setter @Builder
public class WarrantyClaimDto {
    private UUID id;
    @NotNull private UUID warrantyId;
    private UUID returnId;
    private String description;
    private String status;
    private OffsetDateTime resolvedAt;
    private OffsetDateTime createdAt;
}
