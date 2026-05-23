package com.codexly.module.catalog.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@Builder
public class SpecTypeDto {
    private UUID id;
    @NotBlank private String name;
    private String unit;
    private Boolean isActive;
}
