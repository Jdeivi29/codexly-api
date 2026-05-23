package com.codexly.module.payment.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.UUID;

@Getter @Setter @Builder
public class WebhookDto {
    private UUID id;
    private String provider;
    private String eventType;
    private String payload;
    private String status;
    private OffsetDateTime processedAt;
    private OffsetDateTime createdAt;
}
