package com.codexly.module.system.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.util.UUID;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class SettingDto {

    private UUID id;

    @NotBlank
    private String key;

    @NotBlank
    private String value;

    private String description;

    private Boolean isPublic;
}
