package com.codexly.module.payment.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter @Setter @Builder
public class PaymentMethodDto {
    private UUID id;
    @NotBlank private String name;
    @NotNull  private String type;
    private Boolean isActive;
}
