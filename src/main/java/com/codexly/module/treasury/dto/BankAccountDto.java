package com.codexly.module.treasury.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

@Getter @Setter @Builder
public class BankAccountDto {
    private UUID id;
    @NotBlank private String bankName;
    @NotBlank private String accountNumber;
    @NotNull  private String accountType;
    private String currency;
    private BigDecimal balance;
    private Boolean isActive;
}
