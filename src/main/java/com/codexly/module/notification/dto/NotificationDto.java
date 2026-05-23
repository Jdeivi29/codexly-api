package com.codexly.module.notification.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.UUID;

@Getter @Setter @Builder
public class NotificationDto {
    private UUID id;
    @NotNull  private UUID userId;
    @NotBlank private String type;
    @NotBlank private String title;
    @NotBlank private String body;
    private UUID referenceId;
    private String referenceType;
    private Boolean read;
    private OffsetDateTime readAt;
    private OffsetDateTime createdAt;
}
