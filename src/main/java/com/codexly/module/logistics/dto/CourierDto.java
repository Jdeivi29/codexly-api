package com.codexly.module.logistics.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.util.UUID;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class CourierDto {

    private UUID id;

    @NotBlank
    private String name;

    private String contact;

    private String phone;

    private Boolean isActive;
}
