package com.codexly.module.treasury.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

@Getter @Setter @Builder
public class CashRegisterDto {
    private UUID id;
    @NotBlank private String name;
    private UUID warehouseId;
    private BigDecimal balance;
    private Boolean isActive;
}
