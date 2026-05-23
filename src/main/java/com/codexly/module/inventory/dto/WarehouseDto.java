package com.codexly.module.inventory.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter @Setter @Builder
public class WarehouseDto {
    private UUID id;
    @NotBlank private String name;
    private String description;
    private String address;
    private Boolean isActive;
}
