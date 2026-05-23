package com.codexly.module.accounting.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter @Setter @Builder
public class CostCenterDto {
    private UUID id;
    @NotBlank private String name;
    private String description;
    private Boolean isActive;
}
