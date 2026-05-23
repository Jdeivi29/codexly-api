package com.codexly.module.iam.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.UUID;

@Getter @Setter @Builder
public class SessionDto {
    private UUID            id;
    private UUID            userId;
    private String          ipAddress;
    private String          userAgent;
    private OffsetDateTime  expiresAt;
    private boolean         revoked;
    private OffsetDateTime  createdAt;
}
