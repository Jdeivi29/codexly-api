package com.codexly.module.catalog.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@Builder
public class SpecOptionDto {
    private UUID id;
    @NotNull private UUID specTypeId;
    @NotBlank private String value;
    private Boolean isActive;
}
