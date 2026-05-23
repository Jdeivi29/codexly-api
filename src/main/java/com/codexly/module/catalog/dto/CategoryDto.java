package com.codexly.module.catalog.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@Builder
public class CategoryDto {
    private UUID id;
    @NotBlank private String name;
    private String description;
    private Boolean isActive;
}
