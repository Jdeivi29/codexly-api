package com.codexly.module.system.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.util.UUID;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class FeatureFlagDto {

    private UUID id;

    @NotBlank
    private String name;

    private Boolean enabled;

    private String description;
}
