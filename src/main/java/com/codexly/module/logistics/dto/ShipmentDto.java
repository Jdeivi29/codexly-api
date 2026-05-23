package com.codexly.module.logistics.dto;

import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class ShipmentDto {

    private UUID id;

    @NotNull
    private UUID orderId;

    private UUID courierId;

    private String trackingNumber;

    private String status;

    private String address;

    private String city;

    private LocalDate estimatedAt;

    private OffsetDateTime deliveredAt;

    private OffsetDateTime createdAt;
}
