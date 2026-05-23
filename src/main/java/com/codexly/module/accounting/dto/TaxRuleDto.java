package com.codexly.module.accounting.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

@Getter @Setter @Builder
public class TaxRuleDto {
    private UUID id;
    @NotBlank private String name;
    @NotNull  private BigDecimal rate;
    @NotNull  private String type;
    private Boolean isActive;
}
