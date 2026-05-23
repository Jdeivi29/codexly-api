package com.codexly.module.iam.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@Builder
public class PermissionDto {
    private UUID id;
    private UUID roleId;
    private String path;
    private String method;
}
