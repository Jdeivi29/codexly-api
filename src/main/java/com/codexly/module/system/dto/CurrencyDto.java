package com.codexly.module.system.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.util.UUID;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class CurrencyDto {

    private UUID id;

    @NotBlank
    private String code;

    @NotBlank
    private String name;

    @NotBlank
    private String symbol;

    private Boolean isDefault;

    private Boolean isActive;
}
