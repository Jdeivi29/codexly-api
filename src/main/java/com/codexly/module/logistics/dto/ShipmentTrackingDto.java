package com.codexly.module.logistics.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.OffsetDateTime;
import java.util.UUID;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class ShipmentTrackingDto {

    private UUID id;

    private UUID shipmentId;

    @NotBlank
    private String status;

    private String description;

    private String location;

    private OffsetDateTime createdAt;
}
