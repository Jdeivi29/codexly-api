package com.codexly.module.sales.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.UUID;

@Getter @Setter @Builder
public class WishlistDto {
    private UUID id;
    @NotNull private UUID customerId;
    @NotBlank private String name;
    private Boolean isActive;
    private List<UUID> productIds;
}
