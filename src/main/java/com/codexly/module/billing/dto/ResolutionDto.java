package com.codexly.module.billing.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class ResolutionDto {

    private UUID id;

    @NotBlank
    private String number;

    private String prefix;

    @NotNull
    private Long fromNumber;

    @NotNull
    private Long toNumber;

    private Long currentNumber;

    @NotNull
    private LocalDate validFrom;

    @NotNull
    private LocalDate validUntil;

    private Boolean isActive;
}
