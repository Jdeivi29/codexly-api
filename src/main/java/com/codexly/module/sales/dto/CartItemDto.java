package com.codexly.module.sales.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter @Setter @Builder
public class CartItemDto {
    private UUID id;
    private UUID cartId;
    @NotNull private UUID variantId;
    @NotNull @Min(1) private Integer quantity;
}
