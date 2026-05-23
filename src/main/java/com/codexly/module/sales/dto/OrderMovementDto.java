package com.codexly.module.sales.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.UUID;

@Getter @Setter @Builder
public class OrderMovementDto {
    private UUID id;
    private UUID orderId;
    private String fromStatus;
    private String toStatus;
    private String type;
    private String notes;
    private OffsetDateTime createdAt;
    private UUID createdBy;
}
