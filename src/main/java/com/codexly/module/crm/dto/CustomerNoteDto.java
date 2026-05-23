package com.codexly.module.crm.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.UUID;

@Getter @Setter @Builder
public class CustomerNoteDto {
    private UUID id;
    @NotNull private UUID customerId;
    @NotBlank private String body;
    private OffsetDateTime createdAt;
}
