package com.codexly.module.inventory.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.UUID;

@Getter @Setter @Builder
public class SerialNumberDto {
    private UUID           id;
    @NotNull  private UUID variantId;
    @NotNull  private UUID warehouseId;
    @NotBlank private String serialNumber;
    private String         status;
    private UUID           orderItemId;
    private String         notes;
    private OffsetDateTime createdAt;
}
