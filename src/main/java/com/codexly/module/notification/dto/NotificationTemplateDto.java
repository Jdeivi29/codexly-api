package com.codexly.module.notification.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter @Setter @Builder
public class NotificationTemplateDto {
    private UUID id;
    @NotBlank private String name;
    private String subject;
    @NotBlank private String body;
    @NotBlank private String channel;
    @NotBlank private String type;
    private Boolean isActive;
}
