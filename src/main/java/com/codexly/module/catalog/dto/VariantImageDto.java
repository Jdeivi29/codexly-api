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
public class VariantImageDto {
    private UUID id;
    @NotNull private UUID variantId;
    @NotBlank private String url;
    private Short sortOrder;
}
