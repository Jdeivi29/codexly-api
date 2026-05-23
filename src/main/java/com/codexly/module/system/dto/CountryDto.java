package com.codexly.module.system.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.util.UUID;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class CountryDto {

    private UUID id;

    @NotBlank
    private String code;

    @NotBlank
    private String name;

    private String phoneCode;

    private Boolean isActive;
}
