package com.codexly.module.logistics.dto;

import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class FulfillmentOrderDto {

    private UUID id;

    @NotNull
    private UUID orderId;

    @NotNull
    private UUID warehouseId;

    private String status;

    private UUID assignedTo;

    private OffsetDateTime startedAt;

    private OffsetDateTime completedAt;

    private OffsetDateTime createdAt;

    private List<FulfillmentItemDto> items;
}
