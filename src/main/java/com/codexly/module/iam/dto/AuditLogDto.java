package com.codexly.module.iam.dto;

import lombok.Builder;
import lombok.Getter;

import java.time.OffsetDateTime;
import java.util.UUID;

@Getter @Builder
public class AuditLogDto {
    private UUID           id;
    private UUID           userId;
    private String         action;
    private String         entity;
    private UUID           entityId;
    private String         oldValue;
    private String         newValue;
    private String         ipAddress;
    private OffsetDateTime createdAt;
}
