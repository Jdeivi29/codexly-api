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
public class SubcategoryDto {
    private UUID id;
    @NotNull private UUID categoryId;
    @NotBlank private String name;
    private String description;
    private Boolean isActive;
}
