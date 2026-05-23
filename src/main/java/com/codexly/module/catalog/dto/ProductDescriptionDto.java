package com.codexly.module.catalog.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@Builder
public class ProductDescriptionDto {
    private UUID id;
    private UUID productId;
    @NotBlank private String title;
    @NotBlank private String body;
    private Short sortOrder;
}
