package com.codexly.module.billing.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.UUID;

@Getter @Setter @Builder
public class DianResponseDto {
    private UUID           id;
    @NotNull  private UUID    referenceId;
    @NotBlank private String  referenceType;
    @NotBlank private String  statusCode;
    private String         message;
    private String         rawResponse;
    private OffsetDateTime createdAt;
}
